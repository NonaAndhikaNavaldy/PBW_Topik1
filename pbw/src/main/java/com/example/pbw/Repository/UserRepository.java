package com.example.pbw.repository;

import java.util.List;
import java.util.Optional;

import com.example.pbw.model.User;

public interface UserRepository {
    void save(User user) throws Exception;
    Optional<User> findByUsername(String username);
    Optional<User> findById(Long id);
    List<User> findAll();
}