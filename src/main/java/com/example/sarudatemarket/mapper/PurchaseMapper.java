package com.example.sarudatemarket.mapper;

import com.example.sarudatemarket.dto.Purchase;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PurchaseMapper {
    @Insert("""
            INSERT INTO purchases (item_id, buyer_id)
            VALUES (#{itemId}, #{buyerId})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Purchase purchase);

    @Select("""
            SELECT id, item_id, buyer_id, purchased_at
            FROM purchases
            WHERE id = #{id}
            """)
    Purchase findById(long id);
}