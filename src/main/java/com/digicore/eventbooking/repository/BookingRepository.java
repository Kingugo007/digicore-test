package com.digicore.eventbooking.repository;

import com.digicore.eventbooking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsByEventIdAndAttendeeEmailIgnoreCase(Long eventId, String attendeeEmail);

    List<Booking> findByEventId(Long eventId);
}
