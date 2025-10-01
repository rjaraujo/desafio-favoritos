package com.example.favorites.security;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.favorites.entity.User;

public class CustomUserDetails implements UserDetails {
    private final User user;

    public CustomUserDetails(User user) { this.user = user; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Optional.ofNullable(user.getRoles())
                .orElse(Set.of())
                .stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
    }


    public String getPassword() { return user.getPassword(); }
     public String getUserName() { return user.getUserName(); }
     public boolean isAccountNonExpired() { return true; }
     public boolean isAccountNonLocked() { return true; }
     public boolean isCredentialsNonExpired() { return true; }
     public boolean isEnabled() { return true; }

    public Long getId() { return user.getId(); }

	@Override
	public String getUsername() {
		// TODO Auto-generated method stub
		return null;
	}
}
