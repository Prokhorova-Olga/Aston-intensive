package org.aston_intensiv.module_2.service;

import org.aston_intensiv.module_2.dao.UserDao;
import org.aston_intensiv.module_2.entity.User;

import java.util.List;
import java.util.Optional;

public class UserService {

    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public void createUser(String name, String email, Integer age) {
        validate(name, email, age);
        User user = new User(name, email, age);
        userDao.save(user);
    }

    public void updateUser(Long id, String name, String email, Integer age) {
        validate(name, email, age);
        Optional<User> existing = userDao.findById(id);
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("Пользователь с id: " + id + " не найден");
        }
        User user = existing.get();
        user.setName(name);
        user.setEmail(email);
        user.setAge(age);
        userDao.update(user);
    }

    public void deleteUser(Long id) {
        userDao.deleteById(id);
    }

    public Optional<User> getUserById(Long id) {
        return userDao.findById(id);
    }

    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    private void validate(String name, String email, Integer age) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Некорректный email");
        }
        if (age == null || age <= 0 || age > 150) {
            throw new IllegalArgumentException("Некорректный возраст");
        }
    }


}
