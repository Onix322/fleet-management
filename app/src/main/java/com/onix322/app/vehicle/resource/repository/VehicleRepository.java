package com.onix322.app.vehicle.resource.repository;

import com.onix322.app.draft.resource.model.DraftAbstract;
import com.onix322.app.vehicle.resource.model.impl.VehicleAbstract;
import com.onix322.http.exception.client.ConflictException;
import com.onix322.http.exception.client.NotFoundException;
import com.onix322.persistence.repository.BaseRepository;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Singleton
public class VehicleRepository<T extends VehicleAbstract> extends BaseRepository<T, UUID> {
    @Inject
    public VehicleRepository(Class<T> type) {
        super(type);
    }

    public Optional<T> findByVin(String vin) {
        return orm.executeWithResult(em -> {
            CriteriaBuilder builder = em.getCriteriaBuilder();
            CriteriaQuery<T> query = builder.createQuery(getType());
            Root<T> root = query.from(getType());
            query.select(root).where(builder.equal(root.get("vin"), vin));
            return em.createQuery(query).getResultStream().findFirst();
        });
    }

    public <D extends DraftAbstract> T createFromDraft(Class<D> draftType, UUID id, Function<D, T> mapper) {
        return orm.executeWithResult(em -> {
            D draft = em.find(draftType, id);
            if (draft == null) {
                throw new NotFoundException("Draft not found");
            }
            T saved = em.merge(mapper.apply(draft));
            em.merge(draft);
            return saved;
        });
    }
}
