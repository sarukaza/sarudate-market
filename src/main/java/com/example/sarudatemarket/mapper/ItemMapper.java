package com.example.sarudatemarket.mapper;

import com.example.sarudatemarket.dto.Item;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ItemMapper {

    @Select("""
            SELECT id, seller_id, title, description, price, status, created_at, updated_at
            FROM items
            ORDER BY created_at DESC
            """)
    List<Item> findAll();

    @Insert("""
            INSERT INTO items (seller_id, title, description, price, status)
            VALUES (#{sellerId}, #{title}, #{description}, #{price}, 'LISTING')
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Item item);
}