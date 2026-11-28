package com.packwise.service;

import com.packwise.dto.ProfileRequest;
import com.packwise.dto.UserDto;
import com.packwise.entity.TripType;
import com.packwise.entity.User;
import com.packwise.security.CurrentUser;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Profil et préférences de l'utilisateur connecté. */
@Service
public class UserService {

    private final CurrentUser currentUser;

    public UserService(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public UserDto me() {
        return UserDto.from(currentUser.get());
    }

    @Transactional
    public UserDto updateProfile(ProfileRequest req) {
        User user = currentUser.get();   // entité gérée : les modifications sont enregistrées en fin de transaction
        user.setName(req.name().trim());
        user.setPreferredTripTypes(req.preferredTripTypes().stream().distinct().map(TripType::name).collect(Collectors.joining(",")));
        user.setLuggageType(req.luggageType());
        user.setLanguage(req.language());
        return UserDto.from(user);
    }
}
