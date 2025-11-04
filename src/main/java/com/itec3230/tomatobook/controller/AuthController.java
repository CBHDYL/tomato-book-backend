package com.itec3230.tomatobook.controller;

import com.itec3230.tomatobook.dto.RegisterDto;
import com.itec3230.tomatobook.entity.Result;
import com.itec3230.tomatobook.security.LoginUser;
import com.itec3230.tomatobook.service.UserService;
import com.itec3230.tomatobook.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@Slf4j
@RestController
@CrossOrigin
@RequestMapping("/api/users")
public class LoginController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    public LoginController(UserService userService, AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid RegisterDto dto) {
        userService.register(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Result.success());
    }

    @PostMapping("/login")
    public ResponseEntity<Result<?>> login(@RequestBody @Valid LoginRequest loginRequest) {
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                );

        Authentication authentication = authenticationManager.authenticate(authToken);
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();

        String token = JwtUtil.generateToken(loginUser.getUser());
        log.info("User logged in: username={}", loginUser.getUser().getUsername());
        return ResponseEntity.ok(Result.success(new JwtResponse(token)));
    }
}