package com.dmoney.dmoney.tracker.infrastructure.controller.category;

import com.dmoney.dmoney.tracker.application.category.commands.*;
import com.dmoney.dmoney.tracker.application.category.result.CategoryResult;
import com.dmoney.dmoney.tracker.application.category.result.MergeCategoryResult;
import com.dmoney.dmoney.tracker.application.category.result.MergeSubcategoryResult;
import com.dmoney.dmoney.tracker.application.category.result.SubcategoryResult;
import com.dmoney.dmoney.tracker.application.category.usecase.*;
import com.dmoney.dmoney.tracker.infrastructure.controller.category.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CreateCategoryUseCase createCategoryUseCase;
    private final FindAllCategoriesUseCase findAllCategoriesUseCase;
    private final FindCategoryByIdUseCase findCategoryByIdUseCase;
    private final DeleteCategoryUseCase deleteCategoryUseCase;
    private final AddSubcategoryUseCase addSubcategoryUseCase;
    private final EditCategoryUseCase editCategoryUseCase;
    private final EditSubcategoryUseCase editSubcategoryUseCase;
    private final FindAllSubcategoriesByCategoryIdUseCase findAllSubcategoriesByCategoryIdUseCase;
    private final DeleteSubcategoryUseCase deleteSubcategoryUseCase;
    private final SetCategoryArchivedUseCase setCategoryArchivedUseCase;
    private final SetSubcategoryArchivedUseCase setSubcategoryArchivedUseCase;
    private final MergeCategoryUseCase mergeCategoryUseCase;
    private final MergeSubcategoryUseCase mergeSubcategoryUseCase;

    @PostMapping
    public ResponseEntity<CategoryResult> createCategory(
            @RequestBody @Valid CreateCategoryRequest request
    ){
            CreateCategoryCommand command = new CreateCategoryCommand(
                    request.name(),
                    request.description(),
                    request.type(),
                    request.icon(),
                    request.color()
            );

            CategoryResult categoryCreated = createCategoryUseCase.execute(command);
            return ResponseEntity.status(HttpStatus.CREATED).body(categoryCreated);
    }

    @GetMapping
    public ResponseEntity<List<CategoryResult>> findAllCategories(){
        return ResponseEntity
                .ok()
                .body(findAllCategoriesUseCase.execute());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResult> findCategoryById(@PathVariable String id){

        return ResponseEntity
                .ok()
                .body(
                        findCategoryByIdUseCase.execute(id)
                );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable String id){
        deleteCategoryUseCase.execute(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{categoryId}/subcategories")
    public ResponseEntity<SubcategoryResult> createSubcategory(
            @PathVariable String categoryId,
            @RequestBody @Valid CreateSubcategoryRequest request
    ){
        AddSubcategoryCommand command = new AddSubcategoryCommand(
                categoryId,
                request.name(),
                request.description(),
                request.icon(),
                request.color()
        );

        SubcategoryResult subcategory = addSubcategoryUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(subcategory);
    }

    @PatchMapping("/{catIdParam}")
    public ResponseEntity<CategoryResult> editCategory(
            @PathVariable String catIdParam,
            @RequestBody @Valid EditCategoryRequest request
    ){

        EditCategoryCommand command =
                new EditCategoryCommand(
                        catIdParam,
                        request.name(),
                        request.description(),
                        request.type(),
                        request.icon(),
                        request.color()
                );

        CategoryResult category = editCategoryUseCase.execute(command);

        return ResponseEntity
                .ok()
                .body(category);

    }

    @PatchMapping("/{categoryId}/subcategories/{subcategoryId}")
    public ResponseEntity<SubcategoryResult> editSubcategory(
            @PathVariable String categoryId,
            @PathVariable String subcategoryId,
            @RequestBody @Valid EditSubcategoryRequest request
    ){

        EditSubcategoryCommand command = new EditSubcategoryCommand(
            categoryId,
            subcategoryId,
                request.name(),
                request.description(),
                request.icon(),
                request.color()
        );

        SubcategoryResult subcategory =  editSubcategoryUseCase.execute(command);

        return ResponseEntity
                .ok()
                .body(subcategory);
    }

    @GetMapping("/{categoryId}/subcategories")
    public ResponseEntity<List<SubcategoryResult>> findAllSubcategoriesByCatId(
            @PathVariable String categoryId
    ){

        List<SubcategoryResult> subcategories =
                findAllSubcategoriesByCategoryIdUseCase.execute(categoryId);

        return ResponseEntity
                .ok()
                .body(subcategories);
    }

    @DeleteMapping("/{pathCategoryId}/subcategories/{pathSubcategoryId}")
    public ResponseEntity<Void> deleteSubcategory(
            @PathVariable String pathCategoryId,
            @PathVariable String pathSubcategoryId
    ){
        deleteSubcategoryUseCase.execute(new DeleteSubcategoryCommand(
                pathCategoryId,
                pathSubcategoryId
        ));

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/archive")
    public ResponseEntity<CategoryResult> archiveCategory(@PathVariable String id){
        return ResponseEntity.ok(setCategoryArchivedUseCase.execute(id, true));
    }

    @PostMapping("/{id}/unarchive")
    public ResponseEntity<CategoryResult> unarchiveCategory(@PathVariable String id){
        return ResponseEntity.ok(setCategoryArchivedUseCase.execute(id, false));
    }

    @PostMapping("/{categoryId}/subcategories/{subcategoryId}/archive")
    public ResponseEntity<SubcategoryResult> archiveSubcategory(
            @PathVariable String categoryId,
            @PathVariable String subcategoryId
    ){
        return ResponseEntity.ok(
                setSubcategoryArchivedUseCase.execute(categoryId, subcategoryId, true)
        );
    }

    @PostMapping("/{categoryId}/subcategories/{subcategoryId}/unarchive")
    public ResponseEntity<SubcategoryResult> unarchiveSubcategory(
            @PathVariable String categoryId,
            @PathVariable String subcategoryId
    ){
        return ResponseEntity.ok(
                setSubcategoryArchivedUseCase.execute(categoryId, subcategoryId, false)
        );
    }

    @PostMapping("/{sourceCategoryId}/merge")
    public ResponseEntity<MergeCategoryResult> mergeCategory(
            @PathVariable String sourceCategoryId,
            @RequestBody @Valid MergeCategoryRequest request
    ){
        MergeCategoryResult result = mergeCategoryUseCase.execute(new MergeCategoryCommand(
                sourceCategoryId,
                request.targetCategoryId(),
                request.targetSubcategoryId()
        ));

        return ResponseEntity.ok(result);
    }

    @PostMapping("/{categoryId}/subcategories/{sourceSubcategoryId}/merge")
    public ResponseEntity<MergeSubcategoryResult> mergeSubcategory(
            @PathVariable String categoryId,
            @PathVariable String sourceSubcategoryId,
            @RequestBody @Valid MergeSubcategoryRequest request
    ){
        MergeSubcategoryResult result = mergeSubcategoryUseCase.execute(
                new MergeSubcategoryCommand(
                        categoryId,
                        sourceSubcategoryId,
                        request.targetSubcategoryId()
                )
        );

        return ResponseEntity.ok(result);
    }
}
