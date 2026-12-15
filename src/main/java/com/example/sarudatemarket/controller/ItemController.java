package com.example.sarudatemarket.controller;

import com.example.sarudatemarket.dto.CreateItemRequest;
import com.example.sarudatemarket.dto.Item;
import com.example.sarudatemarket.dto.Purchase;
import com.example.sarudatemarket.dto.User;
import com.example.sarudatemarket.repository.UserRepository;
import com.example.sarudatemarket.service.ItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {
    private final ItemService itemService;
    private final UserRepository userRepository;

    public ItemController(ItemService itemService, UserRepository userRepository) {
        this.itemService = itemService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<Item>> findAllItems() {
        return ResponseEntity.ok(itemService.findAll());
    }

    @PostMapping
    public ResponseEntity<Item> createItem(
            @RequestBody CreateItemRequest request,
            Principal principal
    ) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User seller = userRepository.findByEmail(principal.getName());
        if (seller == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (request == null || request.getPrice() == null) {
            throw new IllegalArgumentException("商品名と価格を入力してください");
        }

        Item item = itemService.create(
                seller.getId(),
                request.getTitle(),
                request.getDescription(),
                request.getPrice()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    @PostMapping("/{itemId}/purchase")
    public ResponseEntity<Purchase> purchaseItem(
            @PathVariable long itemId,
            Principal principal
    ) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User buyer = userRepository.findByEmail(principal.getName());
        if (buyer == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Purchase purchase = itemService.purchase(itemId, buyer.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(purchase);
    }
}