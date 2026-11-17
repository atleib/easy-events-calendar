package com.easyevents.event;

import java.time.LocalDate;
import java.time.LocalTime;

import com.easyevents.user.AppUser;

import jakarta.persistence.*;

/** Replaces a line in the old data/events/&lt;user&gt;.txt file. */
@Entity
@Table(name = "events", indexes = @Index(name = "idx_events_owner_date", columnList = "owner_id, event_date"))
public class CalendarEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private AppUser owner;

    @Column(name = "event_date", nullable = false)
    private LocalDate date;

    @Column(name = "event_time", nullable = false)
    private LocalTime time;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(length = 2000)
    private String notes;

    protected CalendarEvent() {
    }

    public CalendarEvent(AppUser owner, LocalDate date, LocalTime time, String description, String notes) {
        this.owner = owner;
        update(date, time, description, notes);
    }

    public void update(LocalDate date, LocalTime time, String description, String notes) {
        this.date = date;
        this.time = time;
        this.description = description;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public AppUser getOwner() { return owner; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public String getDescription() { return description; }
    public String getNotes() { return notes; }
}
