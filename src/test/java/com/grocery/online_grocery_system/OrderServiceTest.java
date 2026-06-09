package com.grocery.online_grocery_system;

import com.grocery.online_grocery_system.dto.OrderRequest;
import com.grocery.online_grocery_system.dto.OrderResponse;
import com.grocery.online_grocery_system.entity.Customer;
import com.grocery.online_grocery_system.entity.GroceryItem;
import com.grocery.online_grocery_system.entity.Order;
import com.grocery.online_grocery_system.exception.ResourceNotFoundException;
import com.grocery.online_grocery_system.repository.CustomerRepository;
import com.grocery.online_grocery_system.repository.GroceryItemRepository;
import com.grocery.online_grocery_system.repository.OrderRepository;
import com.grocery.online_grocery_system.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private GroceryItemRepository groceryItemRepository;

    @InjectMocks
    private OrderService orderService;

    private Customer customer;
    private GroceryItem item1;
    private GroceryItem item2;
    private Order order;
    private OrderRequest orderRequest;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .id(1L)
                .name("Jane Doe")
                .email("jane@example.com")
                .address("123 Main St")
                .phone("555-0100")
                .build();

        item1 = GroceryItem.builder()
                .id(1L)
                .name("Apples")
                .category("Fruits")
                .price(new BigDecimal("2.99"))
                .quantity(100)
                .build();

        item2 = GroceryItem.builder()
                .id(2L)
                .name("Milk")
                .category("Dairy")
                .price(new BigDecimal("1.50"))
                .quantity(50)
                .build();

        order = Order.builder()
                .id(1L)
                .customer(customer)
                .groceryItems(List.of(item1, item2))
                .orderDate(LocalDate.now())
                .totalPrice(new BigDecimal("4.49"))
                .build();

        orderRequest = OrderRequest.builder()
                .customerId(1L)
                .groceryItemIds(List.of(1L, 2L))
                .orderDate(LocalDate.now())
                .build();
    }

    @Test
    @DisplayName("Create order - success with calculated total price")
    void createOrder_Success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(groceryItemRepository.findById(1L)).thenReturn(Optional.of(item1));
        when(groceryItemRepository.findById(2L)).thenReturn(Optional.of(item2));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        OrderResponse response = orderService.createOrder(orderRequest);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getCustomerId()).isEqualTo(1L);
        assertThat(response.getGroceryItems()).hasSize(2);
        assertThat(response.getTotalPrice()).isEqualByComparingTo(new BigDecimal("4.49"));
    }

    @Test
    @DisplayName("Create order - customer not found throws ResourceNotFoundException")
    void createOrder_CustomerNotFound_ThrowsException() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        OrderRequest badRequest = OrderRequest.builder()
                .customerId(99L)
                .groceryItemIds(List.of(1L))
                .build();

        assertThatThrownBy(() -> orderService.createOrder(badRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Create order - grocery item not found throws ResourceNotFoundException")
    void createOrder_GroceryItemNotFound_ThrowsException() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(groceryItemRepository.findById(99L)).thenReturn(Optional.empty());

        OrderRequest badRequest = OrderRequest.builder()
                .customerId(1L)
                .groceryItemIds(List.of(99L))
                .build();

        assertThatThrownBy(() -> orderService.createOrder(badRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Get all orders - returns list")
    void getAllOrders_ReturnsList() {
        when(orderRepository.findAll()).thenReturn(List.of(order));

        List<OrderResponse> result = orderService.getAllOrders();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCustomerName()).isEqualTo("Jane Doe");
    }

    @Test
    @DisplayName("Get order by ID - found")
    void getOrderById_Found() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.getOrderById(1L);

        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Get order by ID - not found throws ResourceNotFoundException")
    void getOrderById_NotFound_ThrowsException() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Get orders by customer - returns customer orders")
    void getOrdersByCustomer_ReturnsOrders() {
        when(customerRepository.existsById(1L)).thenReturn(true);
        when(orderRepository.findByCustomerId(1L)).thenReturn(List.of(order));

        List<OrderResponse> result = orderService.getOrdersByCustomer(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCustomerId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Delete order - success")
    void deleteOrder_Success() {
        when(orderRepository.existsById(1L)).thenReturn(true);
        doNothing().when(orderRepository).deleteById(1L);

        assertThatCode(() -> orderService.deleteOrder(1L)).doesNotThrowAnyException();
        verify(orderRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Delete order - not found throws ResourceNotFoundException")
    void deleteOrder_NotFound_ThrowsException() {
        when(orderRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> orderService.deleteOrder(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}

