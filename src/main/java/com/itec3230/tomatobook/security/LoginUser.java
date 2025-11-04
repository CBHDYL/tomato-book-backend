package security;

import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import entity.User;
import java.util.Collection;
import java.util.Collections;

/**
 * Adapts application User entities for Spring Security authentication.
 * <p>
 * Bridges the database {@link User} entity to the {@link UserDetails} interface,
 * allowing for future extension to load roles and authorities.
 */

@Data
public class LoginUser implements UserDetails {

    private final User user;

    private final Collection<? extends GrantedAuthority> authorities;

    public LoginUser(User user) {

        this.user = user;
        this.authorities = Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_"+user.getRole().toUpperCase()));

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
