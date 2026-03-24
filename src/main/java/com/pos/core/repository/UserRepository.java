package com.pos.core.repository;

import com.pos.core.domain.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByUsername(String username);

    List<User> findAll();

    User save(User user);

    void delete(int id);
}
