package com.dmoney.dmoney.tracker.application.category.usecase;

import com.dmoney.dmoney.shared.domain.exceptions.ResourceArchivedException;
import com.dmoney.dmoney.shared.domain.exceptions.ResourceNotFoundException;
import com.dmoney.dmoney.shared.domain.exceptions.ValidationException;
import com.dmoney.dmoney.shared.domain.models.UserId;
import com.dmoney.dmoney.tracker.application.category.commands.MergeSubcategoryCommand;
import com.dmoney.dmoney.tracker.application.category.helpers.CategoryLoader;
import com.dmoney.dmoney.tracker.application.category.result.MergeSubcategoryResult;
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
class MergeSubcategoryUseCaseTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryLoader categoryLoader;

    @Mock
    private MovementRepository movementRepository;

    @Mock
    private AuthenticatedUserProvider authProvider;

    @InjectMocks
    private MergeSubcategoryUseCase useCase;

    private UserId userId;
    private Category category;
    private Subcategory source;
    private Subcategory target;

    @BeforeEach
    void setUp(){
        userId = UserId.newId();
        category = Category.create(
                userId,
                CategoryName.from("Food"),
                CategoryDescription.from("Food"),
                CategoryType.OUTCOME
        );
        source = category.addSubcategory(
                SubcategoryName.from("Old groceries"),
                SubcategoryDescription.from("Old")
        );
        target = category.addSubcategory(
                SubcategoryName.from("Groceries"),
                SubcategoryDescription.from("Groceries")
        );
        when(authProvider.currentUserId()).thenReturn(userId);
    }

    private MergeSubcategoryCommand command(){
        return new MergeSubcategoryCommand(
                category.id().value().toString(),
                source.id().value().toString(),
                target.id().value().toString()
        );
    }

    @Test
    void cat26_moves_the_movements_and_deletes_the_source(){
        when(categoryLoader.load(userId, category.id())).thenReturn(category);
        when(movementRepository.reassignSubcategory(
                userId, category.id(), source.id(), target.id()
        )).thenReturn(3);
        when(categoryRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        MergeSubcategoryResult result = useCase.execute(command());

        assertEquals(3, result.movedMovements());
        verify(movementRepository).reassignSubcategory(
                userId, category.id(), source.id(), target.id()
        );
        verify(categoryRepository).save(category);
        assertThrows(ResourceNotFoundException.class, () -> category.subcategory(source.id()));
    }

    @Test
    void cat26_rejects_a_merge_into_itself(){
        assertThrows(ValidationException.class, () -> useCase.execute(
                new MergeSubcategoryCommand(
                        category.id().value().toString(),
                        source.id().value().toString(),
                        source.id().value().toString()
                )
        ));
        verify(movementRepository, never()).reassignSubcategory(any(), any(), any(), any());
    }

    @Test
    void cat26_rejects_an_archived_target(){
        when(categoryLoader.load(userId, category.id())).thenReturn(category);
        target.archive(java.time.OffsetDateTime.now());

        assertThrows(ResourceArchivedException.class, () -> useCase.execute(command()));
    }

    @Test
    void cat26_rejects_a_missing_source(){
        when(categoryLoader.load(userId, category.id())).thenReturn(category);

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(
                new MergeSubcategoryCommand(
                        category.id().value().toString(),
                        SubcategoryId.newId().value().toString(),
                        target.id().value().toString()
                )
        ));
    }

    @Test
    void cat26_rejects_a_missing_target(){
        when(categoryLoader.load(userId, category.id())).thenReturn(category);

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(
                new MergeSubcategoryCommand(
                        category.id().value().toString(),
                        source.id().value().toString(),
                        SubcategoryId.newId().value().toString()
                )
        ));
    }
}
