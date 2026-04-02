package com.vaadin.starter.skeleton.security;

import com.vaadin.flow.spring.security.VaadinWebSecurity;
import com.vaadin.starter.skeleton.view.LoginView;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
@EnableWebSecurity
@Configuration
@SuppressWarnings("removal")
public class SecurityConfig extends VaadinWebSecurity {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        // Allow GET /logout so the UI can navigate there for logout
        http.logout(logout -> logout
                .logoutRequestMatcher(request -> "/logout".equals(request.getRequestURI()))
                .logoutSuccessUrl("/login")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
        );

        super.configure(http);
        setLoginView(http, LoginView.class);

        // Default landing page for users with no saved request
        http.formLogin(form -> form.defaultSuccessUrl("/", false));
    }

    @Bean
    public UserDetailsService userDetailsService() {
        var user = User.withUsername("user")
                .password("{noop}user")
                .roles("USER")
                .build();

        var admin = User.withUsername("admin")
                .password("{noop}admin")
                .roles("ADMIN", "USER")
                .build();

        var unauthorized = User.withUsername("unauthorized")
                .password("{noop}unauthorized")
                .build();

        return new InMemoryUserDetailsManager(user, admin, unauthorized);
    }
}
