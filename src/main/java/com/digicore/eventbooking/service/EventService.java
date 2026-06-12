package com.digicore.eventbooking.service;

import com.digicore.eventbooking.dto.CreateEventRequest;
import com.digicore.eventbooking.exception.ResourceNotFoundException;
import com.digicore.eventbooking.model.Event;
import com.digicore.eventbooking.model.EventStatus;
import com.digicore.eventbooking.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public Event create(CreateEventRequest request) {
        Event event = new Event();
        event.setTitle(request.title());
        event.setDescription(request.description());
        event.setDate(request.date());
        event.setVenue(request.venue());
        event.setTotalSeats(request.totalSeats());
        event.setBookedSeats(0);
        event.setStatus(EventStatus.OPEN);
        return eventRepository.save(event);
    }

    public List<Event> findAll() {
        return eventRepository.findAll();
    }

    public Event findById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event " + id + " not found"));
    }
}
