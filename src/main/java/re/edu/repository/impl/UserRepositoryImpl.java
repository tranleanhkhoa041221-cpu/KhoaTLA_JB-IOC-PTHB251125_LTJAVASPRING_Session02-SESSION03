package re.edu.repository.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import re.edu.model.Role;
import re.edu.model.User;
import re.edu.repository.UserRepository;

import java.util.*;

@Repository
public class UserRepositoryImpl implements UserRepository {
    private final List<User> userList;

    public UserRepositoryImpl() {
        this.userList = new ArrayList<>();
        userList.add(new User(1L, "nhu", "khoa@gmail.com", Role.ADMIN));
        userList.add(new User(2L, "user", "user@gmail.com", Role.USER));
        userList.add(new User(3L, "duy", "duy@gmail.com", Role.USER));
    }

    @Override
    public List<User> findAll() {
        return userList;
    }

    @Override
    public Optional<User> findById(long id) {
        return userList.stream().filter(user -> user.getId().equals(id))
                .findFirst();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userList.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userList.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public User save(User user) {
        user.setId(getMaxId() + 1);
        userList.add(user);
        return user;
    }

    @Override
    public User update(long id, User user) {
        User oldUser = findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        oldUser.setUsername(user.getUsername());
        oldUser.setEmail(user.getEmail());
        oldUser.setRole(user.getRole());
        return oldUser;
    }

    @Override
    public User patch(long id, Map<String, Object> fields) {
        User old = findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        fields.forEach((k, v) -> {
            switch (k) {
                case "username" -> old.setUsername((String) v);
                case "email" -> old.setEmail((String) v);
                case "role" -> old.setRole(Role.valueOf(v.toString().toUpperCase()));
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid field: " + k);
            }
        });

        return old;
    }

    @Override
    public User delete(long id) {
        User oldUser = findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        userList.remove(oldUser);
        return oldUser;
    }

    @Override
    public long getMaxId() {
        return userList.stream()
                .mapToLong(User::getId).max().orElse(0L);
    }


}

