package service;

import dto.RegisterDto;
import entity.User;

import java.util.Optional;

public interface UserService {
    User register(RegisterDto dto);

    Optional<User> findByUsername(String username);

}