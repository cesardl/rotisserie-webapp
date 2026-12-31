package org.sanmarcux.polleria.identity.service;

import java.util.Locale;
import org.sanmarcux.polleria.identity.model.RoleName;
import org.sanmarcux.polleria.identity.model.User;
import org.sanmarcux.polleria.identity.repository.RoleRepository;
import org.sanmarcux.polleria.identity.repository.UserRepository;
import org.sanmarcux.polleria.shared.exception.ConflictException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Owns the credentials. People log in with their email, and from then on the session identifies them
 * by user id, which is what {@code Principal.getName()} returns.
 */
@Service
public class AccountService implements UserDetailsService {

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;

    AccountService(UserRepository users, RoleRepository roles, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
    }

    /** Returns the id of the new user. */
    @Transactional
    public long createCustomerAccount(String email, String password) {
        return create(email, password, RoleName.CUSTOMER);
    }

    @Transactional
    void createAdministrator(String email, String password) {
        create(email, password, RoleName.ADMIN);
    }

    @Transactional(readOnly = true)
    boolean administratorExists() {
        return users.existsByRoleName(RoleName.ADMIN);
    }

    @Transactional(readOnly = true)
    public String emailOf(long userId) {
        return users.findById(userId).orElseThrow().getEmail();
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        return users.findByEmail(normalize(email))
                .map(user -> org.springframework.security.core.userdetails.User
                        .withUsername(user.getId().toString())
                        .password(user.getPasswordHash())
                        .roles(user.getRole().getName().name())
                        .disabled(!user.isEnabled())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Unknown email"));
    }

    private long create(String email, String password, RoleName role) {
        var user = new User(normalize(email), passwordEncoder.encode(password), roles.getByName(role));
        try {
            return users.saveAndFlush(user).getId();
        } catch (DataIntegrityViolationException exception) {
            // Asking first would not help when two people register the same email at once.
            throw new ConflictException("Ya existe una cuenta con ese correo.");
        }
    }

    private static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
