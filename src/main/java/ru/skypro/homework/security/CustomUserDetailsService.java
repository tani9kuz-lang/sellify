package ru.skypro.homework.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.model.UserEntity;
import ru.skypro.homework.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsManager {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(username)
                .map(SecurityUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь с email " + username + " не найден"));
    }

    @Override
    @Transactional
    public void createUser(UserDetails userDetails) {
        if (userExists(userDetails.getUsername())) {
            throw new IllegalArgumentException("Пользователь уже существует: " + userDetails.getUsername());
        }
        UserEntity entity;
        if (userDetails instanceof SecurityUserDetails) {
            entity = ((SecurityUserDetails) userDetails).getUserEntity();
        } else {
            entity = new UserEntity();
            entity.setEmail(userDetails.getUsername());
            entity.setPassword(userDetails.getPassword());
            entity.setFirstName("User");
            entity.setLastName("User");
            entity.setPhone("+70000000000");
            Role role = userDetails.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")) ? Role.ADMIN : Role.USER;
            entity.setRole(role);
        }
        userRepository.save(entity);
    }

    @Override
    @Transactional
    public void updateUser(UserDetails userDetails) {
        UserEntity entity = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + userDetails.getUsername()));
        entity.setPassword(userDetails.getPassword());
        Role role = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")) ? Role.ADMIN : Role.USER;
        entity.setRole(role);
        userRepository.save(entity);
    }

    @Override
    @Transactional
    public void deleteUser(String username) {
        userRepository.findByEmail(username).ifPresent(userRepository::delete);
    }

    @Override
    @Transactional
    public void changePassword(String oldPassword, String newPassword) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BadCredentialsException("Пользователь не аутентифицирован");
        }
        String username = authentication.getName();
        UserEntity user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + username));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BadCredentialsException("Неверный текущий пароль");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean userExists(String username) {
        return userRepository.existsByEmail(username);
    }
}
