package org.aston_intensiv.module_2.dao;

import org.aston_intensiv.module_2.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {

    void save(User user);

    Optional<User> findById(Long id);

    void update(User user);

    void deleteById(Long id);

    List<User> findAll();
}
