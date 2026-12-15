package com.example.sarudatemarket.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Purchase {
    private long id;
    private long itemId;
    private long buyerId;
    private LocalDateTime purchasedAt;
}