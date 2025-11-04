package service.impl;

import dto.RegisterDto;
import entity.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import repository.UserRepository;
import service.UserService;
import java.time.LocalDateTime;
import java.util.Optional;


public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(RegisterDto dto){
        if (userRepository.existsUserByEmail(dto.getUsername())){
            throw new RuntimeException();
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));  // 加密
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setGender(dto.getGender());

        user.setRole("ROLE_USER");
        user.setStatus(1);
        user.setAvatar(null); // 刚注册还没有头像

        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        return userRepository.save(user);
    }
    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

}
