package com.dmoney.dmoney.tracker.domain.category.model;

import com.dmoney.dmoney.shared.domain.exceptions.ResourceAlreadyExistsException;
import com.dmoney.dmoney.shared.domain.exceptions.ResourceNotFoundException;
import com.dmoney.dmoney.shared.domain.models.UserId;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Category {
    private final UserId userId;
    private final CategoryId id;
    private CategoryName name;
    private CategoryDescription description;
    private CategoryType categoryType;
    private CategoryIcon icon;
    private CategoryColor color;
    private OffsetDateTime archivedAt;
    private final Set<Subcategory> subcategories = new HashSet<>();

    private Category(
            UserId userId,
            CategoryId id,
            CategoryName name,
            CategoryDescription description,
            Set<Subcategory> subcategories,
            CategoryType categoryType,
            CategoryIcon icon,
            CategoryColor color,
            OffsetDateTime archivedAt
    ) {
        this.userId = Objects.requireNonNull(userId);
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.description = Objects.requireNonNull(description);
        this.categoryType = Objects.requireNonNull(categoryType);
        this.icon = icon;
        this.color = color;
        this.archivedAt = archivedAt;
        this.subcategories.addAll(
                Objects.requireNonNull(subcategories)
        );
    }

    public static Category create(UserId userId, CategoryName name, CategoryDescription description, CategoryType categoryType){
        return create(userId, name, description, categoryType, null, null);
    }

    public static Category create(
            UserId userId,
            CategoryName name,
            CategoryDescription description,
            CategoryType categoryType,
            CategoryIcon icon,
            CategoryColor color
    ){
        return new Category(
                userId,
                CategoryId.newId(),
                name,
                description,
                Set.of(),
                categoryType,
                icon,
                color,
                null
        );
    }

    public static Category rehydrate(UserId userId,
                              CategoryId categoryId,
                              CategoryName name,
                              CategoryDescription description,
                              Set<Subcategory> subcategories,
                              CategoryType categoryType,
                              CategoryIcon icon,
                              CategoryColor color){
        return rehydrate(
                userId,
                categoryId,
                name,
                description,
                subcategories,
                categoryType,
                icon,
                color,
                null
        );
    }

    public static Category rehydrate(UserId userId,
                              CategoryId categoryId,
                              CategoryName name,
                              CategoryDescription description,
                              Set<Subcategory> subcategories,
                              CategoryType categoryType,
                              CategoryIcon icon,
                              CategoryColor color,
                              OffsetDateTime archivedAt){
        return new Category(
                userId,
                categoryId,
                name,
                description,
                subcategories,
                categoryType,
                icon,
                color,
                archivedAt
        );
    }

    public void changeName(CategoryName name){
            this.name = name;
    }

    public void changeDescription(CategoryDescription description){
            this.description = description;
    }

    public void changeType(CategoryType type){
        this.categoryType = type;
    }

    public void changeIcon(CategoryIcon icon){
        this.icon = icon;
    }

    public void changeColor(CategoryColor color){
        this.color = color;
    }

    public void archive(OffsetDateTime at){
        if (archivedAt == null) {
            archivedAt = Objects.requireNonNull(at);
        }
    }

    public void unarchive(){
        archivedAt = null;
    }

    public boolean isArchived(){
        return archivedAt != null;
    }

    public void archiveSubcategory(SubcategoryId subcategoryId, OffsetDateTime at){
        findSubcategory(subcategoryId).archive(at);
    }

    public void unarchiveSubcategory(SubcategoryId subcategoryId){
        findSubcategory(subcategoryId).unarchive();
    }

    public Subcategory addSubcategory(SubcategoryName name, SubcategoryDescription description){
        return addSubcategory(name, description, null, null);
    }

    public Subcategory addSubcategory(
            SubcategoryName name,
            SubcategoryDescription description,
            CategoryIcon icon,
            CategoryColor color
    ){
        Objects.requireNonNull(name);
        Objects.requireNonNull(description);

        if(hasSubcategoryWithName(name)){
            throw new ResourceAlreadyExistsException("Subcategory", "name", name().value());
        }
        Subcategory subcategory = new Subcategory(
                SubcategoryId.newId(),
                name,
                description,
                icon,
                color
        );
        subcategories.add(subcategory);

        return subcategory;
    }


    public Subcategory editSubcategory(SubcategoryId id, SubcategoryName newName, SubcategoryDescription newDescription){
        Objects.requireNonNull(id, "subcategory ID cannot be null in the edition");
        Subcategory subcategory = findSubcategory(id);

        if (newName != null) {
            if(subcategories.stream()
                    .anyMatch(sc -> !sc.id().equals(id)
                            && sc.name().equals(newName))){
                throw new ResourceAlreadyExistsException("Resource", "name", newName.value());
            }
            subcategory.rename(newName);
        }

        if (newDescription != null) {
            subcategory.changeDescription(newDescription);
        }
        return subcategory;
    }

    public void deleteSubcategory(SubcategoryId subcategoryId){
        boolean removed = subcategories.removeIf(
                sc -> sc.id().equals(subcategoryId)
        );

        if(!removed){
            throw new ResourceNotFoundException("Subcategory", "id", subcategoryId.value().toString());
        }
    }

    public Subcategory subcategory(SubcategoryId id) {
        return findSubcategory(id);
    }

    private Subcategory findSubcategory(SubcategoryId id) {
        return subcategories.stream()
                .filter(sc -> sc.id().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException("Subcategory", "id", id.value().toString())
                );
    }


    private boolean hasSubcategoryWithName(SubcategoryName name) {
        return subcategories.stream()
                .anyMatch(sc ->
                        sc.name().value().equalsIgnoreCase(name.value()));
    }

    public CategoryId id(){
        return this.id;
    }
    public UserId userId(){
        return this.userId;
    }
    public CategoryName name(){
        return this.name;
    }
    public CategoryDescription description(){
        return this.description;
    }
    public Set<Subcategory> subcategories(){
        return Collections.unmodifiableSet(this.subcategories);
    }
    public CategoryType categoryType(){
        return this.categoryType;
    }
    public CategoryIcon icon(){
        return this.icon;
    }
    public CategoryColor color(){
        return this.color;
    }
    public OffsetDateTime archivedAt(){
        return this.archivedAt;
    }
}
