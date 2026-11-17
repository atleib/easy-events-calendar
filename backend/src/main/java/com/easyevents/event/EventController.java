package com.easyevents.event;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.easyevents.event.EventDtos.EventRequest;
import com.easyevents.event.EventDtos.EventResponse;
import com.easyevents.user.AppUser;
import com.easyevents.user.AppUserRepository;

import jakarta.validation.Valid;

/** Events always belong to the logged-in user (the JWT subject). */
@RestController
@RequestMapping("/api/events")
public class EventController {

    private final CalendarEventRepository events;
    private final AppUserRepository users;

    public EventController(CalendarEventRepository events, AppUserRepository users) {
        this.events = events;
        this.users = users;
    }

    /** All events, or only those between from..to (inclusive) when both are given. */
    @GetMapping
    @Transactional(readOnly = true)
    public List<EventResponse> list(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        String username = jwt.getSubject();
        List<CalendarEvent> result = (from != null && to != null)
                ? events.findByOwnerUsernameAndDateBetweenOrderByDateAscTimeAsc(username, from, to)
                : events.findByOwnerUsernameOrderByDateAscTimeAsc(username);
        return result.stream().map(EventResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public EventResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody EventRequest req) {
        AppUser owner = users.findByUsername(jwt.getSubject())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        CalendarEvent saved = events.save(
                new CalendarEvent(owner, req.date(), req.time(), req.description().trim(), clean(req.notes())));
        return EventResponse.from(saved);
    }

    @PutMapping("/{id}")
    @Transactional
    public EventResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                @Valid @RequestBody EventRequest req) {
        CalendarEvent event = find(jwt, id);
        event.update(req.date(), req.time(), req.description().trim(), clean(req.notes()));
        return EventResponse.from(event);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        events.delete(find(jwt, id));
    }

    private CalendarEvent find(Jwt jwt, Long id) {
        return events.findByIdAndOwnerUsername(id, jwt.getSubject())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    private static String clean(String notes) {
        return (notes == null || notes.isBlank()) ? null : notes.trim();
    }
}
