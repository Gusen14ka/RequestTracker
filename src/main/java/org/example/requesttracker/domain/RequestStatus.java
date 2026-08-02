package org.example.requesttracker.domain;

/**
 * Порядок объявления констант = порядок допустимых переходов.
 * Переход разрешён только на один шаг вперёд: NEW -> IN_PROGRESS -> DONE.
 */
public enum RequestStatus {
    NEW,
    IN_PROGRESS,
    DONE;

    public boolean canTransitionTo(RequestStatus target) {
        return target.ordinal() == this.ordinal() + 1;
    }
}
