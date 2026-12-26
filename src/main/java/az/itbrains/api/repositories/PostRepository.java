
package az.itbrains.api.repositories;

import az.itbrains.api.enums.PostStatus;
import az.itbrains.api.models.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PostRepository extends JpaRepository<Post, UUID> {

    boolean existsByCategoryId(UUID categoryId);

    boolean existsBySlug(String slug);

    Optional<Post> findBySlug(String slug);

    @Query("SELECT p FROM Post p JOIN p.category c WHERE " +
            "(:categoryId IS NULL OR c.id = :categoryId) AND " +
            "(:status IS NULL OR p.status = :status) AND " +
            "(:tagSlug IS NULL OR EXISTS (" +
            "SELECT t.id FROM p.tags t WHERE t.slug = :tagSlug)) AND " +
            "(:search = '' OR " +
            "LOWER(p.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(p.content) LIKE LOWER(CONCAT('%', :search, '%')))"
    )
    Page<Post> searchPosts(
            @Param("categoryId") UUID categoryId,
            @Param("status") PostStatus status,
            @Param("tagSlug") String tagSlug,
            @Param("search") String search,
            Pageable pageable
    );
}
