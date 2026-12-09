package com.dmoney.dmoney.tracker.application.category.usecase;

import com.dmoney.dmoney.shared.domain.models.UserId;
import com.dmoney.dmoney.tracker.application.category.helpers.CategoryLoader;
import com.dmoney.dmoney.tracker.application.category.result.SubcategoryResult;
import com.dmoney.dmoney.tracker.application.port.AuthenticatedUserProvider;
import com.dmoney.dmoney.tracker.domain.category.model.Category;
import com.dmoney.dmoney.tracker.domain.category.model.CategoryId;
import com.dmoney.dmoney.tracker.domain.category.model.SubcategoryId;
import com.dmoney.dmoney.tracker.domain.category.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class ArchiveSubcategoryUseCase {

    private final CategoryRepository categoryRepository;
    private final CategoryLoader categoryLoader;
    private final AuthenticatedUserProvider authProvider;

    public SubcategoryResult execute(String categoryId, String subcategoryId){
        UserId userId = authProvider.currentUserId();
        CategoryId categoryKey = CategoryId.from(categoryId);
        SubcategoryId subcategoryKey = SubcategoryId.from(subcategoryId);
        Category category = categoryLoader.load(userId, categoryKey);

        category.archiveSubcategory(subcategoryKey, OffsetDateTime.now(ZoneOffset.UTC));
        categoryRepository.save(category);

        return SubcategoryResult.from(category.subcategory(subcategoryKey), categoryId);
    }
}
