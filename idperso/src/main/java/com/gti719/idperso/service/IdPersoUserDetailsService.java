package com.gti719.idperso.service;

import com.gti719.idperso.model.IdPersoUser;
import com.gti719.idperso.repository.IdPersoUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class IdPersoUserDetailsService implements UserDetailsService {

    private final IdPersoUserRepository users;

    public IdPersoUserDetailsService(IdPersoUserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {
        IdPersoUser user = users.findByEmailIgnoreCase(
                        email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur IDPERSO introuvable."));

        return User.withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities("USER")
                .build();
    }
}
