package org.paymentflow.paymentflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   ClientRegistrationRepository clientRegistrationRepository,
                                                   OAuth2AuthorizedClientService authorizedClientService) throws Exception {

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
                        .requestMatchers(
                                "/",
                                "/login",
                                "/css/**",
                                "/favicon.ico",
                                "/error"
                        ).permitAll()
                        .anyRequest().authenticated()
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

                            String nome = null;
                            String cognome = null;
                            String email = oauthUser.getAttribute("email");

                            if ("google".equals(provider)) {
                                nome = oauthUser.getAttribute("given_name");
                                cognome = oauthUser.getAttribute("family_name");
                            } else if ("github".equals(provider)) {
                                String fullName = oauthUser.getAttribute("name");
                                if (fullName != null && fullName.contains(" ")) {
                                    String[] parts = fullName.split(" ", 2);
                                    nome = parts[0];
                                    cognome = parts[1];
                                } else {
                                    nome = fullName != null ? fullName : oauthUser.getAttribute("login");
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
                                            .body(new ParameterizedTypeReference<>() {});

                                    if (emails != null) {
                                        email = emails.stream()
                                                .filter(e -> Boolean.TRUE.equals(e.get("primary")))
                                                .map(e -> (String) e.get("email"))
                                                .findFirst()
                                                .orElse(null);
                                    }
                                }
                            }

                            System.out.println("Provider: " + provider + " | Name: " + nome + " | Last name: " + cognome + " | Email: " + email);

                            response.sendRedirect("/logged");
                        })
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
}
