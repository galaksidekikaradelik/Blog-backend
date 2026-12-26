package az.itbrains.api.repositories;

import az.itbrains.api.models.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface TagRepository extends JpaRepository<Tag, UUID> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsBySlug(String slug);
}
