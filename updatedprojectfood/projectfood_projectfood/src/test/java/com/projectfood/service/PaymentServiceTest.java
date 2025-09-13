package com.projectfood.service;



import com.projectfood.entity.Order;
import com.projectfood.entity.Payment;
import com.projectfood.repository.OrderRepository;
import com.projectfood.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PaymentServiceTest {

    @InjectMocks
    private PaymentService paymentService;

    @Mock
    private PaymentRepository paymentRepo;

    @Mock
    private OrderRepository orderRepo;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testProcessOnlinePayment_Success() {
        Long orderId = 1L;
        Double amount = 100.0;
        String mode = "ONLINE";
        String txnId = "txn123";

        Order order = new Order();
        order.setId(orderId);

        when(orderRepo.findById(orderId)).thenReturn(Optional.of(order));
        when(paymentRepo.save(any(Payment.class))).thenAnswer(i -> i.getArguments()[0]);
        when(orderRepo.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        Payment payment = paymentService.processPayment(orderId, amount, mode, txnId);

        assertEquals(amount, payment.getAmount());
        assertEquals("SUCCESSFUL", payment.getStatus());
        assertEquals(mode, payment.getpaymentMode());
        assertNotNull(payment.getTransactionId());
        assertEquals("PAID", order.getStatus());

        verify(paymentRepo, times(1)).save(payment);
        verify(orderRepo, times(1)).save(order);
    }

    @Test
    public void testProcessCodPayment_SetsPendingStatus() {
        Long orderId = 2L;
        Double amount = 50.0;
        String mode = "COD";

        Order order = new Order();
        order.setId(orderId);

        when(orderRepo.findById(orderId)).thenReturn(Optional.of(order));
        when(paymentRepo.save(any(Payment.class))).thenAnswer(i -> i.getArguments()[0]);
        when(orderRepo.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        Payment payment = paymentService.processPayment(orderId, amount, mode, null);

        assertEquals(amount, payment.getAmount());
        assertEquals("PENDING", payment.getStatus());
        assertEquals(mode, payment.getpaymentMode());
        assertNull(payment.getTransactionId());
        assertEquals("PENDING_PAYMENT", order.getStatus());

        verify(paymentRepo, times(1)).save(payment);
        verify(orderRepo, times(1)).save(order);
    }

    @Test
    public void testGetPendingCodPayments_ReturnsFilteredList() {
        Payment p1 = mock(Payment.class);
        Payment p2 = mock(Payment.class);

        when(paymentRepo.findByStatusAndPaymentMode("PENDING", "COD"))
            .thenReturn(Arrays.asList(p1, p2));

        List<Payment> result = paymentService.getPendingCodPayments();
        assertEquals(2, result.size());
        verify(paymentRepo, times(1)).findByStatusAndPaymentMode("PENDING", "COD");
    }

    @Test
    public void testConfirmCodPaymentById_Success() {
        Long paymentId = 100L;
        Long orderId = 10L;

        Payment payment = new Payment();
        payment.setId(paymentId);
        payment.setOrderId(orderId);
        payment.setStatus("PENDING");
        payment.setpaymentMode("COD");

        Order order = new Order();
        order.setId(orderId);
        order.setStatus("PENDING_PAYMENT");

        when(paymentRepo.findById(paymentId)).thenReturn(Optional.of(payment));
        when(orderRepo.findById(orderId)).thenReturn(Optional.of(order));
        when(paymentRepo.save(any(Payment.class))).thenAnswer(i -> i.getArguments()[0]);
        when(orderRepo.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        paymentService.confirmCodPaymentById(paymentId);

        assertEquals("SUCCESSFUL", payment.getStatus());
        assertEquals("PAID", order.getStatus());

        verify(paymentRepo, times(1)).save(payment);
        verify(orderRepo, times(1)).save(order);
    }

    @Test
    public void testConfirmCodPaymentById_InvalidStatus_Throws() {
        Long paymentId = 101L;
        Payment payment = new Payment();
        payment.setId(paymentId);
        payment.setStatus("SUCCESSFUL");
        payment.setpaymentMode("COD");

        when(paymentRepo.findById(paymentId)).thenReturn(Optional.of(payment));

        Exception ex = assertThrows(RuntimeException.class, () -> {
            paymentService.confirmCodPaymentById(paymentId);
        });

        assertTrue(ex.getMessage().contains("Invalid payment status or mode"));
    }

    @Test
    public void testGetPaymentByOrderId_ReturnsPayment() {
        Long orderId = 5L;
        Payment payment = new Payment();

        when(paymentRepo.findTopByOrderIdOrderByCreatedAtDesc(orderId)).thenReturn(Optional.of(payment));

        Payment result = paymentService.getPaymentByOrderId(orderId);
        assertNotNull(result);
    }

    @Test
    public void testGetPaymentByOrderId_ReturnsNull() {
        Long orderId = 6L;

        when(paymentRepo.findTopByOrderIdOrderByCreatedAtDesc(orderId)).thenReturn(Optional.empty());

        Payment result = paymentService.getPaymentByOrderId(orderId);
        assertNull(result);
    }
}
