package com.aviation.fuel_order_system.service;

import com.aviation.fuel_order_system.exception.InvalidStatusTransitionException;
import com.aviation.fuel_order_system.exception.OrderNotFoundException;
import com.aviation.fuel_order_system.model.entity.FuelOrder;
import com.aviation.fuel_order_system.model.entity.OrderStatus;
import com.aviation.fuel_order_system.repository.FuelOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FuelOrderServiceTest {

    @Mock
    private FuelOrderRepository repository;

    @InjectMocks
    private FuelOrderService service;

    private FuelOrder testOrder;

    @BeforeEach
    void setUp() {
        testOrder = FuelOrder.builder()
                .id(1L)
                .tailNumber("N12345")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(5000.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .status(OrderStatus.PENDING)
                .build();
    }

    @Test
    @DisplayName("Should create order with PENDING status")
    void shouldCreateOrderWithPendingStatus() {
        FuelOrder orderToCreate = FuelOrder.builder()
                .tailNumber("N12345")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(5000.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .build();

        when(repository.save(any(FuelOrder.class))).thenReturn(testOrder);

        FuelOrder created = service.createOrder(orderToCreate);

        assertThat(created.getStatus()).isEqualTo(OrderStatus.PENDING);
        verify(repository, times(1)).save(any(FuelOrder.class));
    }

    @Test
    @DisplayName("Should return all orders sorted by creation date")
    void shouldReturnAllOrdersSorted() {
        List<FuelOrder> expectedOrders = List.of(testOrder);
        when(repository.findAllByOrderByCreatedAtDesc()).thenReturn(expectedOrders);

        List<FuelOrder> orders = service.getAllOrders();

        assertThat(orders).hasSize(1);
        assertThat(orders.get(0)).isEqualTo(testOrder);
        verify(repository, times(1)).findAllByOrderByCreatedAtDesc();
    }

    @Test
    @DisplayName("Should filter orders by airport code")
    void shouldFilterOrdersByAirport() {
        when(repository.findByAirportIcaoCodeOrderByCreatedAtDesc("EGLL"))
                .thenReturn(List.of(testOrder));

        List<FuelOrder> orders = service.getOrdersByAirport("EGLL");

        assertThat(orders).hasSize(1);
        assertThat(orders.get(0).getAirportIcaoCode()).isEqualTo("EGLL");
        verify(repository, times(1)).findByAirportIcaoCodeOrderByCreatedAtDesc("EGLL");
    }

    @Test
    @DisplayName("Should throw exception when order not found by ID")
    void shouldThrowExceptionWhenOrderNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getOrderById(999L))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("Order not found with ID: 999");
    }

    @Test
    @DisplayName("Should allow PENDING → CONFIRMED transition")
    void shouldAllowPendingToConfirmedTransition() {
        when(repository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(repository.save(any(FuelOrder.class))).thenReturn(testOrder);

        FuelOrder updated = service.updateOrderStatus(1L, OrderStatus.CONFIRMED);

        assertThat(updated.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        verify(repository, times(1)).save(any(FuelOrder.class));
    }

    @Test
    @DisplayName("Should allow CONFIRMED → COMPLETED transition")
    void shouldAllowConfirmedToCompletedTransition() {
        testOrder.setStatus(OrderStatus.CONFIRMED);
        when(repository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(repository.save(any(FuelOrder.class))).thenReturn(testOrder);

        FuelOrder updated = service.updateOrderStatus(1L, OrderStatus.COMPLETED);

        assertThat(updated.getStatus()).isEqualTo(OrderStatus.COMPLETED);
        verify(repository, times(1)).save(any(FuelOrder.class));
    }

    @Test
    @DisplayName("Should reject PENDING → COMPLETED transition (skipping CONFIRMED)")
    void shouldRejectSkippingConfirmedStatus() {
        when(repository.findById(1L)).thenReturn(Optional.of(testOrder));

        assertThatThrownBy(() -> service.updateOrderStatus(1L, OrderStatus.COMPLETED))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessageContaining("Cannot transition from PENDING directly to COMPLETED");

        verify(repository, never()).save(any(FuelOrder.class));
    }

    @Test
    @DisplayName("Should reject backwards transition (CONFIRMED → PENDING)")
    void shouldRejectBackwardsTransition() {
        testOrder.setStatus(OrderStatus.CONFIRMED);
        when(repository.findById(1L)).thenReturn(Optional.of(testOrder));

        assertThatThrownBy(() -> service.updateOrderStatus(1L, OrderStatus.PENDING))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessageContaining("Cannot transition backwards");

        verify(repository, never()).save(any(FuelOrder.class));
    }

    @Test
    @DisplayName("Should reject modifying COMPLETED orders")
    void shouldRejectModifyingCompletedOrders() {
        testOrder.setStatus(OrderStatus.COMPLETED);
        when(repository.findById(1L)).thenReturn(Optional.of(testOrder));

        assertThatThrownBy(() -> service.updateOrderStatus(1L, OrderStatus.PENDING))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessageContaining("Cannot modify order in COMPLETED status");

        verify(repository, never()).save(any(FuelOrder.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent order")
    void shouldThrowExceptionWhenUpdatingNonExistentOrder() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateOrderStatus(999L, OrderStatus.CONFIRMED))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("Order not found with ID: 999");
    }
}