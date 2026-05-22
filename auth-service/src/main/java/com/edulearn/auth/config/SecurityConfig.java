package com.edulearn.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import com.edulearn.auth.security.CustomOAuth2UserService;
import com.edulearn.auth.security.OAuth2LoginSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import java.util.function.Consumer;

import org.springframework.security.config.Customizer;

/**
 * Security configuration for auth-service.
 *
 * JWT validation happens at the API Gateway layer.
 * This service itself is internal — it just exposes REST endpoints.
 * All endpoints are permitted here; access control is enforced
 * at the gateway via JwtAuthenticationFilter.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	private final CustomOAuth2UserService customOAuth2UserService;
	private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;
	private final ClientRegistrationRepository clientRegistrationRepository;

	public SecurityConfig(CustomOAuth2UserService customOAuth2UserService, 
						  OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler,
						  ClientRegistrationRepository clientRegistrationRepository) {
		this.customOAuth2UserService = customOAuth2UserService;
		this.oAuth2LoginSuccessHandler = oAuth2LoginSuccessHandler;
		this.clientRegistrationRepository = clientRegistrationRepository;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.csrf(csrf -> csrf.disable())
			.cors(Customizer.withDefaults())
			.httpBasic(basic -> basic.disable())
			.formLogin(form -> form
				// Use the React frontend login page — removes the Spring-generated login page
				// that was intercepting POST requests to /forgot-password, /reset-password etc.
				// OAuth2 state-saving is still intact because formLogin is not fully disabled.
				.loginPage("http://localhost:3000/login")
				.permitAll()
			)
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/api/v1/auth/**", "/oauth2/**", "/login/oauth2/**", "/v3/api-docs", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
				.anyRequest().permitAll()
			)
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
			.oauth2Login(oauth2 -> oauth2
				.userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
				.successHandler(oAuth2LoginSuccessHandler)
			);
		return http.build();
	}

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}