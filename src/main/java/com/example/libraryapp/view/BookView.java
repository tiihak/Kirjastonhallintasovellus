package com.example.libraryapp.view;

import com.example.libraryapp.entity.Book;
import com.example.libraryapp.entity.Category;
import com.example.libraryapp.repository.BookRepository;
import com.example.libraryapp.repository.CategoryRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

@PermitAll
@Route(value = "books", layout = MainLayout.class)
public class BookView extends VerticalLayout {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    private final Grid<Book> grid = new Grid<>(Book.class, false);

    private final TextField titleField = new TextField("Kirjan nimi");
    private final TextField authorField = new TextField("Kirjoittaja");
    private final TextField isbnField = new TextField("ISBN");
    private final DatePicker publishDateField = new DatePicker("Julkaisupäivä");
    private final Checkbox availableField = new Checkbox("Saatavilla");
    private final ComboBox<Category> categoryField = new ComboBox<>("Kategoria");

    private final TextField searchTitleField = new TextField("Hae kirjan nimellä");
    private final TextField searchAuthorField = new TextField("Hae kirjoittajalla");
    private final Select<String> searchAvailableField = new Select<>();

    private final Button searchButton = new Button("Hae");
    private final Button resetSearchButton = new Button("Tyhjennä haku");

    private final Button saveButton = new Button("Tallenna");
    private final Button deleteButton = new Button("Poista");
    private final Button clearButton = new Button("Tyhjennä lomake");

    private Book selectedBook;

    public BookView(BookRepository bookRepository, CategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;

        H2 title = new H2("Kirjat");
        Paragraph infoText = new Paragraph("Valitse rivi gridistä, jos haluat muokata olemassa olevaa kirjaa.");
        H3 searchTitle = new H3("Haku");

        configureLayout();
        configureFields();
        configureSearchFields();
        configureButtons();
        configureGrid();

        HorizontalLayout searchLayout = new HorizontalLayout(
                searchTitleField,
                searchAuthorField,
                searchAvailableField,
                searchButton,
                resetSearchButton
        );
        searchLayout.setAlignItems(Alignment.END);
        searchLayout.setWrap(true);

        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, deleteButton, clearButton);
        buttonLayout.setSpacing(true);

        add(
                title,
                infoText,
                searchTitle,
                searchLayout,
                titleField,
                authorField,
                isbnField,
                publishDateField,
                availableField,
                categoryField,
                buttonLayout,
                grid
        );

        updateCategoryList();
        updateBookList();
    }

    private void configureLayout() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "#f4f6f8");
    }

    private void configureFields() {
        titleField.setWidth("320px");
        authorField.setWidth("320px");
        isbnField.setWidth("320px");
        publishDateField.setWidth("320px");
        categoryField.setWidth("320px");

        titleField.getStyle().set("background-color", "white").set("border-radius", "8px");
        authorField.getStyle().set("background-color", "white").set("border-radius", "8px");
        isbnField.getStyle().set("background-color", "white").set("border-radius", "8px");
        categoryField.getStyle().set("background-color", "white").set("border-radius", "8px");

        categoryField.setItems(categoryRepository.findAll());
        categoryField.setItemLabelGenerator(Category::getName);
    }

    private void configureSearchFields() {
        searchTitleField.setWidth("240px");
        searchAuthorField.setWidth("240px");
        searchAvailableField.setWidth("180px");

        searchAvailableField.setLabel("Saatavuus");
        searchAvailableField.setItems("Kaikki", "Saatavilla", "Ei saatavilla");
        searchAvailableField.setValue("Kaikki");
    }

    private void configureButtons() {
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
        clearButton.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        searchButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        resetSearchButton.addThemeVariants(ButtonVariant.LUMO_CONTRAST);

        saveButton.addClickListener(event -> saveBook());
        deleteButton.addClickListener(event -> deleteBook());
        clearButton.addClickListener(event -> clearForm());

        searchButton.addClickListener(event -> searchBooks());
        resetSearchButton.addClickListener(event -> resetSearch());
    }

    private void configureGrid() {
        grid.addColumn(Book::getId).setHeader("ID").setWidth("90px").setFlexGrow(0);
        grid.addColumn(Book::getTitle).setHeader("Kirjan nimi").setAutoWidth(true);
        grid.addColumn(Book::getAuthor).setHeader("Kirjoittaja").setAutoWidth(true);
        grid.addColumn(Book::getIsbn).setHeader("ISBN").setAutoWidth(true);
        grid.addColumn(Book::getPublishDate).setHeader("Julkaisupäivä").setAutoWidth(true);
        grid.addColumn(book -> book.isAvailable() ? "Kyllä" : "Ei").setHeader("Saatavilla").setAutoWidth(true);
        grid.addColumn(book -> book.getCategory() != null ? book.getCategory().getName() : "")
                .setHeader("Kategoria")
                .setAutoWidth(true);

        grid.setWidthFull();
        grid.setHeight("500px");

        grid.getStyle()
                .set("background-color", "white")
                .set("border-radius", "10px")
                .set("box-shadow", "0 2px 8px rgba(0,0,0,0.08)")
                .set("margin-top", "20px");

        grid.asSingleSelect().addValueChangeListener(event -> {
            selectedBook = event.getValue();

            if (selectedBook != null) {
                titleField.setValue(selectedBook.getTitle() != null ? selectedBook.getTitle() : "");
                authorField.setValue(selectedBook.getAuthor() != null ? selectedBook.getAuthor() : "");
                isbnField.setValue(selectedBook.getIsbn() != null ? selectedBook.getIsbn() : "");
                publishDateField.setValue(selectedBook.getPublishDate());
                availableField.setValue(selectedBook.isAvailable());
                categoryField.setValue(selectedBook.getCategory());
            }
        });
    }

    private void saveBook() {
        String title = titleField.getValue().trim();
        String author = authorField.getValue().trim();
        String isbn = isbnField.getValue().trim();

        if (title.isEmpty()) {
            showError("Kirjan nimi ei saa olla tyhjä");
            return;
        }

        if (author.isEmpty()) {
            showError("Kirjoittaja ei saa olla tyhjä");
            return;
        }

        if (publishDateField.getValue() == null) {
            showError("Julkaisupäivä pitää valita");
            return;
        }

        if (categoryField.getValue() == null) {
            showError("Kategoria pitää valita");
            return;
        }

        if (selectedBook == null) {
            selectedBook = new Book();
        }

        selectedBook.setTitle(title);
        selectedBook.setAuthor(author);
        selectedBook.setIsbn(isbn);
        selectedBook.setPublishDate(publishDateField.getValue());
        selectedBook.setAvailable(availableField.getValue());
        selectedBook.setCategory(categoryField.getValue());

        bookRepository.save(selectedBook);

        Notification notification = Notification.show("Kirja tallennettu");
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        clearForm();
        updateBookList();
    }

    private void deleteBook() {
        if (selectedBook == null) {
            showError("Valitse poistettava kirja");
            return;
        }

        bookRepository.delete(selectedBook);

        Notification notification = Notification.show("Kirja poistettu");
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        clearForm();
        updateBookList();
    }

    private void clearForm() {
        selectedBook = null;
        titleField.clear();
        authorField.clear();
        isbnField.clear();
        publishDateField.clear();
        availableField.clear();
        categoryField.clear();
        grid.asSingleSelect().clear();
    }

    private void updateBookList() {
        grid.setItems(bookRepository.findAll());
    }

    private void updateCategoryList() {
        categoryField.setItems(categoryRepository.findAll());
    }

    private void searchBooks() {
        Specification<Book> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (!searchTitleField.getValue().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("title")),
                        "%" + searchTitleField.getValue().trim().toLowerCase() + "%"
                ));
            }

            if (!searchAuthorField.getValue().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("author")),
                        "%" + searchAuthorField.getValue().trim().toLowerCase() + "%"
                ));
            }

            if ("Saatavilla".equals(searchAvailableField.getValue())) {
                predicates.add(criteriaBuilder.equal(root.get("available"), true));
            } else if ("Ei saatavilla".equals(searchAvailableField.getValue())) {
                predicates.add(criteriaBuilder.equal(root.get("available"), false));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        grid.setItems(bookRepository.findAll(specification));
    }

    private void resetSearch() {
        searchTitleField.clear();
        searchAuthorField.clear();
        searchAvailableField.setValue("Kaikki");
        updateBookList();
    }

    private void showError(String message) {
        Notification notification = Notification.show(message);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}