package org.paymentflow.paymentflow.config;

import org.paymentflow.paymentflow.model.AuthProvider;
import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.model.UserRole;
import org.paymentflow.paymentflow.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class SecurityConfig {
    private final UserRepository userRepository;

    public SecurityConfig(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            ClientRegistrationRepository clientRegistrationRepository,
            OAuth2AuthorizedClientService authorizedClientService,
            AuthenticationProvider authenticationProvider) throws Exception {

        DefaultOAuth2AuthorizationRequestResolver resolver =
                new DefaultOAuth2AuthorizationRequestResolver(clientRegistrationRepository, "/oauth2/authorization");
        resolver.setAuthorizationRequestCustomizer(customizer -> {
            Object registrationId = customizer.build().getAttribute("registration_id");
            if ("google".equals(registrationId)) {
                customizer.additionalParameters(params -> params.put("prompt", "select_account"));
            }
        });

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/user/admin/**").hasRole("ADMIN") //Temporary
                        .requestMatchers(
                                "/",
                                "/login",
                                "/register",
                                "/css/**",
                                "/favicon.ico",
                                "/error",
                                "/api/payment-request/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                ).csrf(csrf -> csrf
                        .ignoringRequestMatchers("/api/**")
                )
                .oauth2Login(oauth -> oauth
                                .loginPage("/login")
                                .authorizationEndpoint(authEndpoint -> authEndpoint
                                        .authorizationRequestResolver(resolver)
                                )
                                .successHandler((request, response, authentication) -> {
                                    OAuth2AuthenticationToken authToken = (OAuth2AuthenticationToken) authentication;
                                    String provider = authToken.getAuthorizedClientRegistrationId(); // "google" o "github"
                                    OAuth2User oauthUser = authToken.getPrincipal();

                                    String name = null;
                                    String lastName = null;
                                    String email = oauthUser.getAttribute("email");
                                    if ("google".equals(provider)) {
                                        name = oauthUser.getAttribute("given_name");
                                        lastName = oauthUser.getAttribute("family_name");
                                    } else if ("github".equals(provider)) {
                                        String fullName = oauthUser.getAttribute("name");
                                        if (fullName != null && fullName.contains(" ")) {
                                            String[] parts = fullName.split(" ", 2);
                                            name = parts[0];
                                            lastName = parts[1];
                                        } else {
                                            name = fullName != null ? fullName : oauthUser.getAttribute("login");
                                        }


                                        if (email == null) {
                                            OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient(
                                                    provider, authToken.getName());
                                            String accessToken = client.getAccessToken().getTokenValue();

                                            List<Map<String, Object>> emails = RestClient.builder()
                                                    .baseUrl("https://api." + "github.com")
                                                    .build()
                                                    .get()
                                                    .uri("/user/emails")
                                                    .header("Authorization", "Bearer " + accessToken)
                                                    .header("Accept", "application/vnd.github+json")
                                                    .retrieve()
                                                    .body(new ParameterizedTypeReference<>() {
                                                    });

                                            if (emails != null) {
                                                email = emails.stream()
                                                        .filter(e -> Boolean.TRUE.equals(e.get("primary")))
                                                        .map(e -> (String) e.get("email"))
                                                        .findFirst()
                                                        .orElse(null);
                                            }
                                        }
                                    }
                                    if (lastName == null || lastName.isBlank()) {
                                        lastName = "-";
                                    }

                                    if (email == null || email.isBlank()) {
                                        throw new IllegalStateException(" Not possible to retrieve email");
                                    }
                                    User user = userRepository.findByEmail(email).orElse(null);
                                    provider = authToken.getAuthorizedClientRegistrationId().toUpperCase();

                                    if (user == null) {
                                        user = userRepository.save(new User(name, lastName, email, UserRole.USER, AuthProvider.valueOf(provider)));
                                    } else {
                                        user.setName(name);
                                        user.setLastName(lastName);
                                        user.setEmail(email);
                                        user.setAuthProvider(AuthProvider.valueOf(provider));
                                        user = userRepository.save(user);
                                    }

                                    List<GrantedAuthority> updatedAuthorities =
                                            new ArrayList<>(authToken.getAuthorities());

                                    updatedAuthorities.add(
                                            new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
                                    );

                                    Map<String, Object> updatedAttributes =
                                            new HashMap<>(oauthUser.getAttributes());

                                    updatedAttributes.put("email", email);

                                    OAuth2User updatedPrincipal = new DefaultOAuth2User(
                                            updatedAuthorities,
                                            updatedAttributes,
                                            "email"
                                    );

                                    OAuth2AuthenticationToken newAuth = new OAuth2AuthenticationToken(
                                            updatedPrincipal,
                                            updatedAuthorities,
                                            authToken.getAuthorizedClientRegistrationId()
                                    );

                                    SecurityContextHolder.getContext().setAuthentication(newAuth);

                                    if (user.getRole() == UserRole.ADMIN) {
                                        response.sendRedirect("/dashboard");
                                    } else {
                                        response.sendRedirect("/user");
                                    }
                                })
                                .permitAll()
                )

                .authenticationProvider(authenticationProvider)
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler((request, response, authentication) -> {

                            boolean isAdmin = authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

                            if (isAdmin) {
                                response.sendRedirect("/dashboard");
                            } else {
                                response.sendRedirect("/user/dashboard");
                            }
                        })
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }
}
