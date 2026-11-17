package com.easyevents.event;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class EventDtos {

    private EventDtos() {
    }

    public record EventRequest(
            @NotNull(message = "Please enter a valid date.") LocalDate date,
            @NotNull(message = "Please enter a correct time.") @JsonFormat(pattern = "HH:mm") LocalTime time,
            @NotBlank(message = "Please enter a description.") @Size(max = 500) String description,
            @Size(max = 2000) String notes) {
    }

    public record EventResponse(
            Long id,
            LocalDate date,
            @JsonFormat(pattern = "HH:mm") LocalTime time,
            String description,
            String notes) {

        static EventResponse from(CalendarEvent e) {
            return new EventResponse(e.getId(), e.getDate(), e.getTime(), e.getDescription(), e.getNotes());
        }
    }
}
