package com.cbh.tomatobook.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "users" )
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true,length = 64)
    private String username;
    @Column(nullable = false, length = 64)
    private String password;
    @Column(nullable = false, length = 20)
    private String role; // admin / user
    @Column
    private String nickname;
    @Column(nullable = false)
    private Integer gender;
    @Column(unique = true)
    private String email;
    @Column(length = 20)
    private String phone;
    @Column(length = 255)
    private String avatar;
    @Column(nullable = false)
    private Integer status = 1;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;
    @Column(nullable = false)
    private LocalDateTime updateTime;

    @PrePersist
    protected void prePersist() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }
    @PreUpdate
    protected void preUpdate() {
        updateTime = LocalDateTime.now();
    }

}
