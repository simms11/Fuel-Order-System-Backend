package com.aviation.fuel_order_system.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "fuel_orders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuelOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tail number is required")
    @Column(nullable = false, length = 20)
    private String tailNumber;

    @NotBlank(message = "Airport ICAO code is required")
    @Pattern(regexp = "^[A-Z]{4}$", message = "ICAO code must be exactly 4 uppercase letters")
    @Column(nullable = false, length = 4)
    private String airportIcaoCode;

    @NotNull(message = "Requested fuel volume is required")
    @Positive(message = "Fuel volume must be greater than 0")
    @Column(nullable = false)
    private Double requestedFuelVolume;

    @NotBlank(message = "Delivery time window is required")
    @Column(nullable = false, length = 100)
    private String deliveryTimeWindow;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;

    @PreUpdate
    protected void onUpdate(){
        this.updatedAt = LocalDateTime.now();
    }
}