package com.digicore.eventbooking.dto;

import com.digicore.eventbooking.model.Booking;

import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        Long eventId,
        String attendeeName,
        String attendeeEmail,
        LocalDateTime bookedAt
) {

    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getEvent().getId(),
                booking.getAttendeeName(),
                booking.getAttendeeEmail(),
                booking.getBookedAt()
        );
    }
}
