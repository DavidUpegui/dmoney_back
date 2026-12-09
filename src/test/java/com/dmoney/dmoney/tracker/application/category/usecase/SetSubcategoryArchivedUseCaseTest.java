package com.dmoney.dmoney.tracker.application.category.usecase;

import com.dmoney.dmoney.shared.domain.models.UserId;
import com.dmoney.dmoney.tracker.application.category.helpers.CategoryLoader;
import com.dmoney.dmoney.tracker.application.category.result.SubcategoryResult;
import com.dmoney.dmoney.tracker.application.port.AuthenticatedUserProvider;
import com.dmoney.dmoney.tracker.domain.category.model.Category;
import com.dmoney.dmoney.tracker.domain.category.model.CategoryDescription;
import com.dmoney.dmoney.tracker.domain.category.model.CategoryName;
import com.dmoney.dmoney.tracker.domain.category.model.CategoryType;
import com.dmoney.dmoney.tracker.domain.category.model.Subcategory;
import com.dmoney.dmoney.tracker.domain.category.model.SubcategoryDescription;
import com.dmoney.dmoney.tracker.domain.category.model.SubcategoryName;
import com.dmoney.dmoney.tracker.domain.category.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SetSubcategoryArchivedUseCaseTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryLoader categoryLoader;

    @Mock
    private AuthenticatedUserProvider authProvider;

    @InjectMocks
    private SetSubcategoryArchivedUseCase useCase;

    private UserId userId;
    private Category category;
    private Subcategory subcategory;

    @BeforeEach
    void setUp(){
        userId = UserId.newId();
        category = Category.create(
                userId,
                CategoryName.from("Food"),
                CategoryDescription.from("Food"),
                CategoryType.OUTCOME
        );
        subcategory = category.addSubcategory(
                SubcategoryName.from("Groceries"),
                SubcategoryDescription.from("Groceries")
        );
        when(authProvider.currentUserId()).thenReturn(userId);
        when(categoryLoader.load(userId, category.id())).thenReturn(category);
        when(categoryRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void cat24_archives_the_subcategory(){
        SubcategoryResult result = useCase.execute(
                category.id().value().toString(),
                subcategory.id().value().toString(),
                true
        );

        assertNotNull(result.archivedAt());
        verify(categoryRepository).save(category);
    }

    @Test
    void cat24_restores_the_subcategory(){
        subcategory.archive(java.time.OffsetDateTime.now());

        SubcategoryResult result = useCase.execute(
                category.id().value().toString(),
                subcategory.id().value().toString(),
                false
        );

        assertNull(result.archivedAt());
        verify(categoryRepository).save(category);
    }
}
