package com.dmoney.dmoney.tracker.domain.movement.repository;

import com.dmoney.dmoney.shared.domain.models.UserId;
import com.dmoney.dmoney.tracker.domain.category.model.CategoryId;
import com.dmoney.dmoney.tracker.domain.category.model.SubcategoryId;
import com.dmoney.dmoney.tracker.domain.movement.model.Movement;
import com.dmoney.dmoney.tracker.domain.movement.model.MovementFilter;
import com.dmoney.dmoney.tracker.domain.movement.model.MovementId;

import java.util.List;
import java.util.Optional;

public interface MovementRepository {
    Movement save(Movement movement);
    List<Movement> findAllByUserId(UserId userId, MovementFilter filter);
    Optional<Movement> findByUserIdAndId(UserId userId, MovementId id);
    boolean deleteByUserIdAndId(UserId userId, MovementId id);
    boolean existsByUserIdAndCategoryId(UserId userId, CategoryId categoryId);
    boolean existsByUserIdAndSubcategoryId(UserId userId, SubcategoryId subcategoryId);
    long countByUserIdAndCategoryId(UserId userId, CategoryId categoryId);
    long countByUserIdAndSubcategoryId(UserId userId, SubcategoryId subcategoryId);
    int reassignCategory(
            UserId userId,
            CategoryId sourceCategoryId,
            CategoryId targetCategoryId,
            SubcategoryId targetSubcategoryId
    );
    int reassignSubcategory(
            UserId userId,
            CategoryId categoryId,
            SubcategoryId sourceSubcategoryId,
            SubcategoryId targetSubcategoryId
    );
}
