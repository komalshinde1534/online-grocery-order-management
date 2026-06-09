package com.grocery.online_grocery_system.controller;

import com.grocery.online_grocery_system.dto.GroceryItemRequest;
import com.grocery.online_grocery_system.dto.GroceryItemResponse;
import com.grocery.online_grocery_system.service.GroceryItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grocery-items")
@RequiredArgsConstructor
public class GroceryItemController {

    private final GroceryItemService groceryItemService;

    @PostMapping
    public ResponseEntity<GroceryItemResponse> createGroceryItem(
            @Valid @RequestBody GroceryItemRequest request) {
        GroceryItemResponse response = groceryItemService.createGroceryItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping
    public ResponseEntity<List<GroceryItemResponse>> getAllGroceryItems(
            @RequestParam(required = false) String category) {
        if (category != null && !category.isBlank()) {
            return ResponseEntity.ok(groceryItemService.getGroceryItemsByCategory(category));
        }
        return ResponseEntity.ok(groceryItemService.getAllGroceryItems());
    }


    @GetMapping("/{id}")
    public ResponseEntity<GroceryItemResponse> getGroceryItemById(@PathVariable Long id) {
        return ResponseEntity.ok(groceryItemService.getGroceryItemById(id));
    }


    @PutMapping("/{id}")
    public ResponseEntity<GroceryItemResponse> updateGroceryItem(
            @PathVariable Long id,
            @Valid @RequestBody GroceryItemRequest request) {
        return ResponseEntity.ok(groceryItemService.updateGroceryItem(id, request));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroceryItem(@PathVariable Long id) {
        groceryItemService.deleteGroceryItem(id);
        return ResponseEntity.noContent().build();
    }
}

