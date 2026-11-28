package com.packwise.security;

import com.packwise.entity.User;
import com.packwise.exception.NotFoundException;
import com.packwise.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Donne accès à l'utilisateur connecté (déterminé par le jeton JWT). */
@Component
public class CurrentUser {

    private final UserRepository users;

    public CurrentUser(UserRepository users) {
        this.users = users;
    }

    public Long id() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    public User get() {
        return users.findById(id()).orElseThrow(() -> new NotFoundException("Utilisateur introuvable"));
    }
}
