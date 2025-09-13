package com.projectfood.repository;

import com.projectfood.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface PaymentRepository extends JpaRepository<Payment, Long> {
	List<Payment> findByOrderId(Long orderId);
	Optional<Payment> findTopByOrderIdOrderByCreatedAtDesc(Long orderId);
	List<Payment> findByStatusAndPaymentMode(String status, String paymentMode);


}
