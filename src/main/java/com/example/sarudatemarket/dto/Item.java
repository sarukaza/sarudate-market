package com.example.sarudatemarket.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Item {
    private long id;
    private long sellerId;
    private String title;
    private String description;
    private int price;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}