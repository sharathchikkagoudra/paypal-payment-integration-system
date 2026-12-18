package com.demo.ecommercedemo.service;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.demo.ecommercedemo.dto.CheckoutRequest;
import com.demo.ecommercedemo.dto.CompleteOrderRequest;
import com.demo.ecommercedemo.dto.ErrorResponse;
import com.demo.ecommercedemo.dto.OrderResponse;
import com.demo.ecommercedemo.dto.PisCreatePaymentRequest;
import com.demo.ecommercedemo.dto.PisInitiatePaymentRequest;
import com.demo.ecommercedemo.entity.MerchantOrder;
import com.demo.ecommercedemo.entity.Product;
import com.demo.ecommercedemo.exception.EcommerceException;
import com.demo.ecommercedemo.repository.MerchantOrderRepository;
import com.demo.ecommercedemo.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderService {

    private final ProductRepository productRepository;
    private final MerchantOrderRepository orderRepository;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Value("${payment.service.base-url}")
    private String paymentServiceBaseUrl;

    @Value("${ecommerce.base-url}")
    private String ecommerceBaseUrl;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public OrderResponse initiateCheckout(CheckoutRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new EcommerceException("10001", "Product not found", HttpStatus.NOT_FOUND));

        String merchantTxnRef = "MERCHANT-TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        MerchantOrder order = new MerchantOrder();
        order.setMerchantTransactionReference(merchantTxnRef);
        order.setUserId(request.getUserId());
        order.setProductId(product.getId());
        order.setAmount(product.getPrice());
        order.setCurrency(product.getCurrency());
        order.setOrderStatus("PAYMENT_PENDING");
        orderRepository.save(order);

        try {
            PisCreatePaymentRequest createReq = PisCreatePaymentRequest.builder()
                    .userId(request.getUserId())
                    .paymentMethod("APM")
                    .provider("PAYPAL")
                    .paymentType("SALE")
                    .amount(product.getPrice())
                    .currency(product.getCurrency())
                    .merchantTransactionReference(merchantTxnRef)
                    .build();

            OrderResponse createResp = restClient.post()
                    .uri(paymentServiceBaseUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(createReq)
                    .retrieve()
                    .body(OrderResponse.class);

            String txnRef = createResp.getTxnReference();
            order.setTxnReference(txnRef);

            PisInitiatePaymentRequest initiateReq = PisInitiatePaymentRequest.builder()
                    .returnUrl(ecommerceBaseUrl + "/index.html?step=return&txnReference=" + txnRef + "&orderRef=" + merchantTxnRef)
                    .cancelUrl(ecommerceBaseUrl + "/index.html?step=cancel&txnReference=" + txnRef + "&orderRef=" + merchantTxnRef)
                    .build();

            OrderResponse initiateResp = restClient.post()
                    .uri(paymentServiceBaseUrl + "/" + txnRef + "/initiate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(initiateReq)
                    .retrieve()
                    .body(OrderResponse.class);

            order.setProviderReference(initiateResp.getProviderReference());
            orderRepository.save(order);

            return OrderResponse.builder()
                    .merchantTransactionReference(merchantTxnRef)
                    .orderStatus(order.getOrderStatus())
                    .txnReference(txnRef)
                    .txnStatus(initiateResp.getTxnStatus())
                    .providerReference(initiateResp.getProviderReference())
                    .redirectUrl(initiateResp.getRedirectUrl())
                    .build();

        } catch (RestClientResponseException ex) {
            throw handlePisError(order, ex);
        }
    }

    public OrderResponse completeOrder(CompleteOrderRequest request) {
        MerchantOrder order = orderRepository.findById(request.getMerchantTransactionReference())
                .orElseThrow(() -> new EcommerceException("10002", "Order not found", HttpStatus.NOT_FOUND));

        try {
            OrderResponse captureResp = restClient.post()
                    .uri(paymentServiceBaseUrl + "/" + request.getTxnReference() + "/capture")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("")
                    .retrieve()
                    .body(OrderResponse.class);

            order.setOrderStatus("SUCCESS".equalsIgnoreCase(captureResp.getTxnStatus()) ? "PAID" : "PAYMENT_FAILED");
            orderRepository.save(order);

            return OrderResponse.builder()
                    .merchantTransactionReference(order.getMerchantTransactionReference())
                    .orderStatus(order.getOrderStatus())
                    .txnReference(captureResp.getTxnReference())
                    .txnStatus(captureResp.getTxnStatus())
                    .providerReference(captureResp.getProviderReference())
                    .build();

        } catch (RestClientResponseException ex) {
            throw handlePisError(order, ex);
        }
    }

    public OrderResponse cancelOrder(String merchantTransactionReference) {
        MerchantOrder order = orderRepository.findById(merchantTransactionReference)
                .orElseThrow(() -> new EcommerceException("10002", "Order not found", HttpStatus.NOT_FOUND));

        order.setOrderStatus("CANCELLED");
        orderRepository.save(order);

        return OrderResponse.builder()
                .merchantTransactionReference(order.getMerchantTransactionReference())
                .orderStatus(order.getOrderStatus())
                .build();
    }

    private EcommerceException handlePisError(MerchantOrder order, RestClientResponseException ex) {
        log.error("PIS error for order {}: {}", order.getMerchantTransactionReference(), ex.getResponseBodyAsString());
        order.setOrderStatus("PAYMENT_FAILED");
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        if (status == null) status = HttpStatus.INTERNAL_SERVER_ERROR;

        try {
            ErrorResponse err = objectMapper.readValue(ex.getResponseBodyAsString(), ErrorResponse.class);
            order.setErrorCode(err.getErrorCode());
            order.setErrorMessage(err.getErrorMessage());
            orderRepository.save(order);
            return new EcommerceException(err.getErrorCode(), err.getErrorMessage(), status);
        } catch (Exception e) {
            order.setErrorCode(String.valueOf(status.value()));
            order.setErrorMessage(ex.getResponseBodyAsString());
            orderRepository.save(order);
            return new EcommerceException(String.valueOf(status.value()), ex.getResponseBodyAsString(), status);
        }
    }
}
