package com.megamart.springboot.config;

import com.megamart.springboot.entity.User;
import com.megamart.springboot.service.UserService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class SecurityConfig {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public SecurityConfig(
            UserService userService,
            PasswordEncoder passwordEncoder) {

        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }


    @Bean
    public AuthenticationProvider authenticationProvider() {

        return new AuthenticationProvider() {

            @Override
            public Authentication authenticate(
                    Authentication authentication)
                    throws AuthenticationException {

                String email =
                        authentication.getName();

                String password =
                        authentication.getCredentials()
                                .toString();


                // Find user
                User user =
                        userService.findByEmail(email);


                // User does not exist
                if (user == null) {

                    throw new BadCredentialsException(
                            "Invalid email or password"
                    );
                }


                // CHECK ACCOUNT LOCK
                if (user.isAccountLocked()) {

                    throw new BadCredentialsException(
                            "This email is locked. Please use another email address and phone number."
                    );
                }


                // CHECK PASSWORD
                if (!passwordEncoder.matches(
                        password,
                        user.getPassword())) {

                    int attempts =
                            user.getFailedAttempts() + 1;

                    user.setFailedAttempts(attempts);


                    // Lock after 3 failed attempts
                    if (attempts >= 3) {

                        user.setAccountLocked(true);
                    }


                    userService.saveUser(user);


                    throw new BadCredentialsException(
                            "Invalid email or password"
                    );
                }


                // Successful login
                user.setFailedAttempts(0);

                userService.saveUser(user);


                return new UsernamePasswordAuthenticationToken(
                        user.getEmail(),
                        null,
                        List.of(
                                new SimpleGrantedAuthority(
                                        "ROLE_" +
                                        user.getRole().name()
                                )
                        )
                );
            }


            @Override
            public boolean supports(
                    Class<?> authentication) {

                return UsernamePasswordAuthenticationToken.class
                        .isAssignableFrom(authentication);
            }
        };
    }


    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http)
            throws Exception {

        http

            .authenticationProvider(authenticationProvider())

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                        "/",
                        "/home",
                        "/login",
                        "/register",
                        "/verify-otp",
                        "/forgot-password",
                        "/verify-reset-otp",
                        "/reset-password",
                        "/products",
                        "/product-location",
                        "/error",
                        "/css/**",
                        "/js/**",
                        
                        "/uploads/**"
                ).permitAll()

                .requestMatchers("/admin/**")
                .hasRole("ADMIN")

                .requestMatchers("/user/**")
                .hasRole("USER")

                .anyRequest()
                .authenticated()
            )


            .formLogin(login -> login

                .loginPage("/login")

                .usernameParameter("email")

                .passwordParameter("password")

                .successHandler(
                    (request, response, authentication) -> {

                        boolean isAdmin =
                                authentication
                                    .getAuthorities()
                                    .stream()
                                    .anyMatch(
                                        authority ->
                                            authority
                                                .getAuthority()
                                                .equals("ROLE_ADMIN")
                                    );


                        if (isAdmin) {

                            response.sendRedirect(
                                    "/admin/dashboard"
                            );

                        } else {

                            response.sendRedirect(
                                    "/home"
                            );
                        }
                    }
                )

                .permitAll()
            )


            .logout(logout -> logout

                .logoutSuccessUrl("/login")

                .permitAll()
            );


        return http.build();
    }
}