package com.dmoney.dmoney.tracker.application.category.usecase;

import com.dmoney.dmoney.shared.domain.exceptions.ResourceArchivedException;
import com.dmoney.dmoney.shared.domain.exceptions.ResourceNotFoundException;
import com.dmoney.dmoney.shared.domain.exceptions.ValidationException;
import com.dmoney.dmoney.shared.domain.models.UserId;
import com.dmoney.dmoney.tracker.application.category.commands.MergeCategoryCommand;
import com.dmoney.dmoney.tracker.application.category.helpers.CategoryLoader;
import com.dmoney.dmoney.tracker.application.category.result.MergeCategoryResult;
import com.dmoney.dmoney.tracker.application.port.AuthenticatedUserProvider;
import com.dmoney.dmoney.tracker.domain.category.model.Category;
import com.dmoney.dmoney.tracker.domain.category.model.CategoryId;
import com.dmoney.dmoney.tracker.domain.category.model.Subcategory;
import com.dmoney.dmoney.tracker.domain.category.model.SubcategoryId;
import com.dmoney.dmoney.tracker.domain.category.repository.CategoryRepository;
import com.dmoney.dmoney.tracker.domain.movement.repository.MovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MergeCategoryUseCase {

    private final CategoryRepository categoryRepository;
    private final CategoryLoader categoryLoader;
    private final MovementRepository movementRepository;
    private final AuthenticatedUserProvider authProvider;

    @Transactional
    public MergeCategoryResult execute(MergeCategoryCommand command){
        UserId userId = authProvider.currentUserId();
        CategoryId sourceId = CategoryId.from(command.sourceCategoryId());
        CategoryId targetId = CategoryId.from(command.targetCategoryId());
        SubcategoryId targetSubcategoryId = SubcategoryId.from(command.targetSubcategoryId());

        if (sourceId.equals(targetId)) {
            throw new ValidationException("A category cannot be merged into itself.");
        }

        Category source = categoryLoader.load(userId, sourceId);
        Category target = categoryLoader.load(userId, targetId);

        if (source.categoryType() != target.categoryType()) {
            throw new ValidationException("Categories must have the same type to be merged.");
        }
        if (target.isArchived()) {
            throw new ResourceArchivedException("Category");
        }

        Subcategory targetSubcategory = target.subcategory(targetSubcategoryId);
        if (targetSubcategory.isArchived()) {
            throw new ResourceArchivedException("Subcategory");
        }

        int deletedSubcategories = source.subcategories().size();
        int movedMovements = movementRepository.reassignCategory(
                userId,
                sourceId,
                targetId,
                targetSubcategoryId
        );

        boolean deleted = categoryRepository.deleteByUserIdAndId(userId, sourceId);
        if (!deleted) {
            throw new ResourceNotFoundException("Category", "id", sourceId.value().toString());
        }

        return new MergeCategoryResult(movedMovements, deletedSubcategories);
    }
}
