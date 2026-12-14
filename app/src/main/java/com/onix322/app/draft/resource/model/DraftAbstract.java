package com.onix322.app.draft.resource.model;

import com.onix322.app.draft.util.DraftStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "drafts")
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@NoArgsConstructor
@Data
public abstract class DraftAbstract {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "draft_status")
    @Enumerated(EnumType.STRING)
    private DraftStatus draftStatus;

    @Column(name = "created_at")
    private Instant createdAt;
}
