package com.wicketschool.service;

import com.wicketschool.domain.Role;
import com.wicketschool.domain.User;
import com.wicketschool.repository.Sort;
import com.wicketschool.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

/**
 * Everything the site does with user accounts: registration, authentication, profile changes and
 * role management. Each public method runs in its own transaction.
 */
@Service
@Transactional
public class UserService {

    private final UserRepository users;
    private final PasswordHasher passwordHasher;

    /** Hash of a random password, used to keep failed logins of unknown users as slow as real ones. */
    private final String unknownUserHash;

    public UserService(UserRepository users, PasswordHasher passwordHasher) {
        this.users = users;
        this.passwordHasher = passwordHasher;
        this.unknownUserHash = passwordHasher.hash(UUID.randomUUID().toString());
    }

    public User register(String username, String displayName, String email, String rawPassword) {
        String cleanUsername = username.trim();
        if (users.existsByUsername(cleanUsername)) {
            throw new UsernameAlreadyTakenException(cleanUsername);
        }
        User user = new User(cleanUsername, displayName.trim(), email.trim(), passwordHasher.hash(rawPassword));
        return users.save(user);
    }

    /**
     * Returns the user when the credentials are valid. Unknown usernames take as long as wrong
     * passwords, so response times do not reveal which accounts exist.
     */
    @Transactional(readOnly = true)
    public Optional<User> authenticate(String username, String rawPassword) {
        if (username == null || rawPassword == null) {
            return Optional.empty();
        }
        Optional<User> user = users.findByUsername(username.trim());
        if (user.isEmpty()) {
            passwordHasher.matches(rawPassword, unknownUserHash);
            return Optional.empty();
        }
        return user.filter(candidate -> passwordHasher.matches(rawPassword, candidate.getPasswordHash()));
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return users.findById(id);
    }

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return users.findById(id).orElseThrow(() -> new NoSuchElementException("No user with id " + id));
    }

    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return users.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public boolean isUsernameTaken(String username) {
        return username != null && users.existsByUsername(username.trim());
    }

    public User updateProfile(Long userId, String displayName, String email) {
        User user = getById(userId);
        user.setDisplayName(displayName.trim());
        user.setEmail(email.trim());
        return user; // managed entity: changes are flushed when the transaction commits
    }

    /** @return {@code false} when the current password is wrong (nothing is changed then) */
    public boolean changePassword(Long userId, String currentPassword, String newPassword) {
        User user = getById(userId);
        if (!passwordHasher.matches(currentPassword, user.getPasswordHash())) {
            return false;
        }
        user.setPasswordHash(passwordHasher.hash(newPassword));
        return true;
    }

    public User setAdmin(Long userId, boolean admin) {
        User user = getById(userId);
        if (admin) {
            user.grant(Role.ADMIN);
        } else {
            user.revoke(Role.ADMIN);
        }
        return user;
    }

    @Transactional(readOnly = true)
    public List<User> findPage(long first, long count, Sort sort) {
        return users.findPage(first, count, sort);
    }

    @Transactional(readOnly = true)
    public List<User> findNewest(int max) {
        return users.findNewest(max);
    }

    @Transactional(readOnly = true)
    public long count() {
        return users.count();
    }
}
