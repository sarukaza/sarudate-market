package com.example.sarudatemarket.service;

import com.example.sarudatemarket.dto.Item;
import com.example.sarudatemarket.repository.ItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ItemService {
    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public List<Item> findAll() {
        return itemRepository.findAll();
    }

    public Item create(long sellerId, String title, String description, int price) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("商品名を入力してください");
        }
        if (title.length() > 200) {
            throw new IllegalArgumentException("商品名は200文字以内で入力してください");
        }
        if (price < 0) {
            throw new IllegalArgumentException("価格は0円以上で入力してください");
        }

        Item item = new Item();
        item.setSellerId(sellerId);
        item.setTitle(title.trim());
        item.setDescription(description == null ? "" : description.trim());
        item.setPrice(price);

        return itemRepository.insert(item);
    }
}