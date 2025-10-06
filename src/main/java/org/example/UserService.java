package org.example;

import java.util.List;
import java.util.Objects;


public class UserService {

    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = Objects.requireNonNull(userDAO);
    }

    public User create(String name, String email, Integer age) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Имя не должно быть пустым");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email не должен быть пустым");
        if (age != null && age < 0) throw new IllegalArgumentException("Возраст не может быть отрицательным");

        User u = new User(name, email, age);
        userDAO.save(u);
        return u;
    }

    public User getById(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID не должен быть пустым");
        return userDAO.getById(id);
    }

    public List<User> list() {
        return userDAO.getAll();
    }

    public User update(String id, String newName, String newEmail, Integer newAge) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID не должен быть пустым");

        User u = userDAO.getById(id);
        if (u == null) return null;

        if (newName != null && !newName.isBlank()) u.setName(newName);
        if (newEmail != null && !newEmail.isBlank()) u.setEmail(newEmail);
        if (newAge != null) u.setAge(newAge);

        userDAO.update(u);
        return u;
    }

    public boolean delete(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID не должен быть пустым");

        User u = userDAO.getById(id);
        if (u == null) return false;

        userDAO.delete(u);
        return true;
    }
}