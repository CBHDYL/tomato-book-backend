package com.cbh.tomatobook.service;

import com.cbh.tomatobook.dto.RegisterDto;
import com.cbh.tomatobook.entity.User;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public interface UserService {
    User register(RegisterDto dto);

    Optional<User> findByUsername(String username);

    User update(User user);

    }