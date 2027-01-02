package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.exception.NotFoundException;
import ru.skypro.homework.mapper.CommentMapper;
import ru.skypro.homework.model.AdEntity;
import ru.skypro.homework.model.CommentEntity;
import ru.skypro.homework.model.UserEntity;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.CommentService;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;

    @Override
    @Transactional(readOnly = true)
    public Comments getComments(Integer adId) {
        if (!adRepository.existsById(adId)) {
            throw new NotFoundException("Объявление не найдено");
        }
        return commentMapper.toCommentsDto(commentRepository.findAllByAdId(adId));
    }

    @Override
    @Transactional
    public Comment addComment(Integer adId, CreateOrUpdateComment dto, String username) {
        AdEntity ad = adRepository.findById(adId)
                .orElseThrow(() -> new NotFoundException("Объявление не найдено"));
        UserEntity author = userRepository.findByEmail(username)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));

        CommentEntity comment = commentMapper.toEntity(dto);
        comment.setAd(ad);
        comment.setAuthor(author);
        comment.setCreatedAt(System.currentTimeMillis());

        return commentMapper.toDto(commentRepository.save(comment));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or @permissionService.isCommentAuthor(#commentId, authentication.name)")
    public void deleteComment(Integer adId, Integer commentId) {
        CommentEntity comment = commentRepository.findByIdAndAdId(commentId, adId)
                .orElseThrow(() -> new NotFoundException("Комментарий не найден"));
        commentRepository.delete(comment);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or @permissionService.isCommentAuthor(#commentId, authentication.name)")
    public Comment updateComment(Integer adId, Integer commentId, CreateOrUpdateComment dto) {
        CommentEntity comment = commentRepository.findByIdAndAdId(commentId, adId)
                .orElseThrow(() -> new NotFoundException("Комментарий не найден"));
        comment.setText(dto.getText());
        return commentMapper.toDto(commentRepository.save(comment));
    }
}
