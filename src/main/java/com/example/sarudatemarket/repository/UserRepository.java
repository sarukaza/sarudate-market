package com.example.sarudatemarket.repository;

import com.example.sarudatemarket.dto.User;
import com.example.sarudatemarket.mapper.UserMapper;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    private final UserMapper userMapper;

    public UserRepository(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User findByEmail(String email) {
        return userMapper.findByEmail(email);
    }

    public void insertUser(User user) {
        userMapper.insertUser(user);
    }
}