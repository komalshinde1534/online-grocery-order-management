package com.grocery.online_grocery_system.service;

import com.grocery.online_grocery_system.dto.GroceryItemResponse;
import com.grocery.online_grocery_system.dto.OrderRequest;
import com.grocery.online_grocery_system.dto.OrderResponse;
import com.grocery.online_grocery_system.entity.Customer;
import com.grocery.online_grocery_system.entity.GroceryItem;
import com.grocery.online_grocery_system.entity.Order;
import com.grocery.online_grocery_system.exception.ResourceNotFoundException;
import com.grocery.online_grocery_system.repository.CustomerRepository;
import com.grocery.online_grocery_system.repository.GroceryItemRepository;
import com.grocery.online_grocery_system.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final GroceryItemRepository groceryItemRepository;

    public OrderResponse createOrder(OrderRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.getCustomerId()));

        List<GroceryItem> items = fetchGroceryItems(request.getGroceryItemIds());

        BigDecimal totalPrice = items.stream()
                .map(GroceryItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = Order.builder()
                .customer(customer)
                .groceryItems(items)
                .orderDate(request.getOrderDate() != null ? request.getOrderDate() : LocalDate.now())
                .totalPrice(totalPrice)
                .build();

        Order saved = orderRepository.save(order);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer", customerId);
        }
        return orderRepository.findByCustomerId(customerId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public OrderResponse updateOrder(Long id, OrderRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.getCustomerId()));

        List<GroceryItem> items = fetchGroceryItems(request.getGroceryItemIds());

        BigDecimal totalPrice = items.stream()
                .map(GroceryItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setCustomer(customer);
        order.setGroceryItems(items);
        order.setOrderDate(request.getOrderDate() != null ? request.getOrderDate() : order.getOrderDate());
        order.setTotalPrice(totalPrice);

        Order updated = orderRepository.save(order);
        return toResponse(updated);
    }

    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Order", id);
        }
        orderRepository.deleteById(id);
    }

    private List<GroceryItem> fetchGroceryItems(List<Long> ids) {
        return ids.stream()
                .map(itemId -> groceryItemRepository.findById(itemId)
                        .orElseThrow(() -> new ResourceNotFoundException("GroceryItem", itemId)))
                .collect(Collectors.toList());
    }

    private OrderResponse toResponse(Order order) {
        List<GroceryItemResponse> itemResponses = order.getGroceryItems().stream()
                .map(item -> GroceryItemResponse.builder()
                        .id(item.getId())
                        .name(item.getName())
                        .category(item.getCategory())
                        .price(item.getPrice())
                        .quantity(item.getQuantity())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .customerId(order.getCustomer().getId())
                .customerName(order.getCustomer().getName())
                .groceryItems(itemResponses)
                .orderDate(order.getOrderDate())
                .totalPrice(order.getTotalPrice())
                .build();
    }
}

