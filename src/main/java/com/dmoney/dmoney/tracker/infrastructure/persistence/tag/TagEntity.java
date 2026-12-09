package com.dmoney.dmoney.tracker.infrastructure.persistence.tag;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Entity
@Table(
        name = "tag",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_tag_user_name_key",
                columnNames = {"user_id", "name_key"}
        )
)
public class TagEntity {
    @Id
    UUID id;

    @Column(name = "user_id", nullable = false)
    UUID userId;

    @Column(nullable = false)
    String name;

    @Column(name = "name_key", nullable = false)
    String nameKey;

    String description;
}
