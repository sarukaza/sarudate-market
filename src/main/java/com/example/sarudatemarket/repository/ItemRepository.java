package com.example.sarudatemarket.repository;

import com.example.sarudatemarket.dto.Item;
import com.example.sarudatemarket.mapper.ItemMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ItemRepository {
    private final ItemMapper itemMapper;

    public ItemRepository(ItemMapper itemMapper) {
        this.itemMapper = itemMapper;
    }

    public List<Item> findAll() {
        return itemMapper.findAll();
    }

    public Item insert(Item item) {
        itemMapper.insert(item);
        return item;
    }

    public Item findById(long id) {
        return itemMapper.findById(id);
    }

    public int markSoldForPurchase(long itemId, long buyerId) {
        return itemMapper.markSoldForPurchase(itemId, buyerId);
    }
}