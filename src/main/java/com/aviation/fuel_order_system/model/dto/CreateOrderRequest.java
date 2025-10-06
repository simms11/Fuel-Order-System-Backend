package com.aviation.fuel_order_system.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

    @NotBlank(message = "Tail number is required")
    private String tailNumber;

    @NotBlank(message = "Airport ICAO code is required")
    @Pattern(regexp = "^[A-Z]{4}$", message = "ICAO code must be exactly 4 uppercase letters")
    private String airportIcaoCode;

    @Positive(message = "Fuel volume must be greater than 0")
    private Double requestedFuelVolume;

    @NotBlank(message = "Delivery time window is required")
    private String deliveryTimeWindow;
}