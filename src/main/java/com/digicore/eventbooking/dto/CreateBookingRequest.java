package com.digicore.eventbooking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateBookingRequest(

        @NotBlank
        String attendeeName,

        @NotBlank
        @Email
        String attendeeEmail
) {
}
