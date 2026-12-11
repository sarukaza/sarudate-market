package com.example.sarudatemarket.dto;

import lombok.Data;

@Data
public class CreateItemRequest {
    private String title;
    private String description;
    private Integer price;
}