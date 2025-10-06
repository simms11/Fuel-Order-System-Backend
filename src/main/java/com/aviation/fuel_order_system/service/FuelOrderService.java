package com.aviation.fuel_order_system.service;

import com.aviation.fuel_order_system.exception.InvalidStatusTransitionException;
import com.aviation.fuel_order_system.exception.OrderNotFoundException;
import com.aviation.fuel_order_system.model.entity.FuelOrder;
import com.aviation.fuel_order_system.model.entity.OrderStatus;
import com.aviation.fuel_order_system.repository.FuelOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FuelOrderService {

    private final FuelOrderRepository repository;

    public FuelOrder createOrder(FuelOrder order) {
        log.info("Creating new fuel order for tail number: {}, airport: {}",
                order.getTailNumber(), order.getAirportIcaoCode());

        order.setStatus(OrderStatus.PENDING);

        FuelOrder savedOrder = repository.save(order);

        log.info("Order created successfully with ID: {}", savedOrder.getId());

        return savedOrder;
    }

    @Transactional(readOnly = true)
    public List<FuelOrder> getAllOrders() {
        log.debug("Retrieving all fuel orders");
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<FuelOrder> getOrdersByAirport(String airportIcaoCode) {
        log.debug("Filtering orders by airport: {}", airportIcaoCode);
        return repository.findByAirportIcaoCodeOrderByCreatedAtDesc(airportIcaoCode);
    }

    @Transactional(readOnly = true)
    public FuelOrder getOrderById(Long id) {
        log.debug("Retrieving order with ID: {}", id);
        return repository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + id));
    }

    public FuelOrder updateOrderStatus(Long id, OrderStatus newStatus) {
        log.info("Attempting to update order {} to status: {}", id, newStatus);

        FuelOrder order = repository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + id));

        OrderStatus currentStatus = order.getStatus();

        if(currentStatus == OrderStatus.COMPLETED) {
            log.warn("Attempted to modify completed order: {}", id);
            throw new InvalidStatusTransitionException(
                    "Cannot modify order in COMPLETED status"
            );
        }

        if(currentStatus == OrderStatus.PENDING && newStatus == OrderStatus.COMPLETED) {
            log.warn("Attempted to skip CONFIRMED status for order: {}", id);
            throw new InvalidStatusTransitionException(
                    "Cannot transition from PENDING directly to COMPLETED. Must go through CONFIRMED first."
            );
        }

        if (isBackwardsTransition(currentStatus, newStatus)) {
            log.warn("Attempted backwards transition from {} to {} for order: {}",
                    currentStatus, newStatus, id);
            throw new InvalidStatusTransitionException(
                    String.format("Cannot transition backwards from %s to %s", currentStatus, newStatus)
            );
        }

        order.setStatus(newStatus);
        FuelOrder updatedOrder = repository.save(order);

        log.info("Order {} status updated from {} to {}", id, currentStatus, newStatus);
        return updatedOrder;
    }

    private boolean isBackwardsTransition(OrderStatus current, OrderStatus desired) {
        int currentOrder = getStatusOrder(current);
        int desiredOrder = getStatusOrder(desired);

        return desiredOrder < currentOrder;
    }

    private int getStatusOrder(OrderStatus status){
        return switch (status) {
            case PENDING -> 0;
            case CONFIRMED -> 1;
            case COMPLETED -> 2;
        };
    }
}