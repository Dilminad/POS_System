package com.pos.core.usecase;

import com.pos.core.domain.Role;
import com.pos.core.domain.User;
import com.pos.core.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;
import java.util.Optional;

public class UserManagementUseCase {

    private final UserRepository userRepository;

    public UserManagementUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User createUser(String username, String plainPassword, Role role) throws Exception {
        Optional<User> existingUser = userRepository.findByUsername(username);
        if (existingUser.isPresent()) {
            throw new Exception("Username already exists.");
        }

        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        User newUser = new User(0, username, hashedPassword, role, true);
        return userRepository.save(newUser);
    }

    public void deleteUser(int id) {
        userRepository.delete(id);
    }
}
