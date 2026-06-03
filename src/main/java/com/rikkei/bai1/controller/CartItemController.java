package com.rikkei.bai1.controller;

import com.rikkei.bai1.dto.CartItemRequest;
import com.rikkei.bai1.entity.CartItem;
import com.rikkei.bai1.service.CartItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Slf4j
public class CartItemController {

    private final CartItemService service;

    @PostMapping("/add")
    public ResponseEntity<CartItem> addToCart(@Valid @RequestBody CartItemRequest request) {
        log.info("Received POST request to /api/cart/add with body: {}", request);
        CartItem savedItem = service.addOrUpdateCartItem(request);
        return ResponseEntity.ok(savedItem);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItem>> getCart(@PathVariable String userId) {
        log.info("Received GET request to /api/cart/{}", userId);
        List<CartItem> items = service.getCartItemsByUserId(userId);
        return ResponseEntity.ok(items);
    }
}
