package com.example.libraryapp.view;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@PermitAll
@Route(value = "", layout = MainLayout.class)
public class HomeView extends VerticalLayout {

    public HomeView() {
        H1 title = new H1(getTranslation("home.title"));
        Paragraph text1 = new Paragraph(getTranslation("home.text1"));
        Paragraph text2 = new Paragraph(getTranslation("home.text2"));
        Paragraph text3 = new Paragraph(getTranslation("home.text3"));

        setSpacing(true);
        setPadding(true);
        setSizeFull();

        getStyle()
                .set("background-color", "#f4f6f8");

        title.getStyle()
                .set("color", "#1f3b63");

        add(title, text1, text2, text3);
    }
}