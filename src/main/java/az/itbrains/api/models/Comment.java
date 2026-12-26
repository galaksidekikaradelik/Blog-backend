package az.itbrains.api.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "comments")
@Getter
@Setter
public class Comment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    @Column(nullable = false, length = 100)
    private String authorName;

    @Column(nullable = false, length = 150)
    private String authorEmail;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
}
