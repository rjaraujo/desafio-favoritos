package com.example.favorites.security;


import com.example.favorites.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository repo;

    public CustomUserDetailsService(UserRepository repo) { this.repo = repo; }

    @Override
    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
        com.example.favorites.entity.User foundUser = repo.findByUserName(userName)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + userName));
        return new CustomUserDetails(foundUser);
    }
}
