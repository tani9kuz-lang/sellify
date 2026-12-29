package ru.skypro.homework.security;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;

@Component("permissionService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PermissionService {

    private final AdRepository adRepository;
    private final CommentRepository commentRepository;

    public boolean isAdAuthor(Integer adId, String username) {
        return adRepository.findById(adId)
                .map(ad -> ad.getAuthor().getEmail().equals(username))
                .orElse(true);
    }

    public boolean isCommentAuthor(Integer commentId, String username) {
        return commentRepository.findById(commentId)
                .map(comment -> comment.getAuthor().getEmail().equals(username))
                .orElse(true);
    }
}
