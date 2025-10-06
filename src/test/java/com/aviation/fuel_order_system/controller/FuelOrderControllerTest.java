package com.aviation.fuel_order_system.controller;

import com.aviation.fuel_order_system.mapper.OrderMapper;
import com.aviation.fuel_order_system.model.dto.CreateOrderRequest;
import com.aviation.fuel_order_system.model.dto.OrderResponse;
import com.aviation.fuel_order_system.model.dto.UpdateStatusRequest;
import com.aviation.fuel_order_system.model.entity.FuelOrder;
import com.aviation.fuel_order_system.model.entity.OrderStatus;
import com.aviation.fuel_order_system.service.FuelOrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FuelOrderControllerTest {

    @Mock
    private FuelOrderService orderService;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private FuelOrderController controller;

    private CreateOrderRequest createRequest;
    private FuelOrder mockOrder;
    private OrderResponse mockResponse;

    @BeforeEach
    void setUp() {
        createRequest = CreateOrderRequest.builder()
                .tailNumber("N12345")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(5000.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .build();

        mockOrder = FuelOrder.builder()
                .id(1L)
                .tailNumber("N12345")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(5000.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        mockResponse = OrderResponse.builder()
                .id(1L)
                .tailNumber("N12345")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(5000.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .status(OrderStatus.PENDING)
                .createdAt(mockOrder.getCreatedAt())
                .build();
    }

    @Test
    @DisplayName("createOrder - Should return 201 with created order")
    void shouldCreateOrderSuccessfully() {
        // Arrange
        when(orderMapper.toEntity(createRequest)).thenReturn(mockOrder);
        when(orderService.createOrder(mockOrder)).thenReturn(mockOrder);
        when(orderMapper.toResponse(mockOrder)).thenReturn(mockResponse);

        // Act
        ResponseEntity<OrderResponse> response = controller.createOrder(createRequest);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getStatus()).isEqualTo(OrderStatus.PENDING);

        verify(orderMapper).toEntity(createRequest);
        verify(orderService).createOrder(mockOrder);
        verify(orderMapper).toResponse(mockOrder);
    }

    @Test
    @DisplayName("getAllOrders - Should return all orders when no filter")
    void shouldReturnAllOrdersWithoutFilter() {
        // Arrange
        List<FuelOrder> mockOrders = List.of(mockOrder);
        List<OrderResponse> mockResponses = List.of(mockResponse);

        when(orderService.getAllOrders()).thenReturn(mockOrders);
        when(orderMapper.toResponseList(mockOrders)).thenReturn(mockResponses);

        // Act
        ResponseEntity<List<OrderResponse>> response = controller.getAllOrders(null);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getId()).isEqualTo(1L);

        verify(orderService).getAllOrders();
        verify(orderService, never()).getOrdersByAirport(any());
        verify(orderMapper).toResponseList(mockOrders);
    }

    @Test
    @DisplayName("getAllOrders - Should filter by airport when parameter provided")
    void shouldFilterOrdersByAirport() {
        // Arrange
        List<FuelOrder> mockOrders = List.of(mockOrder);
        List<OrderResponse> mockResponses = List.of(mockResponse);

        when(orderService.getOrdersByAirport("EGLL")).thenReturn(mockOrders);
        when(orderMapper.toResponseList(mockOrders)).thenReturn(mockResponses);

        // Act
        ResponseEntity<List<OrderResponse>> response = controller.getAllOrders("EGLL");

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getAirportIcaoCode()).isEqualTo("EGLL");

        verify(orderService).getOrdersByAirport("EGLL");
        verify(orderService, never()).getAllOrders();
        verify(orderMapper).toResponseList(mockOrders);
    }

    @Test
    @DisplayName("getAllOrders - Should treat blank airport param as no filter")
    void shouldTreatBlankAirportAsNoFilter() {
        // Arrange
        List<FuelOrder> mockOrders = List.of(mockOrder);
        List<OrderResponse> mockResponses = List.of(mockResponse);

        when(orderService.getAllOrders()).thenReturn(mockOrders);
        when(orderMapper.toResponseList(mockOrders)).thenReturn(mockResponses);

        // Act
        ResponseEntity<List<OrderResponse>> response = controller.getAllOrders("   ");

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        verify(orderService).getAllOrders();
        verify(orderService, never()).getOrdersByAirport(any());
    }

    @Test
    @DisplayName("getOrderById - Should return single order")
    void shouldReturnOrderById() {
        // Arrange
        when(orderService.getOrderById(1L)).thenReturn(mockOrder);
        when(orderMapper.toResponse(mockOrder)).thenReturn(mockResponse);

        // Act
        ResponseEntity<OrderResponse> response = controller.getOrderById(1L);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getTailNumber()).isEqualTo("N12345");

        verify(orderService).getOrderById(1L);
        verify(orderMapper).toResponse(mockOrder);
    }

    @Test
    @DisplayName("updateOrderStatus - Should update status successfully")
    void shouldUpdateOrderStatus() {
        // Arrange
        UpdateStatusRequest request = UpdateStatusRequest.builder()
                .status(OrderStatus.CONFIRMED)
                .build();

        FuelOrder updatedOrder = FuelOrder.builder()
                .id(1L)
                .tailNumber("N12345")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(5000.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .status(OrderStatus.CONFIRMED)
                .createdAt(LocalDateTime.now().minusHours(1))
                .updatedAt(LocalDateTime.now())
                .build();

        OrderResponse updatedResponse = OrderResponse.builder()
                .id(1L)
                .tailNumber("N12345")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(5000.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .status(OrderStatus.CONFIRMED)
                .createdAt(updatedOrder.getCreatedAt())
                .updatedAt(updatedOrder.getUpdatedAt())
                .build();

        when(orderService.updateOrderStatus(1L, OrderStatus.CONFIRMED))
                .thenReturn(updatedOrder);
        when(orderMapper.toResponse(updatedOrder)).thenReturn(updatedResponse);

        // Act
        ResponseEntity<OrderResponse> response = controller.updateOrderStatus(1L, request);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(response.getBody().getUpdatedAt()).isNotNull();

        verify(orderService).updateOrderStatus(1L, OrderStatus.CONFIRMED);
        verify(orderMapper).toResponse(updatedOrder);
    }

    @Test
    @DisplayName("getAllOrders - Should return empty list when no orders exist")
    void shouldReturnEmptyListWhenNoOrders() {
        // Arrange
        when(orderService.getAllOrders()).thenReturn(List.of());
        when(orderMapper.toResponseList(List.of())).thenReturn(List.of());

        // Act
        ResponseEntity<List<OrderResponse>> response = controller.getAllOrders(null);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();

        verify(orderService).getAllOrders();
    }
}