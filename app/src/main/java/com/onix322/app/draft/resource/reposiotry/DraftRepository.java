package com.onix322.app.draft.resource.reposiotry;

import com.onix322.persistence.repository.BaseRepository;
import jakarta.inject.Singleton;

import java.util.UUID;

@Singleton
public class DraftRepository<T> extends BaseRepository<T, UUID> {
    protected DraftRepository(Class<T> type) {
        super(type);
    }
}
