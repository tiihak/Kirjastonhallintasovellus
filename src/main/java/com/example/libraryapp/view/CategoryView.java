package com.example.libraryapp.view;

import com.example.libraryapp.entity.Category;
import com.example.libraryapp.repository.CategoryRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@PermitAll
@Route(value = "categories", layout = MainLayout.class)
public class CategoryView extends VerticalLayout {

    private final CategoryRepository categoryRepository;
    private final Grid<Category> grid = new Grid<>(Category.class, false);

    private final TextField nameField = new TextField("Kategorian nimi");
    private final TextField descriptionField = new TextField("Kuvaus");

    private final Button saveButton = new Button("Tallenna");
    private final Button deleteButton = new Button("Poista");
    private final Button clearButton = new Button("Tyhjennä");

    private Category selectedCategory;

    public CategoryView(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;

        H2 title = new H2("Kategoriat");
        Paragraph infoText = new Paragraph("Valitse rivi gridistä, jos haluat muokata olemassa olevaa kategoriaa.");

        configureLayout();
        configureFields();
        configureButtons();
        configureGrid();

        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, deleteButton, clearButton);
        buttonLayout.setSpacing(true);

        add(title, infoText, nameField, descriptionField, buttonLayout, grid);

        updateList();
    }

    private void configureLayout() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "#f4f6f8");
    }

    private void configureFields() {
        nameField.setWidth("320px");
        descriptionField.setWidth("320px");

        nameField.getStyle().set("background-color", "white").set("border-radius", "8px");
        descriptionField.getStyle().set("background-color", "white").set("border-radius", "8px");
    }

    private void configureButtons() {
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
        clearButton.addThemeVariants(ButtonVariant.LUMO_CONTRAST);

        saveButton.addClickListener(event -> saveCategory());
        deleteButton.addClickListener(event -> deleteCategory());
        clearButton.addClickListener(event -> clearForm());
    }

    private void configureGrid() {
        grid.addColumn(Category::getId).setHeader("ID").setWidth("100px").setFlexGrow(0);
        grid.addColumn(Category::getName).setHeader("Nimi").setAutoWidth(true);
        grid.addColumn(Category::getDescription).setHeader("Kuvaus").setAutoWidth(true);

        grid.setWidthFull();
        grid.setHeight("350px");
        grid.getStyle()
                .set("background-color", "white")
                .set("border-radius", "10px")
                .set("box-shadow", "0 2px 8px rgba(0,0,0,0.08)");

        grid.asSingleSelect().addValueChangeListener(event -> {
            selectedCategory = event.getValue();

            if (selectedCategory != null) {
                nameField.setValue(selectedCategory.getName() != null ? selectedCategory.getName() : "");
                descriptionField.setValue(selectedCategory.getDescription() != null ? selectedCategory.getDescription() : "");
            }
        });
    }

    private void saveCategory() {
        String name = nameField.getValue().trim();
        String description = descriptionField.getValue().trim();

        if (name.isEmpty()) {
            Notification notification = Notification.show("Kategorian nimi ei saa olla tyhjä");
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        if (selectedCategory == null) {
            selectedCategory = new Category();
        }

        selectedCategory.setName(name);
        selectedCategory.setDescription(description);

        categoryRepository.save(selectedCategory);

        Notification notification = Notification.show("Kategoria tallennettu");
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        clearForm();
        updateList();
    }

    private void deleteCategory() {
        if (selectedCategory == null) {
            Notification notification = Notification.show("Valitse poistettava kategoria");
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        categoryRepository.delete(selectedCategory);

        Notification notification = Notification.show("Kategoria poistettu");
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        clearForm();
        updateList();
    }

    private void clearForm() {
        selectedCategory = null;
        nameField.clear();
        descriptionField.clear();
        grid.asSingleSelect().clear();
    }

    private void updateList() {
        grid.setItems(categoryRepository.findAll());
    }
}