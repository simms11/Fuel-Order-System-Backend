package com.aviation.fuel_order_system.model.dto;

import com.aviation.fuel_order_system.model.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private Long id;
    private String tailNumber;
    private String airportIcaoCode;
    private Double requestedFuelVolume;
    private String deliveryTimeWindow;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}