package com.dmoney.dmoney.tracker.application.category.usecase;

import com.dmoney.dmoney.shared.domain.exceptions.ResourceArchivedException;
import com.dmoney.dmoney.shared.domain.exceptions.ValidationException;
import com.dmoney.dmoney.shared.domain.models.UserId;
import com.dmoney.dmoney.tracker.application.category.commands.MergeSubcategoryCommand;
import com.dmoney.dmoney.tracker.application.category.helpers.CategoryLoader;
import com.dmoney.dmoney.tracker.application.category.result.MergeSubcategoryResult;
import com.dmoney.dmoney.tracker.application.port.AuthenticatedUserProvider;
import com.dmoney.dmoney.tracker.domain.category.model.Category;
import com.dmoney.dmoney.tracker.domain.category.model.CategoryId;
import com.dmoney.dmoney.tracker.domain.category.model.SubcategoryId;
import com.dmoney.dmoney.tracker.domain.category.repository.CategoryRepository;
import com.dmoney.dmoney.tracker.domain.movement.repository.MovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MergeSubcategoryUseCase {

    private final CategoryRepository categoryRepository;
    private final CategoryLoader categoryLoader;
    private final MovementRepository movementRepository;
    private final AuthenticatedUserProvider authProvider;

    @Transactional
    public MergeSubcategoryResult execute(MergeSubcategoryCommand command){
        UserId userId = authProvider.currentUserId();
        CategoryId categoryId = CategoryId.from(command.categoryId());
        SubcategoryId sourceId = SubcategoryId.from(command.sourceSubcategoryId());
        SubcategoryId targetId = SubcategoryId.from(command.targetSubcategoryId());

        if (sourceId.equals(targetId)) {
            throw new ValidationException("A subcategory cannot be merged into itself.");
        }

        Category category = categoryLoader.load(userId, categoryId);
        category.subcategory(sourceId);
        if (category.subcategory(targetId).isArchived()) {
            throw new ResourceArchivedException("Subcategory");
        }

        int movedMovements = movementRepository.reassignSubcategory(
                userId,
                categoryId,
                sourceId,
                targetId
        );

        category.deleteSubcategory(sourceId);
        categoryRepository.save(category);

        return new MergeSubcategoryResult(movedMovements);
    }
}
