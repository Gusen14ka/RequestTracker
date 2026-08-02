# Отчёт о производительности на целевом запросе

### QUERY PLAN до оптимизации
````
Gather Merge  (cost=24965.71..24995.11 rows=252 width=96) (actual time=228.169..229.721 rows=326 loops=1)
Workers Planned: 2
Workers Launched: 2
Buffers: shared hit=3533 read=12166
->  Sort  (cost=23965.69..23966.00 rows=126 width=96) (actual time=224.007..224.012 rows=109 loops=3)
Sort Key: due_date
Sort Method: quicksort  Memory: 38kB
Buffers: shared hit=3533 read=12166
Worker 0:  Sort Method: quicksort  Memory: 38kB
Worker 1:  Sort Method: quicksort  Memory: 39kB
->  Parallel Seq Scan on requests  (cost=0.00..23961.29 rows=126 width=96) (actual time=1.756..223.746 rows=109 loops=3)
Filter: ((executor_id = 333) AND ((status)::text = 'IN_PROGRESS'::text) AND (due_date < now()))
Rows Removed by Filter: 333226
Buffers: shared hit=3461 read=12166
Planning:
Buffers: shared hit=93 dirtied=1
Planning Time: 0.334 ms
Execution Time: 229.748 ms
````

Postgres не нашёл лучшего варианта, кроме как прочитать всю таблицу: `Rows Removed by Filter: 333226` — это значит, что на каждый воркер пришлось отбросить ~333 тысячи "непрошедших" строк, а таких воркеров было 2 — то есть по факту просканирован весь миллион строк

`Buffers: shared hit=3533 read=12166` — почти 12 200 обращений к диску 

`Execution Time: 229.748 ms`

Планировщик даже включил параллелизм (`Workers Launched: 2`), чтобы хоть как-то ускорить неизбежное полное сканирование — но параллелизм не заменяет отсутствие индекса, только частично компенсирует

### Оптимизация

Добавление составного индекса:
````sql
CREATE INDEX idx_requests_executor_status_duedate ON requests (executor_id, status, due_date);
````

### QUERY PLAN после оптимизации
````
Sort  (cost=1109.52..1110.27 rows=303 width=96) (actual time=1.755..1.771 rows=326 loops=1)
Sort Key: due_date
Sort Method: quicksort  Memory: 65kB
Buffers: shared hit=80 read=250
->  Bitmap Heap Scan on requests  (cost=12.29..1097.03 rows=303 width=96) (actual time=0.138..1.701 rows=326 loops=1)
Recheck Cond: ((executor_id = 333) AND ((status)::text = 'IN_PROGRESS'::text) AND (due_date < now()))
Heap Blocks: exact=322
Buffers: shared hit=80 read=250
->  Bitmap Index Scan on idx_requests_executor_status_duedate  (cost=0.00..12.21 rows=303 width=0) (actual time=0.103..0.104 rows=326 loops=1)
Index Cond: ((executor_id = 333) AND ((status)::text = 'IN_PROGRESS'::text) AND (due_date < now()))
Buffers: shared hit=3 read=5
Planning:
Buffers: shared hit=22 read=1
Planning Time: 0.194 ms
Execution Time: 1.795 ms
````

Postgres сначала находит нужные строки через сам индекс `idx_requests_executor_status_duedate (cost=0.00..12.21, actual time=0.103..0.104)` — сотые доли миллисекунды, собирает их адреса в битовую карту, а потом читает только эти конкретные страницы таблицы (`Heap Blocks: exact=322`)

`Buffers: shared hit=80 read=250` — на два порядка меньше I/O
`Execution Time: 1.795 ms` — в более чем 100 раз быстрее

`Bitmap Scan` был выбран планировщиком, так как полученные из индекса данные получились не скомпанованными в физической памяти, а механизм `Bitmap Heap Scan` сортирует адреса страниц по возрастанию для последовательного чтения с диска, однако это требует последующей дополнительной сортировки для восстановления требуемого порядка. 