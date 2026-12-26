package az.itbrains.api.services;

import az.itbrains.api.dtos.category.CategoryRequest;
import az.itbrains.api.dtos.category.CategoryResponse;
import az.itbrains.api.exceptions.ApiException;
import az.itbrains.api.models.Category;
import az.itbrains.api.repositories.CategoryRepository;
import az.itbrains.api.repositories.PostRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CategoryService {
    private final CategoryRepository categories;
    private final PostRepository posts;
    private final SlugService slugs;

    public CategoryService(CategoryRepository categories, PostRepository posts, SlugService slugs) {
        this.categories = categories; this.posts = posts; this.slugs = slugs;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return categories.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(UUID id) { return toResponse(find(id)); }

    public CategoryResponse create(CategoryRequest request) {
        if (categories.existsByNameIgnoreCase(request.name().trim()))
            throw new ApiException(HttpStatus.CONFLICT, "CATEGORY_NAME_EXISTS", "Bu kateqoriya adı artıq mövcuddur.");
        Category category = new Category();
        category.setName(request.name().trim());
        category.setDescription(request.description());
        category.setSlug(uniqueSlug(request.slug(), request.name(), null));
        return toResponse(categories.save(category));
    }

    public CategoryResponse update(UUID id, CategoryRequest request) {
        Category category = find(id);
        if (categories.findAll().stream().anyMatch(c -> !c.getId().equals(id) && c.getName().equalsIgnoreCase(request.name().trim())))
            throw new ApiException(HttpStatus.CONFLICT, "CATEGORY_NAME_EXISTS", "Bu kateqoriya adı artıq mövcuddur.");
        category.setName(request.name().trim());
        category.setDescription(request.description());
        category.setSlug(uniqueSlug(request.slug(), request.name(), id));
        return toResponse(categories.save(category));
    }

    public void delete(UUID id) {
        Category category = find(id);
        if (posts.existsByCategoryId(id))
            throw new ApiException(HttpStatus.CONFLICT, "CATEGORY_IN_USE", "Bu kateqoriyaya bağlı məqalələr var; kateqoriya silinə bilməz.");
        categories.delete(category);
    }

    private Category find(UUID id) {
        return categories.findById(id).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "CATEGORY_NOT_FOUND", "Kateqoriya tapılmadı."));
    }
    private String uniqueSlug(String requested, String name, UUID currentId) {
        String base = slugs.slugify(requested == null || requested.isBlank() ? name : requested);
        if (base.isBlank()) base = "category";
        String candidate = base;
        int suffix = 2;
        while (slugExists(candidate, currentId)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }
    private boolean slugExists(String slug, UUID currentId) {
        return categories.findAll().stream()
                .anyMatch(c -> !java.util.Objects.equals(c.getId(), currentId) && c.getSlug().equals(slug));
    }
    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getSlug(), c.getDescription(),
                c.getPosts().size(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
