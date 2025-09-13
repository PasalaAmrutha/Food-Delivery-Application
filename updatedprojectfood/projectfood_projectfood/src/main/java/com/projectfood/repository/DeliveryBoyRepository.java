package com.projectfood.repository;
import com.projectfood.entity.DeliveryBoy;


import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeliveryBoyRepository extends JpaRepository<DeliveryBoy, Long> {
    List<DeliveryBoy> findByAvailability(Boolean availability);
}