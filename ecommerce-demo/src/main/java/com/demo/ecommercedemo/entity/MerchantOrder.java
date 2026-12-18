package com.demo.ecommercedemo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "merchant_orders")
@Data
public class MerchantOrder {
	@Id
    @Column(name = "merchant_transaction_reference")
    private String merchantTransactionReference;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "product_id")
    private String productId;

    private BigDecimal amount;
    private String currency;

    @Column(name = "txn_reference")
    private String txnReference;

    @Column(name = "provider_reference")
    private String providerReference;

    @Column(name = "order_status")
    private String orderStatus; // PAYMENT_PENDING, PAID, PAYMENT_FAILED, CANCELLED

    @Column(name = "error_code")
    private String errorCode;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}
