package com.rikkei.bai1.service;

import com.rikkei.bai1.dto.CartItemRequest;
import com.rikkei.bai1.entity.CartItem;
import com.rikkei.bai1.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartItemService {
    private final CartItemRepository repository;

    public CartItem addOrUpdateCartItem(CartItemRequest request) {
        log.info("Processing add to cart request for userId: {}, productId: {}, quantity: {}", 
                 request.getUserId(), request.getProductId(), request.getQuantity());

        // Bẫy dữ liệu (Data Trap): check if productId is empty or quantity = 0
        // Mặc dù @Valid ở Controller đã chặn nhưng yêu cầu có thể bắt ghi log hành vi bất thường
        if (request.getProductId() == null || request.getProductId().trim().isEmpty()) {
            log.warn("Abnormal behavior detected: userId {} attempted to add an empty productId", request.getUserId());
        }
        if (request.getQuantity() != null && request.getQuantity() <= 0) {
            log.warn("Abnormal behavior detected: userId {} attempted to add product {} with quantity {}", 
                     request.getUserId(), request.getProductId(), request.getQuantity());
        }

        Optional<CartItem> existingItem = repository.findByUserIdAndProductId(request.getUserId(), request.getProductId());
        
        CartItem item;
        if (existingItem.isPresent()) {
            item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            log.info("Product already in cart. Updating quantity. New quantity: {}", item.getQuantity());
        } else {
            item = CartItem.builder()
                    .userId(request.getUserId())
                    .productId(request.getProductId())
                    .quantity(request.getQuantity())
                    .build();
            log.info("Product not in cart. Creating new cart item.");
        }
        
        CartItem savedItem = repository.save(item);
        log.info("Successfully saved cart item with id: {}", savedItem.getId());
        return savedItem;
    }

    public List<CartItem> getCartItemsByUserId(String userId) {
        log.info("Fetching cart items for userId: {}", userId);
        return repository.findByUserId(userId);
    }
}
