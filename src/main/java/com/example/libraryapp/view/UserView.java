package com.example.libraryapp.view;

import com.example.libraryapp.entity.Role;
import com.example.libraryapp.entity.User;
import com.example.libraryapp.repository.UserRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.crypto.password.PasswordEncoder;

@RolesAllowed("ADMIN")
@Route(value = "users", layout = MainLayout.class)
public class UserView extends VerticalLayout {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Grid<User> grid = new Grid<>(User.class, false);

    private final TextField usernameField = new TextField("Käyttäjänimi");
    private final EmailField emailField = new EmailField("Sähköposti");
    private final PasswordField passwordField = new PasswordField("Salasana");
    private final Select<Role> roleField = new Select<>();

    private final Button saveButton = new Button("Tallenna");
    private final Button deleteButton = new Button("Poista");
    private final Button clearButton = new Button("Tyhjennä");

    private User selectedUser;

    public UserView(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;

        H2 title = new H2("Käyttäjät");
        Paragraph infoText = new Paragraph("Valitse rivi gridistä, jos haluat muokata olemassa olevaa käyttäjää.");

        configureLayout();
        configureFields();
        configureButtons();
        configureGrid();

        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, deleteButton, clearButton);

        add(title, infoText, usernameField, emailField, passwordField, roleField, buttonLayout, grid);

        updateList();
    }

    private void configureLayout() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "#f4f6f8");
    }

    private void configureFields() {
        usernameField.setWidth("320px");
        emailField.setWidth("320px");
        passwordField.setWidth("320px");
        roleField.setWidth("320px");

        usernameField.getStyle().set("background-color", "white").set("border-radius", "8px");
        emailField.getStyle().set("background-color", "white").set("border-radius", "8px");
        passwordField.getStyle().set("background-color", "white").set("border-radius", "8px");
        roleField.getStyle().set("background-color", "white").set("border-radius", "8px");

        roleField.setLabel("Rooli");
        roleField.setItems(Role.ADMIN, Role.SUPER, Role.USER);
        roleField.setValue(Role.USER);
    }

    private void configureButtons() {
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
        clearButton.addThemeVariants(ButtonVariant.LUMO_CONTRAST);

        saveButton.addClickListener(event -> saveUser());
        deleteButton.addClickListener(event -> deleteUser());
        clearButton.addClickListener(event -> clearForm());
    }

    private void configureGrid() {
        grid.addColumn(User::getId).setHeader("ID").setWidth("90px").setFlexGrow(0);
        grid.addColumn(User::getUsername).setHeader("Käyttäjänimi").setAutoWidth(true);
        grid.addColumn(User::getEmail).setHeader("Sähköposti").setAutoWidth(true);
        grid.addColumn(user -> user.getRole() != null ? user.getRole().name() : "")
                .setHeader("Rooli")
                .setAutoWidth(true);

        grid.setWidthFull();
        grid.setHeight("400px");
        grid.getStyle()
                .set("background-color", "white")
                .set("border-radius", "10px")
                .set("box-shadow", "0 2px 8px rgba(0,0,0,0.08)");

        grid.asSingleSelect().addValueChangeListener(event -> {
            selectedUser = event.getValue();

            if (selectedUser != null) {
                usernameField.setValue(selectedUser.getUsername() != null ? selectedUser.getUsername() : "");
                emailField.setValue(selectedUser.getEmail() != null ? selectedUser.getEmail() : "");
                passwordField.clear();
                roleField.setValue(selectedUser.getRole() != null ? selectedUser.getRole() : Role.USER);
            }
        });
    }

    private void saveUser() {
        try {
            String username = usernameField.getValue().trim();
            String email = emailField.getValue().trim();
            String password = passwordField.getValue().trim();
            Role role = roleField.getValue();

            if (username.isEmpty()) {
                showError("Käyttäjänimi ei saa olla tyhjä");
                return;
            }

            if (email.isEmpty()) {
                showError("Sähköposti ei saa olla tyhjä");
                return;
            }

            if (!email.contains("@")) {
                showError("Sähköpostin muoto ei ole oikea");
                return;
            }

            if (selectedUser == null && password.isEmpty()) {
                showError("Salasana ei saa olla tyhjä");
                return;
            }

            if (role == null) {
                showError("Rooli pitää valita");
                return;
            }

            User userToSave = (selectedUser == null) ? new User() : selectedUser;

            userToSave.setUsername(username);
            userToSave.setEmail(email);
            userToSave.setRole(role);

            if (!password.isEmpty()) {
                userToSave.setPassword(passwordEncoder.encode(password));
            }

            userRepository.save(userToSave);

            Notification notification = Notification.show("Käyttäjä tallennettu");
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

            clearForm();
            updateList();

        } catch (Exception e) {
            showError("Tallennus epäonnistui: " + e.getMessage());
        }
    }

    private void deleteUser() {
        try {
            if (selectedUser == null) {
                showError("Valitse poistettava käyttäjä");
                return;
            }

            userRepository.delete(selectedUser);

            Notification notification = Notification.show("Käyttäjä poistettu");
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

            clearForm();
            updateList();

        } catch (Exception e) {
            showError("Poisto epäonnistui: " + e.getMessage());
        }
    }

    private void clearForm() {
        selectedUser = null;
        usernameField.clear();
        emailField.clear();
        passwordField.clear();
        roleField.setValue(Role.USER);
        grid.asSingleSelect().clear();
    }

    private void updateList() {
        grid.setItems(userRepository.findAll());
    }

    private void showError(String message) {
        Notification notification = Notification.show(message);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}