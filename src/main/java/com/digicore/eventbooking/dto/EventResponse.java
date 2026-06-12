package com.digicore.eventbooking.dto;

import com.digicore.eventbooking.model.Event;
import com.digicore.eventbooking.model.EventStatus;

import java.time.LocalDateTime;

public record EventResponse(
        Long id,
        String title,
        String description,
        LocalDateTime date,
        String venue,
        int totalSeats,
        int bookedSeats,
        EventStatus status
) {

    public static EventResponse from(Event event) {
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getDate(),
                event.getVenue(),
                event.getTotalSeats(),
                event.getBookedSeats(),
                event.getStatus()
        );
    }
}
