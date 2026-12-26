package az.itbrains.api.services;

import az.itbrains.api.dtos.tag.TagRequest;
import az.itbrains.api.dtos.tag.TagResponse;
import az.itbrains.api.exceptions.ApiException;
import az.itbrains.api.models.Post;
import az.itbrains.api.models.Tag;
import az.itbrains.api.repositories.PostRepository;
import az.itbrains.api.repositories.TagRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class TagService {
    private final TagRepository tags;
    private final PostRepository posts;
    private final SlugService slugs;

    public TagService(TagRepository tags, PostRepository posts, SlugService slugs) {
        this.tags = tags; this.posts = posts; this.slugs = slugs;
    }

    @Transactional(readOnly = true)
    public List<TagResponse> getAll() { return tags.findAll().stream().map(this::map).toList(); }

    public TagResponse create(TagRequest request) {
        if (tags.existsByNameIgnoreCase(request.name().trim()))
            throw new ApiException(HttpStatus.CONFLICT, "TAG_NAME_EXISTS", "Bu teq adı artıq mövcuddur.");
        Tag tag = new Tag();
        tag.setName(request.name().trim());
        tag.setSlug(uniqueSlug(request.slug(), request.name()));
        return map(tags.save(tag));
    }

    public void delete(UUID id) {
        Tag tag = tags.findById(id).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "TAG_NOT_FOUND", "Teq tapılmadı."));
        for (Post post : tag.getPosts()) {
            post.getTags().remove(tag);
        }
        posts.flush();
        tags.delete(tag);
    }

    private String uniqueSlug(String requested, String name) {
        String base = slugs.slugify(requested == null || requested.isBlank() ? name : requested);
        if (base.isBlank()) base = "tag";
        String candidate = base; int suffix = 2;
        while (tags.existsBySlug(candidate)) candidate = base + "-" + suffix++;
        return candidate;
    }
    private TagResponse map(Tag t) { return new TagResponse(t.getId(), t.getName(), t.getSlug(), t.getCreatedAt()); }
}
