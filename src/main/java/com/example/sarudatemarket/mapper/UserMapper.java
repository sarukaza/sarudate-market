package com.example.sarudatemarket.mapper;

import com.example.sarudatemarket.dto.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {

    @Select("""
            SELECT id, name, email, password_hash, created_at
            FROM app_users
            WHERE email = #{email}
            """)
    User findByEmail(String email);

    @Insert("""
            INSERT INTO app_users (name, email, password_hash)
            VALUES (#{name}, #{email}, #{passwordHash})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);
}