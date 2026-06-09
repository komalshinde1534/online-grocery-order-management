package com.grocery.online_grocery_system;

import com.grocery.online_grocery_system.dto.CustomerRequest;
import com.grocery.online_grocery_system.dto.CustomerResponse;
import com.grocery.online_grocery_system.entity.Customer;
import com.grocery.online_grocery_system.exception.DuplicateResourceException;
import com.grocery.online_grocery_system.exception.ResourceNotFoundException;
import com.grocery.online_grocery_system.repository.CustomerRepository;
import com.grocery.online_grocery_system.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerService Unit Tests")
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;
    private CustomerRequest request;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .id(1L)
                .name("Jane Doe")
                .email("jane@example.com")
                .address("123 Main St")
                .phone("555-0100")
                .build();

        request = CustomerRequest.builder()
                .name("Jane Doe")
                .email("jane@example.com")
                .address("123 Main St")
                .phone("555-0100")
                .build();
    }

    @Test
    @DisplayName("Create customer - success")
    void createCustomer_Success() {
        when(customerRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        CustomerResponse response = customerService.createCustomer(request);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("jane@example.com");
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    @DisplayName("Create customer - duplicate email throws DuplicateResourceException")
    void createCustomer_DuplicateEmail_ThrowsException() {
        when(customerRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("jane@example.com");

        verify(customerRepository, never()).save(any());
    }

    @Test
    @DisplayName("Get all customers - returns list")
    void getAllCustomers_ReturnsList() {
        when(customerRepository.findAll()).thenReturn(List.of(customer));

        List<CustomerResponse> result = customerService.getAllCustomers();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Jane Doe");
    }

    @Test
    @DisplayName("Get customer by ID - found")
    void getCustomerById_Found() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        CustomerResponse response = customerService.getCustomerById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Jane Doe");
    }

    @Test
    @DisplayName("Get customer by ID - not found throws ResourceNotFoundException")
    void getCustomerById_NotFound_ThrowsException() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Update customer - success")
    void updateCustomer_Success() {
        CustomerRequest updateRequest = CustomerRequest.builder()
                .name("Jane Smith")
                .email("jane@example.com")
                .address("456 Oak Ave")
                .phone("555-0199")
                .build();

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        CustomerResponse response = customerService.updateCustomer(1L, updateRequest);

        assertThat(response).isNotNull();
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    @DisplayName("Delete customer - success")
    void deleteCustomer_Success() {
        when(customerRepository.existsById(1L)).thenReturn(true);
        doNothing().when(customerRepository).deleteById(1L);

        assertThatCode(() -> customerService.deleteCustomer(1L)).doesNotThrowAnyException();
        verify(customerRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Delete customer - not found throws ResourceNotFoundException")
    void deleteCustomer_NotFound_ThrowsException() {
        when(customerRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> customerService.deleteCustomer(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}

