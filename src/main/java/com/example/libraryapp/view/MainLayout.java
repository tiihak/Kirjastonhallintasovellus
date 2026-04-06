package com.example.libraryapp.view;

import com.example.libraryapp.entity.User;
import com.example.libraryapp.repository.UserRepository;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

public class MainLayout extends AppLayout {

    private final AuthenticationContext authenticationContext;
    private final UserRepository userRepository;

    public MainLayout(AuthenticationContext authenticationContext, UserRepository userRepository) {
        this.authenticationContext = authenticationContext;
        this.userRepository = userRepository;

        createHeader();
        createDrawer();
        createFooter();
    }

    private void createHeader() {
        DrawerToggle toggle = new DrawerToggle();
        H3 title = new H3("Kirjastonhallintasovellus");

        Button logoutButton = new Button("Kirjaudu ulos", event -> {
            authenticationContext.logout();
            UI.getCurrent().navigate("login");
        });

        HorizontalLayout headerContent = new HorizontalLayout(toggle, title, logoutButton);
        headerContent.setWidthFull();
        headerContent.expand(title);
        headerContent.setAlignItems(HorizontalLayout.Alignment.CENTER);

        Header header = new Header(headerContent);
        header.getStyle()
                .set("padding", "1rem")
                .set("background-color", "#1f3b63")
                .set("color", "white");

        addToNavbar(header);
    }

    private void createDrawer() {
        RouterLink homeLink = new RouterLink("Etusivu", HomeView.class);
        RouterLink categoryLink = new RouterLink("Kategoriat", CategoryView.class);
        RouterLink bookLink = new RouterLink("Kirjat", BookView.class);
        RouterLink profileLink = new RouterLink("Profiilit", ProfileView.class);

        VerticalLayout menu = new VerticalLayout();
        menu.add(homeLink, categoryLink, bookLink, profileLink);

        if (isAdmin()) {
            RouterLink userLink = new RouterLink("Käyttäjät", UserView.class);
            menu.add(userLink);
        }

        menu.setPadding(true);
        menu.setSpacing(true);

        menu.getStyle()
                .set("background-color", "#f8f9fa")
                .set("height", "100%");

        addToDrawer(new Scroller(menu));
    }

    private boolean isAdmin() {
        Optional<UserDetails> userDetailsOptional = authenticationContext.getAuthenticatedUser(UserDetails.class);

        if (userDetailsOptional.isEmpty()) {
            return false;
        }

        String username = userDetailsOptional.get().getUsername();
        Optional<User> userOptional = userRepository.findByUsername(username);

        return userOptional.map(user -> user.getRole() != null && user.getRole().name().equals("ADMIN"))
                .orElse(false);
    }

    private void createFooter() {
        Footer footer = new Footer();
        footer.add(new Span("Tekijä: [oma nimi tähän] © 2026"));

        footer.getStyle()
                .set("padding", "1rem")
                .set("background-color", "#e9ecef")
                .set("font-size", "0.9rem");

        addToDrawer(footer);
    }
}