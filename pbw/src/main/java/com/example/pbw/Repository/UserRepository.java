package com.example.pbw.Repository;

import java.util.Optional;
import com.example.pbw.Model.User;

public interface UserRepository {
    void save(User user) throws Exception;
    Optional<User> findByUsername(String username);
}