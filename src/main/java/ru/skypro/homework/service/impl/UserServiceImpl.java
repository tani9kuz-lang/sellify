package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.exception.BadRequestException;
import ru.skypro.homework.exception.NotFoundException;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.model.UserEntity;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.ImageService;
import ru.skypro.homework.service.UserService;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final ImageService imageService;

    @Override
    @Transactional
    public void setPassword(NewPassword newPassword, String username) {
        UserEntity user = findUserByEmail(username);
        if (!passwordEncoder.matches(newPassword.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Неверный текущий пароль");
        }
        user.setPassword(passwordEncoder.encode(newPassword.getNewPassword()));
        userRepository.save(user);
    }




    @Override
    @Transactional(readOnly = true)
    public User getUser(String username) {
        return userMapper.toDto(findUserByEmail(username));
    }

    @Override
    @Transactional
    public UpdateUser updateUser(UpdateUser updateUser, String username) {
        UserEntity user = findUserByEmail(username);
        userMapper.updateEntity(updateUser, user);
        userRepository.save(user);
        return updateUser;
    }

    @Override
    @Transactional
    public void updateUserImage(MultipartFile image, String username) {
        UserEntity user = findUserByEmail(username);
        imageService.deleteImage(user.getImage());
        String imageUrl = imageService.saveImage(image);
        user.setImage(imageUrl);
        userRepository.save(user);
    }

    private UserEntity findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
    }
}
