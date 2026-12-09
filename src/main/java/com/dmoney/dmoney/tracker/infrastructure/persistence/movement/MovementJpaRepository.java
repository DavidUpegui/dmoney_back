package com.dmoney.dmoney.tracker.infrastructure.persistence.movement;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface MovementJpaRepository extends JpaRepository<MovementEntity, UUID>,
        JpaSpecificationExecutor<MovementEntity> {

    Optional<MovementEntity> findByUserIdAndId(UUID userId, UUID id);

    boolean existsByUserIdAndCatId(UUID userId, UUID catId);

    boolean existsByUserIdAndSubcatId(UUID userId, UUID subcatId);

    long countByUserIdAndCatId(UUID userId, UUID catId);

    long countByUserIdAndSubcatId(UUID userId, UUID subcatId);

    @Modifying(clearAutomatically = true)
    @Transactional
    int deleteByUserIdAndId(UUID userId, UUID id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("update MovementEntity m " +
            "set m.catId = :targetCategoryId, m.subcatId = :targetSubcategoryId " +
            "where m.userId = :userId and m.catId = :sourceCategoryId")
    int reassignCategory(
            @Param("userId") UUID userId,
            @Param("sourceCategoryId") UUID sourceCategoryId,
            @Param("targetCategoryId") UUID targetCategoryId,
            @Param("targetSubcategoryId") UUID targetSubcategoryId
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("update MovementEntity m set m.subcatId = :targetSubcategoryId " +
            "where m.userId = :userId and m.catId = :categoryId " +
            "and m.subcatId = :sourceSubcategoryId")
    int reassignSubcategory(
            @Param("userId") UUID userId,
            @Param("categoryId") UUID categoryId,
            @Param("sourceSubcategoryId") UUID sourceSubcategoryId,
            @Param("targetSubcategoryId") UUID targetSubcategoryId
    );
}
