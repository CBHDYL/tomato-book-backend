package com.cbh.tomatobook.controller;

import com.cbh.tomatobook.dto.ProfileDto;
import com.cbh.tomatobook.dto.Result;
import com.cbh.tomatobook.entity.User;
import com.cbh.tomatobook.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@CrossOrigin
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {

        this.userService = userService;
    }

    @GetMapping("/profile")
    public ResponseEntity<Result<ProfileDto>> profile(Authentication authentication) {
        log.info("auth={}", authentication);

        if (authentication == null) {
            return ResponseEntity.status(401).body(Result.error("Unauthorized"));
        }

        String username = authentication.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));


        ProfileDto dto = new ProfileDto();
        BeanUtils.copyProperties(user, dto);
        return ResponseEntity.ok(Result.success(dto));
    }


    @PostMapping("/profile")
    public ResponseEntity<Result<ProfileDto>> updateProfile(
            @RequestBody ProfileDto dto,
            Authentication authentication
    ) {
        if (authentication == null) {
            return ResponseEntity.status(401).body(Result.error("Unauthorized"));
        }

        String username = authentication.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setAvatar(dto.getAvatar());

        userService.update(user);

        return ResponseEntity.ok(Result.success(dto));
    }

}
