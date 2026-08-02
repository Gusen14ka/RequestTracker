package org.example.requesttracker.seed;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

// Активируется только флагом --spring.profiles.active=seed, то есть отдельным
// запуском приложения, а не веткой обычного REST/веб-режима. Так тестовые данные
// физически не могут попасть в реальный рабочий сценарий по ошибке.
//
// ApplicationRunner вместо CommandLineRunner специально: сюда наравне с числами
// сотрудников/заявок прилетают и служебные --key=value аргументы Spring Boot
// (например, тот же --spring.profiles.active=seed, если его передали как program
// argument, а не как VM option). ApplicationArguments.getNonOptionArgs() отдаёт
// только "обычные" позиционные аргументы, отфильтровывая --что-то=то-то.
@Component
@Profile("seed")
public class SeedRunner implements ApplicationRunner {

    private static final int DEFAULT_EMPLOYEES = 1000;
    private static final int DEFAULT_REQUESTS = 1_000_000;

    private final DataSeeder dataSeeder;

    public SeedRunner(DataSeeder dataSeeder) {
        this.dataSeeder = dataSeeder;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<String> positional = args.getNonOptionArgs();

        int employees = positional.size() > 0 ? Integer.parseInt(positional.get(0)) : DEFAULT_EMPLOYEES;
        int requests = positional.size() > 1 ? Integer.parseInt(positional.get(1)) : DEFAULT_REQUESTS;

        long start = System.currentTimeMillis();
        dataSeeder.seed(employees, requests);
        System.out.println("Заняло: " + (System.currentTimeMillis() - start) + " мс");

        // Приложение поднялось только ради разовой генерации данных — веб-сервер
        // в этом режиме не нужен, завершаем процесс сами
        System.exit(0);
    }
}