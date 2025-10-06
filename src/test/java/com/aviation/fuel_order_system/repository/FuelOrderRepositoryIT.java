package com.aviation.fuel_order_system.repository;

import com.aviation.fuel_order_system.model.entity.FuelOrder;
import com.aviation.fuel_order_system.model.entity.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class FuelOrderRepositoryIT {

    @Autowired
    private FuelOrderRepository repository;

    private FuelOrder testOrder;

    @BeforeEach
    void setUp() {
        repository.deleteAll();

        testOrder = FuelOrder.builder()
                .tailNumber("N12345")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(5000.0)
                .deliveryTimeWindow("2025-10-05 14:00 - 16:00")
                .status(OrderStatus.PENDING)
                .build();
    }

    @Test
    void shouldSaveAndRetrieveFuelOrder() {
        FuelOrder saved = repository.save(testOrder);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(saved.getDeliveryTimeWindow()).isEqualTo("2025-10-05 14:00 - 16:00");
    }

    @Test
    void shouldFindOrdersByAirportCode() {
        repository.save(testOrder);

        FuelOrder kjfkOrder = FuelOrder.builder()
                .tailNumber("N67890")
                .airportIcaoCode("KJFK")
                .requestedFuelVolume(3000.0)
                .deliveryTimeWindow("2025-10-06 10:00 - 12:00")
                .build();
        repository.save(kjfkOrder);

        List<FuelOrder> egllOrders = repository.findByAirportIcaoCodeOrderByCreatedAtDesc("EGLL");

        assertThat(egllOrders).hasSize(1);
        assertThat(egllOrders.get(0).getAirportIcaoCode()).isEqualTo("EGLL");
        assertThat(egllOrders.get(0).getTailNumber()).isEqualTo("N12345");
    }

    @Test
    void shouldReturnOrdersInDescendingOrder() {
        FuelOrder order1 = repository.save(testOrder);

        FuelOrder order2 = FuelOrder.builder()
                .tailNumber("G-ABCD")
                .airportIcaoCode("EGLL")
                .requestedFuelVolume(4000.0)
                .deliveryTimeWindow("2025-10-05 16:00 - 18:00")
                .build();
        FuelOrder savedOrder2 = repository.save(order2);

        List<FuelOrder> orders = repository.findAllByOrderByCreatedAtDesc();

        assertThat(orders).hasSize(2);
        assertThat(orders.get(0).getId()).isEqualTo(savedOrder2.getId());
        assertThat(orders.get(1).getId()).isEqualTo(order1.getId());
    }

    @Test
    void shouldUpdateOrderStatus() {
        FuelOrder saved = repository.save(testOrder);
        Long orderId = saved.getId();

        repository.flush();

        FuelOrder orderToUpdate = repository.findById(orderId).orElseThrow();
        orderToUpdate.setStatus(OrderStatus.CONFIRMED);
        repository.save(orderToUpdate);

        repository.flush();

        FuelOrder retrieved = repository.findById(orderId).orElseThrow();
        assertThat(retrieved.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(retrieved.getUpdatedAt()).isNotNull();
    }
}