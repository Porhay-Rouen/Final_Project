package com.foodrescue.security;

import com.foodrescue.model.user.User;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** All users of the ecosystem. Usernames are unique, ignoring upper/lower case. */
public class UserDirectory {
    private final Map<String, User> users = new LinkedHashMap<>();

    public boolean exists(String username) {
        return username != null && users.containsKey(username.toLowerCase());
    }

    public void register(User user) {
        if (exists(user.getUsername())) {
            throw new IllegalArgumentException("Username '" + user.getUsername() + "' is already taken.");
        }
        users.put(user.getUsername().toLowerCase(), user);
    }

    public Optional<User> find(String username) {
        return username == null ? Optional.empty() : Optional.ofNullable(users.get(username.toLowerCase()));
    }

    public void remove(User user) { users.remove(user.getUsername().toLowerCase()); }

    public List<User> getAll() { return Collections.unmodifiableList(new ArrayList<>(users.values())); }
}
