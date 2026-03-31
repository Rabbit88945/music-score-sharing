package com.example.mapper;

import com.example.entity.User;

import java.util.List;

public interface UserMapper {
    //按alt＋Enter键在mapper.xml里创建selectAll的sql语句
    List<User> selectAll(String name);

    void deleteById(Integer id);

    void insert(User user);

    User selectByUsername(String username);

    void updateById(User user);

    User selectById(Integer id);
}
