
package J2EE.com.example.project.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.util.MultiValueMap;
import org.springframework.security.access.prepost.PreAuthorize;
import java.net.URI;
import java.util.Map;

import J2EE.com.example.project.dto.request.OrderRequest;
import J2EE.com.example.project.dto.request.PaymentNotificationRequest;
import J2EE.com.example.project.dto.response.PaymentQrResponse;
import J2EE.com.example.project.service.PaymentService;
import J2EE.com.example.project.enums.PaymentProviderType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

        private final PaymentService paymentService;

        @PostMapping("/orders/{orderId}/vietqr")
        @PreAuthorize("hasRole('User')")
        public ResponseEntity<PaymentQrResponse> createQr(
                        @PathVariable Integer orderId) {
                return ResponseEntity.ok(
                                paymentService.createOrGetPayment(orderId));
        }

        @GetMapping("/orders/{orderId}/vietqr")
        @PreAuthorize("hasRole('User')")
        public ResponseEntity<PaymentQrResponse> getQr(
                        @PathVariable Integer orderId) {
                return ResponseEntity.ok(
                                paymentService.createOrGetPayment(orderId));
        }

        @PostMapping("/orders/{orderId}/vnpay")
        @PreAuthorize("hasRole('User')")
        public ResponseEntity<PaymentQrResponse> createVnpay(
                        @PathVariable Integer orderId) {
                log.info("Creating VNPay payment for orderId: {}", orderId);
                return ResponseEntity.ok(
                                paymentService.createGatewayPayment(
                                                orderId, PaymentProviderType.VNPAY));
        }

        @PostMapping("/orders/{orderId}/momo")
        @PreAuthorize("hasRole('User')")
        public ResponseEntity<PaymentQrResponse> createMomo(
                        @PathVariable Integer orderId) {
                log.info("Creating MoMo payment for orderId: {}", orderId);
                return ResponseEntity.ok(
                                paymentService.createGatewayPayment(
                                                orderId, PaymentProviderType.MOMO));
        }

        @PostMapping("/orders/{orderId}/confirm")
        @PreAuthorize("hasRole('User')")
        public ResponseEntity<PaymentQrResponse> confirmPayment(
                        @PathVariable Integer orderId) {
                log.info("Confirming payment for orderId: {}", orderId);
                return ResponseEntity.ok(
                                paymentService.confirmPayment(orderId));
        }

        @PostMapping("/webhooks/vietqr")
        public ResponseEntity<Map<String, String>> vietqrWebhook(
                        @Valid @RequestBody PaymentNotificationRequest request) {
                paymentService.reconcile(request);
                return ResponseEntity.ok(Map.of(
                                "status", "OK",
                                "message", "VietQR payment reconciled"));
        }

        @GetMapping("/webhooks/vnpay")
        public ResponseEntity<Map<String, String>> vnpayWebhook(
                        @RequestParam MultiValueMap<String, String> parameters) {
                return ResponseEntity.ok(
                                paymentService.handleVnpayIpn(parameters.toSingleValueMap()));
        }

        @PostMapping("/vnpay/initiate")
        @PreAuthorize("hasRole('User')")
        public ResponseEntity<PaymentQrResponse> initiateVnpayCheckout(
                        @Valid @RequestBody OrderRequest request,
                        HttpServletRequest httpRequest) {
                String origin = httpRequest.getHeader("Origin");
                log.info("Initiating VNPay checkout without creating order yet (origin={})", origin);
                return ResponseEntity.ok(paymentService.initiateVnpayCheckout(request, origin));
        }

        @PostMapping("/checkout/confirm")
        @PreAuthorize("hasRole('User')")
        public ResponseEntity<PaymentQrResponse> checkoutAndConfirm(
                        @Valid @RequestBody OrderRequest request) {
                log.info("Executing atomic checkout & payment confirmation for {}", request.getPaymentMethod());
                return ResponseEntity.ok(paymentService.checkoutAndConfirm(request));
        }

        @GetMapping("/vnpay/return")
        public ResponseEntity<Void> vnpayReturn(
                        @RequestParam MultiValueMap<String, String> parameters) {
                String redirectUrl = paymentService.handleVnpayReturnRedirect(
                                parameters.toSingleValueMap());
                return ResponseEntity.status(HttpStatus.FOUND)
                                .location(URI.create(redirectUrl))
                                .build();
        }

}
