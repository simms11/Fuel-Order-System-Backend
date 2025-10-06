package com.aviation.fuel_order_system.mapper;

import com.aviation.fuel_order_system.model.dto.CreateOrderRequest;
import com.aviation.fuel_order_system.model.dto.OrderResponse;
import com.aviation.fuel_order_system.model.entity.FuelOrder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public FuelOrder toEntity(CreateOrderRequest request) {
        return FuelOrder.builder()
                .tailNumber(request.getTailNumber())
                .airportIcaoCode(request.getAirportIcaoCode())
                .requestedFuelVolume(request.getRequestedFuelVolume())
                .deliveryTimeWindow(request.getDeliveryTimeWindow())
                .build();
    }

    public OrderResponse toResponse(FuelOrder order) {
        return OrderResponse.builder()
                .id(order.getId())
                .tailNumber(order.getTailNumber())
                .airportIcaoCode(order.getAirportIcaoCode())
                .requestedFuelVolume(order.getRequestedFuelVolume())
                .deliveryTimeWindow(order.getDeliveryTimeWindow())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    public List<OrderResponse> toResponseList(List<FuelOrder> orders) {
        return orders.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}