
package az.itbrains.api.services;

import az.itbrains.api.dtos.post.*;
import az.itbrains.api.dtos.tag.TagResponse;
import az.itbrains.api.enums.PostStatus;
import az.itbrains.api.exceptions.ApiException;
import az.itbrains.api.models.*;
import az.itbrains.api.repositories.*;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@Transactional
public class PostService {

    private final PostRepository posts;
    private final CategoryRepository categories;
    private final TagRepository tags;
    private final SlugService slugs;
    private final ContentSanitizer sanitizer;

    public PostService(
            PostRepository posts,
            CategoryRepository categories,
            TagRepository tags,
            SlugService slugs,
            ContentSanitizer sanitizer
    ) {
        this.posts = posts;
        this.categories = categories;
        this.tags = tags;
        this.slugs = slugs;
        this.sanitizer = sanitizer;
    }

    @Transactional(readOnly = true)
    public Page<PostSummaryResponse> getAll(
            int page,
            int limit,
            UUID categoryId,
            String tag,
            PostStatus status,
            String search,
            String sort
    ) {
        validatePage(page, limit);

        Sort ordering = "popular".equalsIgnoreCase(sort)
                ? Sort.by(Sort.Direction.DESC, "viewsCount")
                : Sort.by(Sort.Direction.DESC, "createdAt");

        Pageable pageable = PageRequest.of(
                page - 1,
                limit,
                ordering
        );

        String searchValue = blankToEmpty(search);

        return posts.searchPosts(
                categoryId,
                status,
                blankToNull(tag),
                searchValue,
                pageable
        ).map(this::toSummary);
    }

    public PostDetailResponse getByIdOrSlug(String value) {

        Post post;

        try {
            post = posts.findById(UUID.fromString(value)).orElse(null);
        } catch (IllegalArgumentException ex) {
            post = null;
        }

        if (post == null) {
            post = posts.findBySlug(value).orElseThrow(() ->
                    new ApiException(
                            HttpStatus.NOT_FOUND,
                            "POST_NOT_FOUND",
                            "Məqalə tapılmadı."
                    )
            );
        }

        post.setViewsCount(post.getViewsCount() + 1);

        return toDetail(posts.save(post));
    }

    public PostDetailResponse create(PostRequest request) {

        Category category = categories.findById(request.categoryId())
                .orElseThrow(() ->
                        new ApiException(
                                HttpStatus.NOT_FOUND,
                                "CATEGORY_NOT_FOUND",
                                "Göstərilən kateqoriya tapılmadı."
                        )
                );

        Post post = new Post();

        apply(post, request, category, true);

        return toDetail(posts.save(post));
    }

    public PostDetailResponse update(UUID id, PostRequest request) {

        Post post = posts.findById(id).orElseThrow(() ->
                new ApiException(
                        HttpStatus.NOT_FOUND,
                        "POST_NOT_FOUND",
                        "Məqalə tapılmadı."
                )
        );

        Category category = categories.findById(request.categoryId())
                .orElseThrow(() ->
                        new ApiException(
                                HttpStatus.NOT_FOUND,
                                "CATEGORY_NOT_FOUND",
                                "Göstərilən kateqoriya tapılmadı."
                        )
                );

        apply(post, request, category, false);

        return toDetail(posts.save(post));
    }

    public void delete(UUID id) {

        Post post = posts.findById(id).orElseThrow(() ->
                new ApiException(
                        HttpStatus.NOT_FOUND,
                        "POST_NOT_FOUND",
                        "Məqalə tapılmadı."
                )
        );

        posts.delete(post);
    }

    private void apply(
            Post post,
            PostRequest request,
            Category category,
            boolean creating
    ) {

        post.setCategory(category);
        post.setTitle(request.title().trim());
        post.setContent(sanitizer.sanitize(request.content()));
        post.setAuthorName(request.authorName());
        post.setCoverImageUrl(request.coverImageUrl());

        PostStatus nextStatus = request.status() == null
                ? (creating ? PostStatus.DRAFT : post.getStatus())
                : request.status();

        post.setStatus(nextStatus);

        if (nextStatus == PostStatus.PUBLISHED
                && post.getPublishedAt() == null) {
            post.setPublishedAt(Instant.now());
        }

        if (nextStatus == PostStatus.DRAFT && creating) {
            post.setPublishedAt(null);
        }

        post.setSlug(
                uniqueSlug(
                        request.slug(),
                        request.title(),
                        post.getId()
                )
        );

        Set<UUID> tagIds = request.tagIds() == null
                ? Set.of()
                : request.tagIds();

        Set<Tag> selected = new HashSet<>();

        for (UUID tagId : tagIds) {

            Tag selectedTag = tags.findById(tagId).orElseThrow(() ->
                    new ApiException(
                            HttpStatus.NOT_FOUND,
                            "TAG_NOT_FOUND",
                            "Teqlərdən biri tapılmadı: " + tagId
                    )
            );

            selected.add(selectedTag);
        }

        post.setTags(selected);

        if (post.getViewsCount() == null) {
            post.setViewsCount(0);
        }
    }

    private String uniqueSlug(
            String requested,
            String title,
            UUID currentId
    ) {

        String base = slugs.slugify(
                requested == null || requested.isBlank()
                        ? title
                        : requested
        );

        if (base.isBlank()) {
            base = "post";
        }

        String candidate = base;
        int suffix = 2;

        while (slugExists(candidate, currentId)) {
            candidate = base + "-" + suffix++;
        }

        return candidate;
    }

    private boolean slugExists(String slug, UUID currentId) {

        return posts.findAll().stream()
                .anyMatch(p ->
                        !Objects.equals(p.getId(), currentId)
                                && p.getSlug().equals(slug)
                );
    }

    private PostSummaryResponse toSummary(Post p) {

        String excerpt = p.getContent()
                .replaceAll("<[^>]*>", "")
                .replaceAll("\\s+", " ")
                .trim();

        if (excerpt.length() > 180) {
            excerpt = excerpt.substring(0, 180) + "...";
        }

        return new PostSummaryResponse(
                p.getId(),
                p.getTitle(),
                p.getSlug(),
                excerpt,
                p.getAuthorName(),
                p.getCoverImageUrl(),
                p.getStatus(),
                p.getViewsCount(),
                p.getCategory().getId(),
                p.getCategory().getName(),
                p.getPublishedAt(),
                p.getCreatedAt()
        );
    }

    private PostDetailResponse toDetail(Post p) {

        List<TagResponse> tagResponses = p.getTags()
                .stream()
                .map(t -> new TagResponse(
                        t.getId(),
                        t.getName(),
                        t.getSlug(),
                        t.getCreatedAt()
                ))
                .toList();

        return new PostDetailResponse(
                p.getId(),
                p.getTitle(),
                p.getSlug(),
                p.getContent(),
                p.getAuthorName(),
                p.getCoverImageUrl(),
                p.getStatus(),
                p.getViewsCount(),
                p.getCategory().getId(),
                p.getCategory().getName(),
                tagResponses,
                p.getPublishedAt(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }

    private void validatePage(int page, int limit) {

        if (page < 1 || limit < 1 || limit > 50) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_PAGINATION",
                    "page minimum 1, limit isə 1-50 arasında olmalıdır."
            );
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    private String blankToEmpty(String value) {
        return value == null || value.isBlank()
                ? ""
                : value.trim();
    }
}
