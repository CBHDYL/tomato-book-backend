package com.cbh.tomatobook.controller;

import com.cbh.tomatobook.dto.JwtResponseDto;
import com.cbh.tomatobook.dto.LoginDto;
import com.cbh.tomatobook.dto.RegisterDto;
import com.cbh.tomatobook.dto.Result;
import com.cbh.tomatobook.service.UserService;
import com.itec3230.tomatobook.dto.*;
import com.cbh.tomatobook.utils.JwtUtil;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.*;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@CrossOrigin
@RequestMapping("/api/users")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    @Autowired
    public AuthController(UserService userService,
                          AuthenticationManager authenticationManager,
                          UserDetailsService userDetailsService) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid RegisterDto dto) {
        userService.register(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Result.success());
    }

    @PostMapping("/login")
    public ResponseEntity<Result<?>> login(@RequestBody @Valid LoginDto loginDto) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getUsername(), loginDto.getPassword())
        );


        UserDetails userDetails = userDetailsService.loadUserByUsername(loginDto.getUsername());
        String token = JwtUtil.generateToken(userDetails.getUsername());

        return ResponseEntity.ok(Result.success(new JwtResponseDto(token)));
    }
}
