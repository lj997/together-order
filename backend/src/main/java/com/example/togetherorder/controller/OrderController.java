package com.example.togetherorder.controller;

import com.example.togetherorder.dto.*;
import com.example.togetherorder.entity.*;
import com.example.togetherorder.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OrderController {
    private final OrderService orderService;

    @GetMapping("/restaurants")
    public ResponseEntity<List<Restaurant>> getRestaurants() {
        return ResponseEntity.ok(orderService.getRestaurants());
    }

    @PostMapping("/restaurants")
    public ResponseEntity<Restaurant> addRestaurant(@RequestBody Restaurant restaurant) {
        return ResponseEntity.ok(orderService.addRestaurant(restaurant));
    }

    @GetMapping("/orders/active")
    public ResponseEntity<List<Order>> getActiveOrders() {
        return ResponseEntity.ok(orderService.getActiveOrders());
    }

    @GetMapping("/orders/history")
    public ResponseEntity<List<Order>> getHistoryOrders() {
        return ResponseEntity.ok(orderService.getHistoryOrders());
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        return orderService.getOrderById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/orders/{id}/summary")
    public ResponseEntity<Map<String, Object>> getOrderSummary(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(orderService.getOrderSummary(id));
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/orders")
    public ResponseEntity<Order> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Order order = orderService.createOrder(request);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/orders/{id}/join")
    public ResponseEntity<?> joinOrder(@PathVariable Long id, @Valid @RequestBody JoinOrderRequest request) {
        try {
            Participant participant = orderService.joinOrder(id, request);
            return ResponseEntity.ok(participant);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/orders/{id}/participants")
    public ResponseEntity<List<Participant>> getParticipants(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getParticipants(id));
    }

    @GetMapping("/orders/{id}/items")
    public ResponseEntity<List<OrderItem>> getOrderItems(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderItems(id));
    }

    @PostMapping("/orders/{id}/items")
    public ResponseEntity<?> addItem(@PathVariable Long id, @Valid @RequestBody AddItemRequest request) {
        try {
            OrderItem item = orderService.addItem(id, request);
            return ResponseEntity.ok(item);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/orders/{orderId}/items/{itemId}")
    public ResponseEntity<?> removeItem(
            @PathVariable Long orderId,
            @PathVariable Long itemId,
            @RequestParam String nickname) {
        try {
            orderService.removeItem(orderId, itemId, nickname);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/orders/{orderId}/items/{itemId}/quantity")
    public ResponseEntity<?> updateItemQuantity(
            @PathVariable Long orderId,
            @PathVariable Long itemId,
            @RequestParam Integer quantity,
            @RequestParam String nickname) {
        try {
            orderService.updateItemQuantity(orderId, itemId, quantity, nickname);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/orders/{id}/close")
    public ResponseEntity<?> closeOrder(@PathVariable Long id, @RequestParam String ownerNickname) {
        try {
            orderService.closeOrder(id, ownerNickname);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/menu/parse")
    public ResponseEntity<List<MenuItemDto>> parseMenu(@RequestBody Map<String, String> body) {
        String text = body.get("text");
        if (text == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(orderService.parseMenuText(text));
    }
}
