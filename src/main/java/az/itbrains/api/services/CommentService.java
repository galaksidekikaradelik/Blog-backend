package az.itbrains.api.services;

import az.itbrains.api.dtos.comment.*;
import az.itbrains.api.enums.PostStatus;
import az.itbrains.api.exceptions.ApiException;
import az.itbrains.api.models.Comment;
import az.itbrains.api.models.Post;
import az.itbrains.api.repositories.CommentRepository;
import az.itbrains.api.repositories.PostRepository;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@Transactional
public class CommentService {
    private final CommentRepository comments;
    private final PostRepository posts;
    private final ContentSanitizer sanitizer;

    public CommentService(CommentRepository comments, PostRepository posts, ContentSanitizer sanitizer) {
        this.comments = comments; this.posts = posts; this.sanitizer = sanitizer;
    }

    @Transactional(readOnly = true)
    public Page<CommentResponse> getByPost(UUID postId, int page, int limit) {
        if (!posts.existsById(postId))
            throw new ApiException(HttpStatus.NOT_FOUND, "POST_NOT_FOUND", "Məqalə tapılmadı.");
        validatePage(page, limit);
        return comments.findByPostIdOrderByCreatedAtAsc(postId, PageRequest.of(page - 1, limit))
                .map(this::map);
    }

    public CommentResponse create(UUID postId, CommentRequest request) {
        Post post = posts.findById(postId).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "POST_NOT_FOUND", "Məqalə tapılmadı."));
        if (post.getStatus() != PostStatus.PUBLISHED)
            throw new ApiException(HttpStatus.BAD_REQUEST, "POST_NOT_PUBLISHED", "Yalnız yayımlanmış məqalələrə şərh yazmaq mümkündür.");
        Comment comment = new Comment();
        comment.setPost(post);
        comment.setAuthorName(request.authorName().trim());
        comment.setAuthorEmail(request.authorEmail().trim());
        comment.setContent(sanitizer.sanitize(request.content()));
        return map(comments.save(comment));
    }

    public void delete(UUID id) {
        Comment comment = comments.findById(id).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "COMMENT_NOT_FOUND", "Şərh tapılmadı."));
        comments.delete(comment);
    }

    private CommentResponse map(Comment c) {
        return new CommentResponse(c.getId(), c.getPost().getId(), c.getAuthorName(), c.getContent(), c.getCreatedAt());
    }
    private void validatePage(int page, int limit) {
        if (page < 1 || limit < 1 || limit > 50)
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PAGINATION", "page minimum 1, limit isə 1-50 arasında olmalıdır.");
    }
}
