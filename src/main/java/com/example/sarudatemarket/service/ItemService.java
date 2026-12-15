package com.example.sarudatemarket.service;

import com.example.sarudatemarket.dto.Item;
import com.example.sarudatemarket.dto.Purchase;
import com.example.sarudatemarket.exception.PurchaseException;
import com.example.sarudatemarket.repository.ItemRepository;
import com.example.sarudatemarket.repository.PurchaseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ItemService {
    private final ItemRepository itemRepository;
    private final PurchaseRepository purchaseRepository;

    public ItemService(
            ItemRepository itemRepository,
            PurchaseRepository purchaseRepository
    ) {
        this.itemRepository = itemRepository;
        this.purchaseRepository = purchaseRepository;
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

    @Transactional
    public Purchase purchase(long itemId, long buyerId) {
        if (itemRepository.markSoldForPurchase(itemId, buyerId) != 1) {
            Item item = itemRepository.findById(itemId);

            if (item == null) {
                throw new PurchaseException(
                        HttpStatus.NOT_FOUND,
                        "ItemNotFound",
                        "商品が見つかりません。"
                );
            }
            if (item.getSellerId() == buyerId) {
                throw new PurchaseException(
                        HttpStatus.FORBIDDEN,
                        "SelfPurchaseNotAllowed",
                        "自分が出品した商品は購入できません。"
                );
            }
            throw new PurchaseException(
                    HttpStatus.CONFLICT,
                    "ItemNotAvailable",
                    "この商品はすでに購入されています。"
            );
        }

        Purchase purchase = new Purchase();
        purchase.setItemId(itemId);
        purchase.setBuyerId(buyerId);
        return purchaseRepository.insert(purchase);
    }
}