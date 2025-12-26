package com.cbh.tomatobook.security;

import com.cbh.tomatobook.entity.User;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

@Data
public class LoginUser implements UserDetails {

    private final User user;
    private final Collection<? extends GrantedAuthority> authorities;

    public LoginUser(User user) {
        this.user = user;


        // 1) "ROLE_USER" / "ROLE_ADMIN"
        // 2) "user" / "admin"
        String r = (user.getRole() == null ? "USER" : user.getRole().trim());
        String authority = r.toUpperCase().startsWith("ROLE_")
                ? r.toUpperCase()
                : ("ROLE_" + r.toUpperCase());

        this.authorities = Collections.singletonList(new SimpleGrantedAuthority(authority));
    }

    public Long getId() {
        return user.getId();
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {

        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {

        return user.getStatus() != 0;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {

        return user.getStatus() == 1;
    }
}
