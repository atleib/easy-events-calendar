package com.easyevents.event;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CalendarEventRepository extends JpaRepository<CalendarEvent, Long> {

    List<CalendarEvent> findByOwnerUsernameOrderByDateAscTimeAsc(String username);

    List<CalendarEvent> findByOwnerUsernameAndDateBetweenOrderByDateAscTimeAsc(
            String username, LocalDate from, LocalDate to);

    Optional<CalendarEvent> findByIdAndOwnerUsername(Long id, String username);
}
