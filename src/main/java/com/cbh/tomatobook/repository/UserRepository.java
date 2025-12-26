package com.cbh.tomatobook.repository;

import com.cbh.tomatobook.entity.User;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);

    boolean existsUserByUsername(String username);
    boolean existsUserByEmail(String email);


    Page<User> findByUsernameContainingIgnoreCase(String username, Pageable pageable);
}
