package az.itbrains.api.controllers;

import az.itbrains.api.dtos.comment.*;
import az.itbrains.api.payloads.*;
import az.itbrains.api.services.CommentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
public class CommentController {
    private final CommentService service;
    public CommentController(CommentService service) { this.service = service; }

    @GetMapping("/api/v1/posts/{postId}/comments")
    public ApiResponse<?> getByPost(@PathVariable UUID postId,
                                    @RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int limit) {
        Page<CommentResponse> result = service.getByPost(postId, page, limit);
        return ApiResponse.page(result.getContent(),
                new PageMeta(page, limit, result.getTotalElements(), result.getTotalPages()));
    }

    @PostMapping("/api/v1/posts/{postId}/comments")
    public ResponseEntity<ApiResponse<CommentResponse>> create(@PathVariable UUID postId,
                                                                 @Valid @RequestBody CommentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(service.create(postId, request)));
    }

    @DeleteMapping("/api/v1/comments/{id}")
    public ApiResponse<String> delete(@PathVariable UUID id) {
        service.delete(id);
        return ApiResponse.of("Şərh uğurla silindi.");
    }
}
