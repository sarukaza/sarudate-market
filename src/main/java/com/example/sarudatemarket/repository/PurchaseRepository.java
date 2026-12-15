package com.example.sarudatemarket.repository;

import com.example.sarudatemarket.dto.Purchase;
import com.example.sarudatemarket.mapper.PurchaseMapper;
import org.springframework.stereotype.Repository;

@Repository
public class PurchaseRepository {
    private final PurchaseMapper purchaseMapper;

    public PurchaseRepository(PurchaseMapper purchaseMapper) {
        this.purchaseMapper = purchaseMapper;
    }

    public Purchase insert(Purchase purchase) {
        purchaseMapper.insert(purchase);
        return purchaseMapper.findById(purchase.getId());
    }
}