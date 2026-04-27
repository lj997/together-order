package com.example.togetherorder.service;

import com.example.togetherorder.dto.*;
import com.example.togetherorder.entity.*;
import com.example.togetherorder.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderMapper orderMapper;
    private final ParticipantMapper participantMapper;
    private final OrderItemMapper orderItemMapper;
    private final RestaurantMapper restaurantMapper;

    public List<Order> getActiveOrders() {
        List<Order> orders = orderMapper.findActiveOrders();
        return orders.stream()
                .peek(this::checkAndUpdateStatus)
                .filter(order -> "ACTIVE".equals(order.getStatus()))
                .collect(Collectors.toList());
    }

    public List<Order> getHistoryOrders() {
        return orderMapper.findHistoryOrders();
    }

    public Optional<Order> getOrderById(Long id) {
        Optional<Order> orderOpt = orderMapper.findById(id);
        orderOpt.ifPresent(this::checkAndUpdateStatus);
        return orderOpt;
    }

    private void checkAndUpdateStatus(Order order) {
        if ("ACTIVE".equals(order.getStatus()) && order.getDeadline().isBefore(LocalDateTime.now())) {
            orderMapper.updateStatus(order.getId(), "EXPIRED");
            order.setStatus("EXPIRED");
        }
    }

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        Order order = new Order();
        order.setRestaurantName(request.getRestaurantName());
        order.setRestaurantAddress(request.getRestaurantAddress());
        order.setMenuType(request.getMenuType());
        order.setMenuContent(request.getMenuContent());
        order.setMenuImageUrl(request.getMenuImageUrl());
        order.setDeadline(request.getDeadline());
        order.setStatus("ACTIVE");
        order.setOwnerNickname(request.getOwnerNickname());
        
        orderMapper.insert(order);
        
        Participant participant = new Participant();
        participant.setOrderId(order.getId());
        participant.setNickname(request.getOwnerNickname());
        participantMapper.insert(participant);
        
        return order;
    }

    @Transactional
    public Participant joinOrder(Long orderId, JoinOrderRequest request) {
        Order order = orderMapper.findById(orderId)
                .orElseThrow(() -> new RuntimeException("拼单不存在"));
        
        if (!"ACTIVE".equals(order.getStatus())) {
            throw new RuntimeException("拼单已结束");
        }
        
        Optional<Participant> existing = participantMapper.findByOrderIdAndNickname(orderId, request.getNickname());
        if (existing.isPresent()) {
            return existing.get();
        }
        
        Participant participant = new Participant();
        participant.setOrderId(orderId);
        participant.setNickname(request.getNickname());
        participantMapper.insert(participant);
        
        return participant;
    }

    @Transactional
    public OrderItem addItem(Long orderId, AddItemRequest request) {
        Order order = orderMapper.findById(orderId)
                .orElseThrow(() -> new RuntimeException("拼单不存在"));
        
        if (!"ACTIVE".equals(order.getStatus())) {
            throw new RuntimeException("拼单已结束");
        }
        
        Participant participant = participantMapper.findByOrderIdAndNickname(orderId, request.getNickname())
                .orElseThrow(() -> new RuntimeException("请先加入拼单"));
        
        List<OrderItem> existingItems = orderItemMapper.findByOrderIdAndParticipantId(orderId, participant.getId());
        
        for (OrderItem item : existingItems) {
            if (item.getItemName().equals(request.getItemName())) {
                item.setQuantity(item.getQuantity() + request.getQuantity());
                orderItemMapper.updateQuantity(item.getId(), item.getQuantity());
                return item;
            }
        }
        
        OrderItem newItem = new OrderItem();
        newItem.setOrderId(orderId);
        newItem.setParticipantId(participant.getId());
        newItem.setItemName(request.getItemName());
        newItem.setItemPrice(request.getItemPrice());
        newItem.setQuantity(request.getQuantity());
        orderItemMapper.insert(newItem);
        
        return newItem;
    }

    @Transactional
    public void removeItem(Long orderId, Long itemId, String nickname) {
        Order order = orderMapper.findById(orderId)
                .orElseThrow(() -> new RuntimeException("拼单不存在"));
        
        if (!"ACTIVE".equals(order.getStatus())) {
            throw new RuntimeException("拼单已结束");
        }
        
        Participant participant = participantMapper.findByOrderIdAndNickname(orderId, nickname)
                .orElseThrow(() -> new RuntimeException("请先加入拼单"));
        
        OrderItem item = orderItemMapper.findById(itemId)
                .orElseThrow(() -> new RuntimeException("菜品不存在"));
        
        if (!item.getParticipantId().equals(participant.getId())) {
            throw new RuntimeException("只能删除自己的菜品");
        }
        
        orderItemMapper.deleteById(itemId);
    }

    @Transactional
    public void updateItemQuantity(Long orderId, Long itemId, Integer quantity, String nickname) {
        Order order = orderMapper.findById(orderId)
                .orElseThrow(() -> new RuntimeException("拼单不存在"));
        
        if (!"ACTIVE".equals(order.getStatus())) {
            throw new RuntimeException("拼单已结束");
        }
        
        Participant participant = participantMapper.findByOrderIdAndNickname(orderId, nickname)
                .orElseThrow(() -> new RuntimeException("请先加入拼单"));
        
        OrderItem item = orderItemMapper.findById(itemId)
                .orElseThrow(() -> new RuntimeException("菜品不存在"));
        
        if (!item.getParticipantId().equals(participant.getId())) {
            throw new RuntimeException("只能修改自己的菜品");
        }
        
        if (quantity <= 0) {
            orderItemMapper.deleteById(itemId);
        } else {
            orderItemMapper.updateQuantity(itemId, quantity);
        }
    }

    @Transactional
    public void closeOrder(Long orderId, String ownerNickname) {
        Order order = orderMapper.findById(orderId)
                .orElseThrow(() -> new RuntimeException("拼单不存在"));
        
        if (!order.getOwnerNickname().equals(ownerNickname)) {
            throw new RuntimeException("只有拼主可以关闭拼单");
        }
        
        orderMapper.updateStatus(orderId, "CLOSED");
    }

    public List<Participant> getParticipants(Long orderId) {
        return participantMapper.findByOrderId(orderId);
    }

    public List<OrderItem> getOrderItems(Long orderId) {
        return orderItemMapper.findByOrderId(orderId);
    }

    public Map<String, Object> getOrderSummary(Long orderId) {
        Order order = orderMapper.findById(orderId)
                .orElseThrow(() -> new RuntimeException("拼单不存在"));
        
        List<OrderItem> items = orderItemMapper.findByOrderId(orderId);
        List<Participant> participants = participantMapper.findByOrderId(orderId);
        
        Map<String, BigDecimal> itemTotalQuantity = new LinkedHashMap<>();
        Map<String, BigDecimal> itemTotalAmount = new LinkedHashMap<>();
        Map<String, List<Map<String, Object>>> participantItems = new LinkedHashMap<>();
        
        for (Participant p : participants) {
            participantItems.put(p.getNickname(), new ArrayList<>());
        }
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (OrderItem item : items) {
            String itemName = item.getItemName();
            BigDecimal price = item.getItemPrice();
            int qty = item.getQuantity();
            BigDecimal amount = price.multiply(BigDecimal.valueOf(qty));
            
            itemTotalQuantity.merge(itemName, BigDecimal.valueOf(qty), BigDecimal::add);
            itemTotalAmount.merge(itemName, amount, BigDecimal::add);
            totalAmount = totalAmount.add(amount);
            
            List<Map<String, Object>> pItems = participantItems.computeIfAbsent(item.getNickname(), k -> new ArrayList<>());
            Map<String, Object> itemMap = new LinkedHashMap<>();
            itemMap.put("itemName", itemName);
            itemMap.put("price", price);
            itemMap.put("quantity", qty);
            itemMap.put("amount", amount);
            itemMap.put("itemId", item.getId());
            pItems.add(itemMap);
        }
        
        List<Map<String, Object>> summaryItems = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : itemTotalQuantity.entrySet()) {
            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("itemName", entry.getKey());
            summary.put("totalQuantity", entry.getValue());
            summary.put("totalAmount", itemTotalAmount.get(entry.getKey()));
            summaryItems.add(summary);
        }
        
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("order", order);
        result.put("participants", participants);
        result.put("participantItems", participantItems);
        result.put("summaryItems", summaryItems);
        result.put("totalAmount", totalAmount);
        result.put("totalQuantity", itemTotalQuantity.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add));
        
        return result;
    }

    public List<MenuItemDto> parseMenuText(String menuText) {
        List<MenuItemDto> items = new ArrayList<>();
        Pattern pattern = Pattern.compile("(.+?)\\s*[￥¥$]?\\s*(\\d+(?:\\.\\d{1,2})?)");
        
        String[] lines = menuText.split("[\n\r]+");
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            
            Matcher matcher = pattern.matcher(line);
            if (matcher.find()) {
                String name = matcher.group(1).trim();
                String priceStr = matcher.group(2).trim();
                try {
                    BigDecimal price = new BigDecimal(priceStr);
                    items.add(new MenuItemDto(name, price));
                } catch (NumberFormatException e) {
                    items.add(new MenuItemDto(line, BigDecimal.ZERO));
                }
            } else {
                items.add(new MenuItemDto(line, BigDecimal.ZERO));
            }
        }
        
        return items;
    }

    public List<Restaurant> getRestaurants() {
        return restaurantMapper.findAll();
    }

    public Restaurant addRestaurant(Restaurant restaurant) {
        Optional<Restaurant> existing = restaurantMapper.findByName(restaurant.getName());
        if (existing.isPresent()) {
            return existing.get();
        }
        restaurantMapper.insert(restaurant);
        return restaurant;
    }
}
