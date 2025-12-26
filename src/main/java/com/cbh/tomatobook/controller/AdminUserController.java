package com.cbh.tomatobook.controller;

import com.cbh.tomatobook.dto.Result;
import com.cbh.tomatobook.entity.User;
import com.cbh.tomatobook.repository.UserRepository;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AdminUserController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ResponseEntity<Result<Page<User>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String q
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<User> data = (q != null && !q.isBlank())
                ? userRepository.findByUsernameContainingIgnoreCase(q, pageable)
                : userRepository.findAll(pageable);

        return ResponseEntity.ok(Result.success(data));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Result<User>> detail(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(u -> ResponseEntity.ok(Result.success(u)))
                .orElseGet(() -> ResponseEntity.status(404).body(Result.error("User not found")));
    }

    @PostMapping("/{id}/status")
    public ResponseEntity<Result<?>> setStatus(@PathVariable Long id, @RequestBody SetStatusReq req) {
        Optional<User> opt = userRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Result.error("User not found"));

        User u = opt.get();
        u.setStatus(req.getStatus());
        userRepository.save(u);
        return ResponseEntity.ok(Result.success());
    }

    @PostMapping("/{id}/role")
    public ResponseEntity<Result<?>> setRole(@PathVariable Long id, @RequestBody SetRoleReq req) {
        Optional<User> opt = userRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Result.error("User not found"));

        String role = req.getRole();
        if (role == null) return ResponseEntity.badRequest().body(Result.error("role is required"));

        role = role.trim().toUpperCase();
        if (!role.equals("USER") && !role.equals("ADMIN")) {
            return ResponseEntity.badRequest().body(Result.error("role must be USER or ADMIN"));
        }

        User u = opt.get();
        u.setRole(role);
        userRepository.save(u);

        return ResponseEntity.ok(Result.success());
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<Result<?>> resetPassword(@PathVariable Long id, @RequestBody ResetPwdReq req) {
        Optional<User> opt = userRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Result.error("User not found"));

        if (req.getNewPassword() == null || req.getNewPassword().isBlank()) {
            return ResponseEntity.badRequest().body(Result.error("newPassword is required"));
        }

        User u = opt.get();
        u.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(u);

        return ResponseEntity.ok(Result.success());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Result<?>> delete(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.status(404).body(Result.error("User not found"));
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok(Result.success());
    }

    @Data
    public static class SetStatusReq {
        private Integer status; // 1 or 0
    }

    @Data
    public static class SetRoleReq {
        private String role; // USER / ADMIN
    }

    @Data
    public static class ResetPwdReq {
        private String newPassword;
    }
}
