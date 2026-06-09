package com.grocery.online_grocery_system;

import com.grocery.online_grocery_system.dto.GroceryItemRequest;
import com.grocery.online_grocery_system.dto.GroceryItemResponse;
import com.grocery.online_grocery_system.entity.GroceryItem;
import com.grocery.online_grocery_system.exception.ResourceNotFoundException;
import com.grocery.online_grocery_system.repository.GroceryItemRepository;
import com.grocery.online_grocery_system.service.GroceryItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GroceryItemService Unit Tests")
class GroceryItemServiceTest {

    @Mock
    private GroceryItemRepository groceryItemRepository;

    @InjectMocks
    private GroceryItemService groceryItemService;

    private GroceryItem groceryItem;
    private GroceryItemRequest request;

    @BeforeEach
    void setUp() {
        groceryItem = GroceryItem.builder()
                .id(1L)
                .name("Apples")
                .category("Fruits")
                .price(new BigDecimal("2.99"))
                .quantity(100)
                .build();

        request = GroceryItemRequest.builder()
                .name("Apples")
                .category("Fruits")
                .price(new BigDecimal("2.99"))
                .quantity(100)
                .build();
    }

    @Test
    @DisplayName("Create grocery item - success")
    void createGroceryItem_Success() {
        when(groceryItemRepository.save(any(GroceryItem.class))).thenReturn(groceryItem);

        GroceryItemResponse response = groceryItemService.createGroceryItem(request);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Apples");
        assertThat(response.getPrice()).isEqualByComparingTo(new BigDecimal("2.99"));
        verify(groceryItemRepository, times(1)).save(any(GroceryItem.class));
    }

    @Test
    @DisplayName("Get all grocery items - returns list")
    void getAllGroceryItems_ReturnsList() {
        when(groceryItemRepository.findAll()).thenReturn(List.of(groceryItem));

        List<GroceryItemResponse> result = groceryItemService.getAllGroceryItems();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCategory()).isEqualTo("Fruits");
    }

    @Test
    @DisplayName("Get grocery item by ID - found")
    void getGroceryItemById_Found() {
        when(groceryItemRepository.findById(1L)).thenReturn(Optional.of(groceryItem));

        GroceryItemResponse response = groceryItemService.getGroceryItemById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Apples");
    }

    @Test
    @DisplayName("Get grocery item by ID - not found throws ResourceNotFoundException")
    void getGroceryItemById_NotFound_ThrowsException() {
        when(groceryItemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groceryItemService.getGroceryItemById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Get grocery items by category - returns filtered list")
    void getGroceryItemsByCategory_ReturnsFilteredList() {
        when(groceryItemRepository.findByCategory("Fruits")).thenReturn(List.of(groceryItem));

        List<GroceryItemResponse> result = groceryItemService.getGroceryItemsByCategory("Fruits");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCategory()).isEqualTo("Fruits");
    }

    @Test
    @DisplayName("Update grocery item - success")
    void updateGroceryItem_Success() {
        GroceryItemRequest updateRequest = GroceryItemRequest.builder()
                .name("Green Apples")
                .category("Fruits")
                .price(new BigDecimal("3.49"))
                .quantity(80)
                .build();

        when(groceryItemRepository.findById(1L)).thenReturn(Optional.of(groceryItem));
        when(groceryItemRepository.save(any(GroceryItem.class))).thenReturn(groceryItem);

        GroceryItemResponse response = groceryItemService.updateGroceryItem(1L, updateRequest);

        assertThat(response).isNotNull();
        verify(groceryItemRepository, times(1)).save(any(GroceryItem.class));
    }

    @Test
    @DisplayName("Delete grocery item - success")
    void deleteGroceryItem_Success() {
        when(groceryItemRepository.existsById(1L)).thenReturn(true);
        doNothing().when(groceryItemRepository).deleteById(1L);

        assertThatCode(() -> groceryItemService.deleteGroceryItem(1L)).doesNotThrowAnyException();
        verify(groceryItemRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Delete grocery item - not found throws ResourceNotFoundException")
    void deleteGroceryItem_NotFound_ThrowsException() {
        when(groceryItemRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> groceryItemService.deleteGroceryItem(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}

