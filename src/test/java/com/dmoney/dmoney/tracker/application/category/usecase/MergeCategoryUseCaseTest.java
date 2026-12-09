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
import com.dmoney.dmoney.tracker.domain.category.model.CategoryDescription;
import com.dmoney.dmoney.tracker.domain.category.model.CategoryName;
import com.dmoney.dmoney.tracker.domain.category.model.CategoryType;
import com.dmoney.dmoney.tracker.domain.category.model.Subcategory;
import com.dmoney.dmoney.tracker.domain.category.model.SubcategoryDescription;
import com.dmoney.dmoney.tracker.domain.category.model.SubcategoryId;
import com.dmoney.dmoney.tracker.domain.category.model.SubcategoryName;
import com.dmoney.dmoney.tracker.domain.category.repository.CategoryRepository;
import com.dmoney.dmoney.tracker.domain.movement.repository.MovementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MergeCategoryUseCaseTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryLoader categoryLoader;

    @Mock
    private MovementRepository movementRepository;

    @Mock
    private AuthenticatedUserProvider authProvider;

    @InjectMocks
    private MergeCategoryUseCase useCase;

    private UserId userId;
    private Category source;
    private Subcategory sourceSubcategory;
    private Category target;
    private Subcategory targetSubcategory;

    @BeforeEach
    void setUp(){
        userId = UserId.newId();
        source = Category.create(
                userId,
                CategoryName.from("Old food"),
                CategoryDescription.from("Old"),
                CategoryType.OUTCOME
        );
        sourceSubcategory = source.addSubcategory(
                SubcategoryName.from("Groceries"),
                SubcategoryDescription.from("Groceries")
        );
        target = Category.create(
                userId,
                CategoryName.from("Food"),
                CategoryDescription.from("Food"),
                CategoryType.OUTCOME
        );
        targetSubcategory = target.addSubcategory(
                SubcategoryName.from("Market"),
                SubcategoryDescription.from("Market")
        );
        when(authProvider.currentUserId()).thenReturn(userId);
    }

    private MergeCategoryCommand command(){
        return new MergeCategoryCommand(
                source.id().value().toString(),
                target.id().value().toString(),
                targetSubcategory.id().value().toString()
        );
    }

    @Test
    void cat25_moves_the_movements_and_deletes_the_source(){
        when(categoryLoader.load(userId, source.id())).thenReturn(source);
        when(categoryLoader.load(userId, target.id())).thenReturn(target);
        when(movementRepository.reassignCategory(
                userId, source.id(), target.id(), targetSubcategory.id()
        )).thenReturn(7);
        when(categoryRepository.deleteByUserIdAndId(userId, source.id())).thenReturn(true);

        MergeCategoryResult result = useCase.execute(command());

        assertEquals(7, result.movedMovements());
        assertEquals(1, result.deletedSubcategories());
        verify(movementRepository).reassignCategory(
                userId, source.id(), target.id(), targetSubcategory.id()
        );
        verify(categoryRepository).deleteByUserIdAndId(userId, source.id());
    }

    @Test
    void cat25_rejects_a_merge_into_itself(){
        MergeCategoryCommand command = new MergeCategoryCommand(
                source.id().value().toString(),
                source.id().value().toString(),
                sourceSubcategory.id().value().toString()
        );

        assertThrows(ValidationException.class, () -> useCase.execute(command));
        verify(movementRepository, never()).reassignCategory(
                any(), any(), any(), any()
        );
    }

    @Test
    void cat25_rejects_a_different_type(){
        Category income = Category.create(
                userId,
                CategoryName.from("Salary"),
                CategoryDescription.from("Salary"),
                CategoryType.INCOME
        );
        Subcategory incomeSubcategory = income.addSubcategory(
                SubcategoryName.from("Monthly"),
                SubcategoryDescription.from("Monthly")
        );
        when(categoryLoader.load(userId, source.id())).thenReturn(source);
        when(categoryLoader.load(userId, income.id())).thenReturn(income);

        assertThrows(ValidationException.class, () -> useCase.execute(
                new MergeCategoryCommand(
                        source.id().value().toString(),
                        income.id().value().toString(),
                        incomeSubcategory.id().value().toString()
                )
        ));
    }

    @Test
    void cat25_rejects_an_archived_target(){
        target.archive(java.time.OffsetDateTime.now());
        when(categoryLoader.load(userId, source.id())).thenReturn(source);
        when(categoryLoader.load(userId, target.id())).thenReturn(target);

        assertThrows(ResourceArchivedException.class, () -> useCase.execute(command()));
    }

    @Test
    void cat25_rejects_an_archived_target_subcategory(){
        targetSubcategory.archive(java.time.OffsetDateTime.now());
        when(categoryLoader.load(userId, source.id())).thenReturn(source);
        when(categoryLoader.load(userId, target.id())).thenReturn(target);

        assertThrows(ResourceArchivedException.class, () -> useCase.execute(command()));
    }

    @Test
    void cat25_rejects_a_missing_target_subcategory(){
        when(categoryLoader.load(userId, source.id())).thenReturn(source);
        when(categoryLoader.load(userId, target.id())).thenReturn(target);

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(
                new MergeCategoryCommand(
                        source.id().value().toString(),
                        target.id().value().toString(),
                        SubcategoryId.newId().value().toString()
                )
        ));
    }
}
