package com.digicore.eventbooking.service;

import com.digicore.eventbooking.dto.CreateBookingRequest;
import com.digicore.eventbooking.exception.ConflictException;
import com.digicore.eventbooking.exception.ResourceNotFoundException;
import com.digicore.eventbooking.model.Booking;
import com.digicore.eventbooking.model.Event;
import com.digicore.eventbooking.model.EventStatus;
import com.digicore.eventbooking.repository.BookingRepository;
import com.digicore.eventbooking.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;

    public BookingService(BookingRepository bookingRepository, EventRepository eventRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    public Booking book(Long eventId, CreateBookingRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event " + eventId + " not found"));

        if (event.getStatus() == EventStatus.CLOSED) {
            throw new ConflictException("Event is closed and cannot be booked");
        }
        if (event.getBookedSeats() >= event.getTotalSeats()) {
            throw new ConflictException("No seats available for this event");
        }
        if (bookingRepository.existsByEventIdAndAttendeeEmailIgnoreCase(eventId, request.attendeeEmail())) {
            throw new ConflictException("This email has already booked this event");
        }

        Booking booking = new Booking();
        booking.setEvent(event);
        booking.setAttendeeName(request.attendeeName());
        booking.setAttendeeEmail(request.attendeeEmail());
        booking.setBookedAt(LocalDateTime.now());

        event.setBookedSeats(event.getBookedSeats() + 1);
        if (event.getBookedSeats() >= event.getTotalSeats()) {
            event.setStatus(EventStatus.CLOSED);
        }

        return bookingRepository.save(booking);
    }

    @Transactional
    public void cancel(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking " + bookingId + " not found"));

        Event event = booking.getEvent();
        event.setBookedSeats(Math.max(0, event.getBookedSeats() - 1));

        // a cancellation always frees a seat, so reopen the event if it had filled up
        if (event.getStatus() == EventStatus.CLOSED) {
            event.setStatus(EventStatus.OPEN);
        }

        bookingRepository.delete(booking);
    }

    @Transactional(readOnly = true)
    public List<Booking> findByEvent(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new ResourceNotFoundException("Event " + eventId + " not found");
        }
        return bookingRepository.findByEventId(eventId);
    }
}
