package com.vaadin.starter.skeleton.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("login")
@PageTitle("Login — Access Certifications")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm loginForm;

    public LoginView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        Div hintBox = new Div();
        hintBox.getStyle()
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("padding", "var(--lumo-space-m)")
                .set("margin-bottom", "var(--lumo-space-m)")
                .set("max-width", "500px")
                .set("width", "100%");

        H2 hintTitle = new H2("Test Credentials");
        hintTitle.getStyle()
                .set("font-size", "var(--lumo-font-size-m)")
                .set("margin", "0 0 var(--lumo-space-xs)");

        Paragraph adminHint = new Paragraph();
        adminHint.add(new Span("admin / admin"));
        adminHint.add(" — full access (Admin + User + role-based views)");
        adminHint.getStyle().set("margin", "var(--lumo-space-xs) 0");

        Paragraph userHint = new Paragraph();
        userHint.add(new Span("user / user"));
        userHint.add(" — read-only access (User + role-based views)");
        userHint.getStyle().set("margin", "var(--lumo-space-xs) 0 0");

        Paragraph unauthorizedHint = new Paragraph();
        unauthorizedHint.add(new Span("unauthorized / unauthorized"));
        unauthorizedHint.add(" — no access (role-based view only)");
        unauthorizedHint.getStyle().set("margin", "var(--lumo-space-xs) 0 0");

        hintBox.add(hintTitle, adminHint, userHint, unauthorizedHint);

        loginForm = new LoginForm();
        loginForm.setAction("login");

        add(hintBox, loginForm);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            loginForm.setError(true);
        }
    }
}
