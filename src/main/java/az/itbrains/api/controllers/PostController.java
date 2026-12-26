package az.itbrains.api.controllers;

import az.itbrains.api.dtos.post.*;
import az.itbrains.api.enums.PostStatus;
import az.itbrains.api.payloads.*;
import az.itbrains.api.services.PostService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/posts")
public class PostController {
    private final PostService service;
    public PostController(PostService service) { this.service = service; }

    @GetMapping
    public ApiResponse<?> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(name = "category_id", required = false) UUID categoryId,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) PostStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "newest") String sort) {
        Page<PostSummaryResponse> result = service.getAll(page, limit, categoryId, tag, status, search, sort);
        return ApiResponse.page(result.getContent(),
                new PageMeta(page, limit, result.getTotalElements(), result.getTotalPages()));
    }

    @GetMapping("/{idOrSlug}")
    public ApiResponse<PostDetailResponse> getByIdOrSlug(@PathVariable String idOrSlug) {
        return ApiResponse.of(service.getByIdOrSlug(idOrSlug));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PostDetailResponse>> create(@Valid @RequestBody PostRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(service.create(request)));
    }

    @PutMapping("/{id}")
    public ApiResponse<PostDetailResponse> update(@PathVariable UUID id, @Valid @RequestBody PostRequest request) {
        return ApiResponse.of(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable UUID id) {
        service.delete(id);
        return ApiResponse.of("Məqalə uğurla silindi.");
    }
}
