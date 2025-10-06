package com.aviation.fuel_order_system.controller;

import com.aviation.fuel_order_system.mapper.OrderMapper;
import com.aviation.fuel_order_system.model.dto.CreateOrderRequest;
import com.aviation.fuel_order_system.model.dto.OrderResponse;
import com.aviation.fuel_order_system.model.dto.UpdateStatusRequest;
import com.aviation.fuel_order_system.model.entity.FuelOrder;
import com.aviation.fuel_order_system.service.FuelOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class FuelOrderController {

    private final FuelOrderService orderService;
    private final OrderMapper orderMapper;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        log.info("POST /api/orders - Creating order for tail: {}, airport: {}",
                request.getTailNumber(), request.getAirportIcaoCode());

        FuelOrder orderToCreate = orderMapper.toEntity(request);
        FuelOrder createdOrder = orderService.createOrder(orderToCreate);
        OrderResponse response = orderMapper.toResponse(createdOrder);

        log.info("Order created with ID: {}", response.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders(
            @RequestParam(required = false) String airport) {

        log.info("GET /api/orders - Airport filter: {}",
                airport != null ? airport : "none");

        List<FuelOrder> orders;

        if (airport != null && !airport.isBlank()) {
            orders = orderService.getOrdersByAirport(airport);
        } else {
            orders = orderService.getAllOrders();
        }

        List<OrderResponse> response = orderMapper.toResponseList(orders);

        log.info("Returning {} orders", response.size());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        log.info("GET /api/orders/{} - Retrieving order", id);

        FuelOrder order = orderService.getOrderById(id);
        OrderResponse response = orderMapper.toResponse(order);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request) {

        log.info("PUT /api/orders/{}/status - Updating to: {}", id, request.getStatus());

        FuelOrder updatedOrder = orderService.updateOrderStatus(id, request.getStatus());
        OrderResponse response = orderMapper.toResponse(updatedOrder);

        log.info("Order {} status updated to: {}", id, response.getStatus());

        return ResponseEntity.ok(response);
    }
}