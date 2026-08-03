package com.gti719.idperso.service;

import com.gti719.idperso.model.IdPersoUser;
import com.gti719.idperso.repository.IdPersoUserRepository;
import com.gti719.idperso.web.RegistrationForm;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AccountService {

    private final IdPersoUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AccountService(IdPersoUserRepository users,
                          PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean emailAlreadyUsed(String email) {
        return users.findByEmailIgnoreCase(normalizeEmail(email)).isPresent();
    }

    public void register(RegistrationForm form) {
        users.save(new IdPersoUser(
                form.getName().trim(),
                normalizeEmail(form.getEmail()),
                passwordEncoder.encode(form.getPassword())
        ));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
