package com.example.libraryapp.view;

import com.example.libraryapp.entity.Profile;
import com.example.libraryapp.entity.User;
import com.example.libraryapp.repository.ProfileRepository;
import com.example.libraryapp.repository.UserRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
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
@Route(value = "profiles", layout = MainLayout.class)
public class ProfileView extends VerticalLayout {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    private final Grid<Profile> grid = new Grid<>(Profile.class, false);

    private final TextField firstNameField = new TextField("Etunimi");
    private final TextField lastNameField = new TextField("Sukunimi");
    private final TextField phoneField = new TextField("Puhelin");
    private final DatePicker birthDateField = new DatePicker("Syntymäpäivä");
    private final ComboBox<User> userField = new ComboBox<>("Käyttäjä");

    private final Button saveButton = new Button("Tallenna");
    private final Button deleteButton = new Button("Poista");
    private final Button clearButton = new Button("Tyhjennä");

    private Profile selectedProfile;

    public ProfileView(ProfileRepository profileRepository, UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;

        H2 title = new H2("Profiilit");
        Paragraph infoText = new Paragraph("Valitse rivi gridistä, jos haluat muokata olemassa olevaa profiilia.");

        configureLayout();
        configureFields();
        configureButtons();
        configureGrid();

        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, deleteButton, clearButton);

        add(
                title,
                infoText,
                firstNameField,
                lastNameField,
                phoneField,
                birthDateField,
                userField,
                buttonLayout,
                grid
        );

        updateUserList();
        updateProfileList();
    }

    private void configureLayout() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "#f4f6f8");
    }

    private void configureFields() {
        firstNameField.setWidth("320px");
        lastNameField.setWidth("320px");
        phoneField.setWidth("320px");
        birthDateField.setWidth("320px");
        userField.setWidth("320px");

        firstNameField.getStyle().set("background-color", "white").set("border-radius", "8px");
        lastNameField.getStyle().set("background-color", "white").set("border-radius", "8px");
        phoneField.getStyle().set("background-color", "white").set("border-radius", "8px");
        userField.getStyle().set("background-color", "white").set("border-radius", "8px");

        userField.setItems(userRepository.findAll());
        userField.setItemLabelGenerator(User::getUsername);
    }

    private void configureButtons() {
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
        clearButton.addThemeVariants(ButtonVariant.LUMO_CONTRAST);

        saveButton.addClickListener(event -> saveProfile());
        deleteButton.addClickListener(event -> deleteProfile());
        clearButton.addClickListener(event -> clearForm());
    }

    private void configureGrid() {
        grid.addColumn(Profile::getId).setHeader("ID").setWidth("90px").setFlexGrow(0);
        grid.addColumn(Profile::getFirstName).setHeader("Etunimi").setAutoWidth(true);
        grid.addColumn(Profile::getLastName).setHeader("Sukunimi").setAutoWidth(true);
        grid.addColumn(Profile::getPhone).setHeader("Puhelin").setAutoWidth(true);
        grid.addColumn(Profile::getBirthDate).setHeader("Syntymäpäivä").setAutoWidth(true);
        grid.addColumn(profile -> profile.getUser() != null ? profile.getUser().getUsername() : "")
                .setHeader("Käyttäjä")
                .setAutoWidth(true);

        grid.setWidthFull();
        grid.setHeight("400px");
        grid.getStyle()
                .set("background-color", "white")
                .set("border-radius", "10px")
                .set("box-shadow", "0 2px 8px rgba(0,0,0,0.08)");

        grid.asSingleSelect().addValueChangeListener(event -> {
            selectedProfile = event.getValue();

            if (selectedProfile != null) {
                firstNameField.setValue(selectedProfile.getFirstName() != null ? selectedProfile.getFirstName() : "");
                lastNameField.setValue(selectedProfile.getLastName() != null ? selectedProfile.getLastName() : "");
                phoneField.setValue(selectedProfile.getPhone() != null ? selectedProfile.getPhone() : "");
                birthDateField.setValue(selectedProfile.getBirthDate());
                userField.setValue(selectedProfile.getUser());
            }
        });
    }

    private void saveProfile() {
        try {
            String firstName = firstNameField.getValue().trim();
            String lastName = lastNameField.getValue().trim();
            String phone = phoneField.getValue().trim();

            if (firstName.isEmpty()) {
                showError("Etunimi ei saa olla tyhjä");
                return;
            }

            if (userField.getValue() == null) {
                showError("Käyttäjä pitää valita");
                return;
            }

            Profile profileToSave = (selectedProfile == null) ? new Profile() : selectedProfile;

            // Jos profiili vaihdetaan toiselle käyttäjälle, katkaistaan vanha yhteys
            if (profileToSave.getUser() != null && userField.getValue() != null
                    && !profileToSave.getUser().getId().equals(userField.getValue().getId())) {
                User oldUser = profileToSave.getUser();
                oldUser.setProfile(null);
                userRepository.save(oldUser);
            }

            User selectedUser = userField.getValue();
            selectedUser.setProfile(profileToSave);

            profileToSave.setFirstName(firstName);
            profileToSave.setLastName(lastName);
            profileToSave.setPhone(phone);
            profileToSave.setBirthDate(birthDateField.getValue());
            profileToSave.setUser(selectedUser);

            Profile savedProfile = profileRepository.save(profileToSave);

            selectedUser.setProfile(savedProfile);
            userRepository.save(selectedUser);

            Notification notification = Notification.show("Profiili tallennettu");
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

            clearForm();
            updateUserList();
            updateProfileList();

        } catch (Exception e) {
            showError("Tallennus epäonnistui: " + e.getMessage());
        }
    }

    private void deleteProfile() {
        try {
            if (selectedProfile == null) {
                showError("Valitse poistettava profiili");
                return;
            }

            User user = selectedProfile.getUser();
            if (user != null) {
                user.setProfile(null);
                userRepository.save(user);
            }

            selectedProfile.setUser(null);
            profileRepository.save(selectedProfile);
            profileRepository.delete(selectedProfile);

            Notification notification = Notification.show("Profiili poistettu");
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

            clearForm();
            updateUserList();
            updateProfileList();

        } catch (Exception e) {
            showError("Poisto epäonnistui: " + e.getMessage());
        }
    }

    private void clearForm() {
        selectedProfile = null;
        firstNameField.clear();
        lastNameField.clear();
        phoneField.clear();
        birthDateField.clear();
        userField.clear();
        grid.asSingleSelect().clear();
    }

    private void updateProfileList() {
        grid.setItems(profileRepository.findAll());
    }

    private void updateUserList() {
        userField.setItems(userRepository.findAll());
    }

    private void showError(String message) {
        Notification notification = Notification.show(message);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}