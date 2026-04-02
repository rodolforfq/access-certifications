package com.vaadin.starter.skeleton;

import com.fasterxml.jackson.core.StreamReadConstraints;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.server.PWA;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
@PWA(name = "Access Certifications Workflows", shortName = "Access Certifications")
@Theme("my-theme")
@Push
public class Application extends SpringBootServletInitializer implements AppShellConfigurator {

    public static void main(String[] args) {
        configureJackson();
        SpringApplication.run(Application.class, args);
    }

    /**
     * Override the default Jackson configuration to allow reading large files.
     */
    private static void configureJackson() {
        StreamReadConstraints.overrideDefaultStreamReadConstraints(
                StreamReadConstraints.builder()
                        .maxStringLength(Integer.MAX_VALUE)
                        .build());
    }

}
