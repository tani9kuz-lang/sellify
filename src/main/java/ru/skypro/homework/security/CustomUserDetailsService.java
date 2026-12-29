package ru.skypro.homework.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Service;
import ru.skypro.homework.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsManager {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(username)
                .map(SecurityUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь с email " + username + " не найден"));
    }

    @Override
    public boolean userExists(String username) {
        return userRepository.existsByEmail(username);
    }

    @Override
    public void createUser(UserDetails user) {
        throw new UnsupportedOperationException("Регистрация реализована в AuthServiceImpl");
    }

    @Override
    public void updateUser(UserDetails user) {
        throw new UnsupportedOperationException("Обновление профиля реализовано в UserServiceImpl");
    }

    @Override
    public void deleteUser(String username) {
        throw new UnsupportedOperationException("Удаление пользователя не поддерживается");
    }

    @Override
    public void changePassword(String oldPassword, String newPassword) {
        throw new UnsupportedOperationException("Смена пароля реализована в UserServiceImpl");
    }
}
