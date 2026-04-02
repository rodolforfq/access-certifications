package com.vaadin.starter.skeleton.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class MainLayout extends AppLayout {

    public MainLayout() {
        setPrimarySection(Section.DRAWER);
        addDrawerContent();
        addHeaderContent();
    }

    private void addHeaderContent() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Navigation menu");

        H1 viewTitle = new H1("Access Certifications");
        viewTitle.getStyle()
                .set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");

        addToNavbar(true, toggle, viewTitle);
    }

    private void addDrawerContent() {
        Span appName = new Span("Access Certifications");
        appName.getStyle()
                .set("font-weight", "600")
                .set("font-size", "var(--lumo-font-size-l)");

        Header header = new Header(appName);
        header.getStyle().set("padding", "var(--lumo-space-m)");

        SideNav nav = buildNav();
        Scroller scroller = new Scroller(nav);

        Footer footer = buildFooter();

        addToDrawer(header, scroller, footer);
    }

    private SideNav buildNav() {
        SideNav nav = new SideNav();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isUser = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));

        if (isAdmin) {
            nav.addItem(new SideNavItem("Admin", AccessCertificationsAdminView.class));
        }

        if (isUser) {
            nav.addItem(new SideNavItem("User", AccessCertificationsUserView.class));
        }

        nav.addItem(new SideNavItem("Role-based", AccessCertificationsRoleBasedView.class));

        return nav;
    }

    private Footer buildFooter() {
        Footer footer = new Footer();
        footer.getStyle()
                .set("padding", "var(--lumo-space-m)")
                .set("border-top", "1px solid var(--lumo-contrast-10pct)");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : "";

        Avatar avatar = new Avatar(username);
        avatar.setThemeName("xsmall");

        Span usernameSpan = new Span(username);
        usernameSpan.getStyle().set("font-size", "var(--lumo-font-size-s)");

        Button logoutBtn = new Button("Log out", e ->
                getUI().ifPresent(ui -> ui.getPage().setLocation("/logout")));
        logoutBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);

        HorizontalLayout userRow = new HorizontalLayout(avatar, usernameSpan, logoutBtn);
        userRow.setAlignItems(FlexComponent.Alignment.CENTER);
        userRow.setSpacing(true);
        userRow.setWidthFull();
        userRow.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        footer.add(userRow);
        return footer;
    }
}
