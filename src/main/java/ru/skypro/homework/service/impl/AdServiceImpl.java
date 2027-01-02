package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.exception.NotFoundException;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.model.AdEntity;
import ru.skypro.homework.model.UserEntity;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.AdService;
import ru.skypro.homework.service.ImageService;

@Service
@RequiredArgsConstructor
public class AdServiceImpl implements AdService {

    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final AdMapper adMapper;
    private final ImageService imageService;

    @Override
    @Transactional(readOnly = true)
    public Ads getAllAds() {
        return adMapper.toAdsDto(adRepository.findAll());
    }

    @Override
    @Transactional
    public Ad addAd(CreateOrUpdateAd properties, MultipartFile image, String username) {
        UserEntity author = userRepository.findByEmail(username)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
        AdEntity ad = adMapper.toEntity(properties);
        ad.setAuthor(author);
        ad.setImage(imageService.saveImage(image));
        return adMapper.toDto(adRepository.save(ad));
    }

    @Override
    @Transactional(readOnly = true)
    public ExtendedAd getAdById(Integer id) {
        return adMapper.toExtendedDto(findAdById(id));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or @permissionService.isAdAuthor(#id, authentication.name)")
    public void deleteAd(Integer id) {
        AdEntity ad = findAdById(id);
        commentRepository.deleteAllByAdId(id);
        imageService.deleteImage(ad.getImage());
        adRepository.delete(ad);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or @permissionService.isAdAuthor(#id, authentication.name)")
    public Ad updateAd(Integer id, CreateOrUpdateAd properties) {
        AdEntity ad = findAdById(id);
        adMapper.updateEntity(properties, ad);
        return adMapper.toDto(adRepository.save(ad));
    }

    @Override
    @Transactional(readOnly = true)
    public Ads getAdsMe(String username) {
        UserEntity author = userRepository.findByEmail(username)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
        return adMapper.toAdsDto(adRepository.findAllByAuthorId(author.getId()));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or @permissionService.isAdAuthor(#id, authentication.name)")
    public byte[] updateAdImage(Integer id, MultipartFile image) {
        AdEntity ad = findAdById(id);
        imageService.deleteImage(ad.getImage());
        String newImageUrl = imageService.saveImage(image);
        ad.setImage(newImageUrl);
        adRepository.save(ad);
        String fileName = newImageUrl.replace("/images/", "");
        return imageService.getImage(fileName);
    }

    private AdEntity findAdById(Integer id) {
        return adRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Объявление не найдено"));
    }
}
