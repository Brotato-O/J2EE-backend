package J2EE.com.example.project;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import J2EE.com.example.project.configuration.VietQrProperties;
import J2EE.com.example.project.dto.request.PaymentNotificationRequest;
import J2EE.com.example.project.dto.response.PaymentQrResponse;
import J2EE.com.example.project.entity.KhachHang;
import J2EE.com.example.project.entity.Order;
import J2EE.com.example.project.entity.Payment;
import J2EE.com.example.project.enums.FulfillmentStatus;
import J2EE.com.example.project.enums.PaymentMethod;
import J2EE.com.example.project.enums.PaymentProviderType;
import J2EE.com.example.project.enums.PaymentStatus;
import J2EE.com.example.project.integration.MockVietQrProvider;
import J2EE.com.example.project.repository.CartItemRepository;
import J2EE.com.example.project.repository.CartRepository;
import J2EE.com.example.project.repository.KhachHangRepository;
import J2EE.com.example.project.repository.OrderRepository;
import J2EE.com.example.project.repository.PaymentRepository;
import J2EE.com.example.project.repository.PaymentTransactionRepository;
import J2EE.com.example.project.repository.PaymentWebhookEventRepository;
import J2EE.com.example.project.service.FulfillmentService;
import J2EE.com.example.project.service.OrderLifecycleService;
import J2EE.com.example.project.service.OrderService;
import J2EE.com.example.project.service.impl.PaymentServiceImpl;

class PaymentServiceImplTest {

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void rejectsNotificationWithWrongAmount() {
        OrderRepository orders = mock(OrderRepository.class);
        PaymentRepository payments = mock(PaymentRepository.class);
        PaymentTransactionRepository transactions = mock(PaymentTransactionRepository.class);
        PaymentWebhookEventRepository events = mock(PaymentWebhookEventRepository.class);
        OrderLifecycleService lifecycle = mock(OrderLifecycleService.class);
        FulfillmentService fulfillmentService = mock(FulfillmentService.class);
        KhachHangRepository khachHangRepository = mock(KhachHangRepository.class);
        VietQrProperties properties = new VietQrProperties();
        properties.setExpiration(Duration.ofMinutes(15));
        PaymentServiceImpl service = new PaymentServiceImpl(
                orders, payments, transactions, events, lifecycle,
                new MockVietQrProvider(), List.of(), properties, new ObjectMapper(),
                fulfillmentService, khachHangRepository,
                mock(CartRepository.class), mock(CartItemRepository.class),
                mock(OrderService.class), mock(TransactionTemplate.class));

        Payment payment = Payment.builder()
                .order(Order.builder().id(1).build())
                .transactionReference("REF-1")
                .amount(BigDecimal.TEN)
                .receivingAccount("123")
                .status(PaymentStatus.PENDING)
                .expiresAt(Instant.now().plusSeconds(600))
                .build();
        when(orders.findByIdForUpdate(1)).thenReturn(Optional.of(payment.getOrder()));
        when(payments.findByTransactionReferenceForUpdate("REF-1")).thenReturn(Optional.of(payment));

        PaymentNotificationRequest request = new PaymentNotificationRequest();
        request.setNotificationId("N1");
        request.setTransactionId("T1");
        request.setTransactionReference("REF-1");
        request.setAmount(BigDecimal.ONE);
        request.setReceivingAccount("123");

        assertThrows(IllegalArgumentException.class, () -> service.reconcile(request));
        verify(transactions, never()).save(any());
        verify(fulfillmentService, never()).createShipment(any());
    }

    @Test
    void reconcileMarksPaymentSuccessAndTriggersAutoFulfillment() {
        OrderRepository orders = mock(OrderRepository.class);
        PaymentRepository payments = mock(PaymentRepository.class);
        PaymentTransactionRepository transactions = mock(PaymentTransactionRepository.class);
        PaymentWebhookEventRepository events = mock(PaymentWebhookEventRepository.class);
        OrderLifecycleService lifecycle = mock(OrderLifecycleService.class);
        FulfillmentService fulfillmentService = mock(FulfillmentService.class);
        KhachHangRepository khachHangRepository = mock(KhachHangRepository.class);
        VietQrProperties properties = new VietQrProperties();
        properties.setExpiration(Duration.ofMinutes(15));

        PaymentServiceImpl service = new PaymentServiceImpl(
                orders, payments, transactions, events, lifecycle,
                new MockVietQrProvider(), List.of(), properties, new ObjectMapper(),
                fulfillmentService, khachHangRepository,
                mock(CartRepository.class), mock(CartItemRepository.class),
                mock(OrderService.class), mock(TransactionTemplate.class));

        Order order = Order.builder().id(10).status("NEW").paymentMethod(PaymentMethod.VIETQR).build();
        Payment payment = Payment.builder()
                .id(100L)
                .order(order)
                .transactionReference("REF-10")
                .amount(new BigDecimal("450000"))
                .receivingAccount("123456")
                .provider(PaymentProviderType.VIETQR)
                .status(PaymentStatus.PENDING)
                .expiresAt(Instant.now().plusSeconds(600))
                .build();

        when(orders.findByIdForUpdate(10)).thenReturn(Optional.of(order));
        when(payments.findByTransactionReferenceForUpdate("REF-10")).thenReturn(Optional.of(payment));
        when(payments.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(10, PaymentStatus.SUCCESS))
                .thenReturn(Optional.empty());
        when(events.findByProviderAndNotificationId("VIETQR", "N-10")).thenReturn(Optional.empty());
        when(transactions.existsByProviderAndProviderTransactionId(PaymentProviderType.VIETQR, "T-10"))
                .thenReturn(false);

        PaymentNotificationRequest request = new PaymentNotificationRequest();
        request.setNotificationId("N-10");
        request.setTransactionId("T-10");
        request.setTransactionReference("REF-10");
        request.setAmount(new BigDecimal("450000"));
        request.setReceivingAccount("123456");
        request.setTransactionTime(Instant.now());

        service.reconcile(request);

        assertEquals(PaymentStatus.SUCCESS, payment.getStatus());
        verify(payments).saveAndFlush(payment);
        verify(lifecycle).tryTransition(order, FulfillmentStatus.CONFIRMED, "VIETQR payment reconciled");
        verify(fulfillmentService).createShipment(10);
    }

    @Test
    void confirmPaymentReconcilesForOwnerAndTriggersShipment() {
        OrderRepository orders = mock(OrderRepository.class);
        PaymentRepository payments = mock(PaymentRepository.class);
        PaymentTransactionRepository transactions = mock(PaymentTransactionRepository.class);
        PaymentWebhookEventRepository events = mock(PaymentWebhookEventRepository.class);
        OrderLifecycleService lifecycle = mock(OrderLifecycleService.class);
        FulfillmentService fulfillmentService = mock(FulfillmentService.class);
        KhachHangRepository khachHangRepository = mock(KhachHangRepository.class);
        VietQrProperties properties = new VietQrProperties();
        properties.setExpiration(Duration.ofMinutes(15));

        PaymentServiceImpl service = new PaymentServiceImpl(
                orders, payments, transactions, events, lifecycle,
                new MockVietQrProvider(), List.of(), properties, new ObjectMapper(),
                fulfillmentService, khachHangRepository,
                mock(CartRepository.class), mock(CartItemRepository.class),
                mock(OrderService.class), mock(TransactionTemplate.class));

        KhachHang customer = KhachHang.builder().id(4).email("user@gmail.com").build();
        Order order = Order.builder()
                .id(20)
                .khachHang(customer)
                .status("NEW")
                .totalPrice(900000)
                .paymentMethod(PaymentMethod.VNPAY)
                .build();
        Payment payment = Payment.builder()
                .id(200L)
                .order(order)
                .transactionReference("ORD-20-ABC")
                .amount(new BigDecimal("900000"))
                .provider(PaymentProviderType.VNPAY)
                .status(PaymentStatus.PENDING)
                .expiresAt(Instant.now().plusSeconds(600))
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user@gmail.com", null, List.of()));
        when(khachHangRepository.findByEmail("user@gmail.com")).thenReturn(Optional.of(customer));
        when(orders.findByIdForUpdate(20)).thenReturn(Optional.of(order));
        when(payments.findByOrderIdOrderByCreatedAtDesc(20)).thenReturn(List.of(payment));
        when(payments.findByTransactionReferenceForUpdate("ORD-20-ABC")).thenReturn(Optional.of(payment));
        when(payments.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(20, PaymentStatus.SUCCESS))
                .thenReturn(Optional.empty());
        when(events.findByProviderAndNotificationId(any(), any())).thenReturn(Optional.empty());
        when(transactions.existsByProviderAndProviderTransactionId(any(), any())).thenReturn(false);

        PaymentQrResponse response = service.confirmPayment(20);

        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
        assertEquals(PaymentStatus.SUCCESS, payment.getStatus());
        verify(fulfillmentService).createShipment(20);
    }
}
