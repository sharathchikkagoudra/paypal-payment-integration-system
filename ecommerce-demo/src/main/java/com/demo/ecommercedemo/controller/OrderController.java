package com.demo.ecommercedemo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.ecommercedemo.dto.CheckoutRequest;
import com.demo.ecommercedemo.dto.CompleteOrderRequest;
import com.demo.ecommercedemo.dto.OrderResponse;
import com.demo.ecommercedemo.entity.Product;
import com.demo.ecommercedemo.service.OrderService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class OrderController {
	
	private final OrderService orderService;
	
	@GetMapping("/products")
    public ResponseEntity<List<Product>> getProducts() {
        return ResponseEntity.ok(orderService.getAllProducts());
    }

    @PostMapping("/orders/checkout")
    public ResponseEntity<OrderResponse> checkout(@RequestBody CheckoutRequest request) {
        return ResponseEntity.ok(orderService.initiateCheckout(request));
    }

    @PostMapping("/orders/complete")
    public ResponseEntity<OrderResponse> completeOrder(@RequestBody CompleteOrderRequest request) {
        return ResponseEntity.ok(orderService.completeOrder(request));
    }

    @PostMapping("/orders/{merchantTransactionReference}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable String merchantTransactionReference) {
        return ResponseEntity.ok(orderService.cancelOrder(merchantTransactionReference));
    }

}
