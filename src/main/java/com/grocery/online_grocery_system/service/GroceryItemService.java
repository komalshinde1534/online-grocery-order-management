package com.grocery.online_grocery_system.service;

import com.grocery.online_grocery_system.dto.GroceryItemRequest;
import com.grocery.online_grocery_system.dto.GroceryItemResponse;
import com.grocery.online_grocery_system.entity.GroceryItem;
import com.grocery.online_grocery_system.exception.ResourceNotFoundException;
import com.grocery.online_grocery_system.repository.GroceryItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class GroceryItemService {

    private final GroceryItemRepository groceryItemRepository;

    public GroceryItemResponse createGroceryItem(GroceryItemRequest request) {
        GroceryItem item = GroceryItem.builder()
                .name(request.getName())
                .category(request.getCategory())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .build();
        GroceryItem saved = groceryItemRepository.save(item);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<GroceryItemResponse> getAllGroceryItems() {
        return groceryItemRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public GroceryItemResponse getGroceryItemById(Long id) {
        GroceryItem item = groceryItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GroceryItem", id));
        return toResponse(item);
    }

    @Transactional(readOnly = true)
    public List<GroceryItemResponse> getGroceryItemsByCategory(String category) {
        return groceryItemRepository.findByCategory(category).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public GroceryItemResponse updateGroceryItem(Long id, GroceryItemRequest request) {
        GroceryItem item = groceryItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GroceryItem", id));

        item.setName(request.getName());
        item.setCategory(request.getCategory());
        item.setPrice(request.getPrice());
        item.setQuantity(request.getQuantity());

        GroceryItem updated = groceryItemRepository.save(item);
        return toResponse(updated);
    }

    public void deleteGroceryItem(Long id) {
        if (!groceryItemRepository.existsById(id)) {
            throw new ResourceNotFoundException("GroceryItem", id);
        }
        groceryItemRepository.deleteById(id);
    }

    public GroceryItemResponse toResponse(GroceryItem item) {
        return GroceryItemResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .category(item.getCategory())
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .build();
    }
}

