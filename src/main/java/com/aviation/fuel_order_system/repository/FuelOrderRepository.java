package com.aviation.fuel_order_system.repository;

import com.aviation.fuel_order_system.model.entity.FuelOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FuelOrderRepository extends JpaRepository<FuelOrder, Long> {

    List<FuelOrder> findByAirportIcaoCodeOrderByCreatedAtDesc(String airportIcaoCode);
    List<FuelOrder> findAllByOrderByCreatedAtDesc();

}
