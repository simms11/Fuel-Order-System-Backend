package com.aviation.fuel_order_system.controller;

import com.aviation.fuel_order_system.mapper.OrderMapper;
import com.aviation.fuel_order_system.model.dto.CreateOrderRequest;
import com.aviation.fuel_order_system.model.dto.UpdateStatusRequest;
import com.aviation.fuel_order_system.model.entity.FuelOrder;
import com.aviation.fuel_order_system.model.entity.OrderStatus;
import com.aviation.fuel_order_system.service.FuelOrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FuelOrderController.class)
class FuelOrderControllerTestIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FuelOrderService orderService;

    @MockBean
    private OrderMapper orderMapper;

    @Test
    @DisplayName("POST /api/orders - Should create order and return 201 Created")
    void shouldCreateOrderSuccessfully() throws Exception {
        CreateOrderRequest request = CreateOrderRequest.builder()
                .tailNumber("N12345")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(5000.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .build();

        FuelOrder mockOrder = FuelOrder.builder()
                .id(1L)
                .tailNumber("N12345")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(5000.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        // Mocking mapper
        when(orderMapper.toEntity(any())).thenReturn(mockOrder);
        when(orderMapper.toResponse(any())).thenReturn(
                com.aviation.fuel_order_system.model.dto.OrderResponse.builder()
                        .id(1L)
                        .tailNumber("N12345")
                        .airportIcaoCode("EGLL")
                        .requestedFuelVolume(5000.0)
                        .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                        .status(OrderStatus.PENDING)
                        .createdAt(mockOrder.getCreatedAt())
                        .build()
        );
        when(orderService.createOrder(any(FuelOrder.class))).thenReturn(mockOrder);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.tailNumber").value("N12345"))
                .andExpect(jsonPath("$.airportIcaoCode").value("EGLL"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    @DisplayName("POST /api/orders - Should return 400 when ICAO code is invalid")
    void shouldRejectInvalidIcaoCode() throws Exception {
        CreateOrderRequest request = CreateOrderRequest.builder()
                .tailNumber("N12345")
                .airportIcaoCode("EGL")
                .requestedFuelVolume(5000.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .build();

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.fieldErrors.airportIcaoCode")
                        .value(containsString("4 uppercase letters")));
    }

    @Test
    @DisplayName("POST /api/orders - Should return 400 when volume is negative")
    void shouldRejectNegativeVolume() throws Exception {
        CreateOrderRequest request = CreateOrderRequest.builder()
                .tailNumber("N12345")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(-100.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .build();

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.requestedFuelVolume")
                        .value(containsString("greater than 0")));
    }

    @Test
    @DisplayName("POST /api/orders - Should return 400 when required fields are missing")
    void shouldRejectMissingFields() throws Exception {
        CreateOrderRequest request = new CreateOrderRequest();

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.tailNumber").exists())
                .andExpect(jsonPath("$.fieldErrors.airportIcaoCode").exists())
                .andExpect(jsonPath("$.fieldErrors.deliveryTimeWindow").exists());
    }

    @Test
    @DisplayName("GET /api/orders - Should return all orders")
    void shouldReturnAllOrders() throws Exception {
        List<FuelOrder> mockOrders = List.of(
                FuelOrder.builder()
                        .id(1L)
                        .tailNumber("N12345")
                        .airportIcaoCode("EGLL")
                        .requestedFuelVolume(5000.0)
                        .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                        .status(OrderStatus.PENDING)
                        .createdAt(LocalDateTime.now())
                        .build(),
                FuelOrder.builder()
                        .id(2L)
                        .tailNumber("G-ABCD")
                        .airportIcaoCode("KJFK")
                        .requestedFuelVolume(3000.0)
                        .deliveryTimeWindow("2025-10-06 10:00 - 12:00")
                        .status(OrderStatus.CONFIRMED)
                        .createdAt(LocalDateTime.now())
                        .build()
        );

        when(orderService.getAllOrders()).thenReturn(mockOrders);
        when(orderMapper.toResponseList(any())).thenReturn(
                mockOrders.stream().map(order ->
                        com.aviation.fuel_order_system.model.dto.OrderResponse.builder()
                                .id(order.getId())
                                .tailNumber(order.getTailNumber())
                                .airportIcaoCode(order.getAirportIcaoCode())
                                .requestedFuelVolume(order.getRequestedFuelVolume())
                                .deliveryTimeWindow(order.getDeliveryTimeWindow())
                                .status(order.getStatus())
                                .createdAt(order.getCreatedAt())
                                .build()
                ).toList()
        );

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    @DisplayName("GET /api/orders?airport=EGLL - Should filter by airport")
    void shouldFilterOrdersByAirport() throws Exception {
        FuelOrder mockOrder = FuelOrder.builder()
                .id(1L)
                .tailNumber("N12345")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(5000.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        when(orderService.getOrdersByAirport("EGLL")).thenReturn(List.of(mockOrder));
        when(orderMapper.toResponseList(any())).thenReturn(
                List.of(
                        com.aviation.fuel_order_system.model.dto.OrderResponse.builder()
                                .id(1L)
                                .airportIcaoCode("EGLL")
                                .tailNumber("N12345")
                                .requestedFuelVolume(5000.0)
                                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                                .status(OrderStatus.PENDING)
                                .createdAt(mockOrder.getCreatedAt())
                                .build()
                )
        );

        mockMvc.perform(get("/api/orders")
                        .param("airport", "EGLL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].airportIcaoCode").value("EGLL"));
    }

    @Test
    @DisplayName("GET /api/orders/{id} - Should return single order")
    void shouldReturnOrderById() throws Exception {
        FuelOrder mockOrder = FuelOrder.builder()
                .id(1L)
                .tailNumber("N12345")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(5000.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        when(orderService.getOrderById(1L)).thenReturn(mockOrder);
        when(orderMapper.toResponse(any())).thenReturn(
                com.aviation.fuel_order_system.model.dto.OrderResponse.builder()
                        .id(1L)
                        .tailNumber("N12345")
                        .airportIcaoCode("EGLL")
                        .requestedFuelVolume(5000.0)
                        .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                        .status(OrderStatus.PENDING)
                        .createdAt(mockOrder.getCreatedAt())
                        .build()
        );

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.tailNumber").value("N12345"));
    }

    @Test
    @DisplayName("PUT /api/orders/{id}/status - Should update status successfully")
    void shouldUpdateOrderStatus() throws Exception {
        UpdateStatusRequest request = UpdateStatusRequest.builder()
                .status(OrderStatus.CONFIRMED)
                .build();

        FuelOrder mockUpdatedOrder = FuelOrder.builder()
                .id(1L)
                .tailNumber("N12345")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(5000.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .status(OrderStatus.CONFIRMED)
                .createdAt(LocalDateTime.now().minusHours(1))
                .updatedAt(LocalDateTime.now())
                .build();

        when(orderService.updateOrderStatus(eq(1L), eq(OrderStatus.CONFIRMED)))
                .thenReturn(mockUpdatedOrder);
        when(orderMapper.toResponse(any())).thenReturn(
                com.aviation.fuel_order_system.model.dto.OrderResponse.builder()
                        .id(1L)
                        .tailNumber("N12345")
                        .airportIcaoCode("EGLL")
                        .requestedFuelVolume(5000.0)
                        .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                        .status(OrderStatus.CONFIRMED)
                        .createdAt(mockUpdatedOrder.getCreatedAt())
                        .updatedAt(mockUpdatedOrder.getUpdatedAt())
                        .build()
        );

        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.updatedAt").exists());
    }

    @Test
    @DisplayName("PUT /api/orders/{id}/status - Should return 400 when status is null")
    void shouldRejectNullStatus() throws Exception {
        UpdateStatusRequest request = new UpdateStatusRequest();

        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.status")
                        .value(containsString("required")));
    }
}