package com.pos.core.usecase;

import com.pos.core.domain.User;
import com.pos.core.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

public class AuthenticationUseCase {

    private final UserRepository userRepository;

    public AuthenticationUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User login(String username, String password) throws Exception {
        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isEmpty()) {
            throw new Exception("Invalid username or password.");
        }

        User user = userOpt.get();
        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            throw new Exception("Invalid username or password.");
        }

        if (!user.isActive()) {
            throw new Exception("Account is disabled. Contact Administrator.");
        }

        return user;
    }
}
