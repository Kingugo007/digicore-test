package com.digicore.eventbooking.service;

import com.digicore.eventbooking.dto.CreateBookingRequest;
import com.digicore.eventbooking.exception.ConflictException;
import com.digicore.eventbooking.exception.ResourceNotFoundException;
import com.digicore.eventbooking.model.Booking;
import com.digicore.eventbooking.model.Event;
import com.digicore.eventbooking.model.EventStatus;
import com.digicore.eventbooking.repository.BookingRepository;
import com.digicore.eventbooking.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private BookingService bookingService;

    private Event event;

    @BeforeEach
    void setUp() {
        event = new Event();
        event.setId(1L);
        event.setTitle("Tech Meetup");
        event.setTotalSeats(2);
        event.setBookedSeats(0);
        event.setStatus(EventStatus.OPEN);
    }

    @Test
    void booksSeatAndIncrementsCount() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(bookingRepository.existsByEventIdAndAttendeeEmailIgnoreCase(1L, "ada@example.com")).thenReturn(false);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(call -> call.getArgument(0));

        bookingService.book(1L, new CreateBookingRequest("Ada", "ada@example.com"));

        assertEquals(1, event.getBookedSeats());
        assertEquals(EventStatus.OPEN, event.getStatus());
    }

    @Test
    void closesEventOnceLastSeatIsTaken() {
        event.setBookedSeats(1); // one seat left out of two
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(bookingRepository.existsByEventIdAndAttendeeEmailIgnoreCase(1L, "ada@example.com")).thenReturn(false);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(call -> call.getArgument(0));

        bookingService.book(1L, new CreateBookingRequest("Ada", "ada@example.com"));

        assertEquals(2, event.getBookedSeats());
        assertEquals(EventStatus.CLOSED, event.getStatus());
    }

    @Test
    void rejectsBookingWhenEventIsClosed() {
        event.setStatus(EventStatus.CLOSED);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        assertThrows(ConflictException.class,
                () -> bookingService.book(1L, new CreateBookingRequest("Ada", "ada@example.com")));
    }

    @Test
    void rejectsBookingWhenNoSeatsLeft() {
        event.setBookedSeats(2);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        assertThrows(ConflictException.class,
                () -> bookingService.book(1L, new CreateBookingRequest("Ada", "ada@example.com")));
    }

    @Test
    void rejectsDuplicateEmailForSameEvent() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(bookingRepository.existsByEventIdAndAttendeeEmailIgnoreCase(1L, "ada@example.com")).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> bookingService.book(1L, new CreateBookingRequest("Ada", "ada@example.com")));
    }

    @Test
    void throwsWhenEventDoesNotExist() {
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> bookingService.book(99L, new CreateBookingRequest("Ada", "ada@example.com")));
    }

    @Test
    void cancellingFreesSeatAndReopensEvent() {
        event.setBookedSeats(2);
        event.setStatus(EventStatus.CLOSED);
        Booking booking = new Booking();
        booking.setId(5L);
        booking.setEvent(event);
        when(bookingRepository.findById(5L)).thenReturn(Optional.of(booking));

        bookingService.cancel(5L);

        assertEquals(1, event.getBookedSeats());
        assertEquals(EventStatus.OPEN, event.getStatus());
        verify(bookingRepository).delete(booking);
    }
}
