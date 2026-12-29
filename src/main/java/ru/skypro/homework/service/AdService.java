package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;

public interface AdService {

    Ads getAllAds();

    Ad addAd(CreateOrUpdateAd properties, MultipartFile image, String username);

    ExtendedAd getAdById(Integer id);

    void deleteAd(Integer id);

    Ad updateAd(Integer id, CreateOrUpdateAd properties);

    Ads getAdsMe(String username);

    byte[] updateAdImage(Integer id, MultipartFile image);
}
