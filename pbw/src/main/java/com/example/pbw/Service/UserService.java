package com.example.pbw.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.pbw.dto.RegisterDto;
import com.example.pbw.model.User;
import com.example.pbw.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public boolean register(RegisterDto dto) {
        try {
            User user = new User(
                0L, dto.getUsername(),
                passwordEncoder.encode(dto.getPassword()),
                dto.getName(),
                "PENGGUNA"
            );
            
            userRepository.save(user);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public User login(String username, String password) {
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isPresent() && passwordEncoder.matches(password, user.get().getPassword())) {
            return user.get();
        }
        return null;
    }
}