package ru.skypro.homework.mapper;

import org.springframework.stereotype.Component;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.model.CommentEntity;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CommentMapper {

    public Comment toDto(CommentEntity entity) {
        if (entity == null) {
            return null;
        }
        Comment dto = new Comment();
        dto.setPk(entity.getId());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setText(entity.getText());
        if (entity.getAuthor() != null) {
            dto.setAuthor(entity.getAuthor().getId());
            dto.setAuthorFirstName(entity.getAuthor().getFirstName());
            dto.setAuthorImage(entity.getAuthor().getImage());
        }
        return dto;
    }

    public Comments toCommentsDto(List<CommentEntity> entities) {
        Comments comments = new Comments();
        List<Comment> dtoList = entities.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        comments.setCount(dtoList.size());
        comments.setResults(dtoList);
        return comments;
    }

    public CommentEntity toEntity(CreateOrUpdateComment dto) {
        if (dto == null) {
            return null;
        }
        CommentEntity entity = new CommentEntity();
        entity.setText(dto.getText());
        return entity;
    }
}
