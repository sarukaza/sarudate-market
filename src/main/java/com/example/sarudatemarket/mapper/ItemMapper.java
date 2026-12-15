package com.example.sarudatemarket.mapper;

import com.example.sarudatemarket.dto.Item;
import org.apache.ibatis.annotations.*;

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

    @Select("""
        SELECT id, seller_id, title, description, price, status, created_at, updated_at
        FROM items
        WHERE id = #{id}
        """)
    Item findById(@Param("id") long id);

    @Update("""
        UPDATE items
        SET status = 'SOLD', updated_at = CURRENT_TIMESTAMP
        WHERE id = #{itemId}
          AND status = 'LISTING'
          AND seller_id <> #{buyerId}
        """)
    int markSoldForPurchase(
            @Param("itemId") long itemId,
            @Param("buyerId") long buyerId
    );
}