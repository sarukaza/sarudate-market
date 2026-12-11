package com.example.sarudatemarket.mapper;

import com.example.sarudatemarket.dto.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {

    @Select("""
        SELECT id, name AS username, email,
               password AS password,
               created_at AS createdAt
        FROM app_users
        WHERE email = #{email}
        """)
    User findByEmail(String email);

    @Insert("""
        INSERT INTO app_users (name, email, password)
        VALUES (#{username}, #{email}, #{password})
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertUser(User user);
}