package com.digicore.eventbooking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI eventBookingApi() {
        return new OpenAPI().info(new Info()
                .title("Event Booking API")
                .version("1.0")
                .description("Create events and manage seat bookings."));
    }
}
