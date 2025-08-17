package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.demo.exception.GlobalExceptionHandler;
import com.example.demo.security.CustomUserDetailsService;
import com.example.demo.security.JwtAuthEntryPoint;
import com.example.demo.security.JwtFilter;

@Configuration
public class SecurityConfig {

	@Autowired
	private JwtFilter jwtfiler;

	@Autowired
	private CustomUserDetailsService userDetailsService;

	@Autowired
	private JwtAuthEntryPoint jwtAuthEntryPoint;

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

		return http.csrf().disable().authorizeHttpRequests(auth -> auth

				.requestMatchers("/auth/**", "/user/register", "/user").permitAll().requestMatchers("/admin/**")
				.hasRole("ADMIN").requestMatchers("/manager/**").hasAnyRole("MANAGER", "ADMIN")

				.requestMatchers("/user/**", "/user/all").hasAnyRole("USER", "MANAGER", "ADMIN", "SUPERUSER")
				.anyRequest().authenticated())
				.exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthEntryPoint))
				 .exceptionHandling(ex -> ex
		                    // 👇 Add this to let your @RestControllerAdvice handle non-auth exceptions
		                    .accessDeniedHandler((request, response, accessDeniedException) -> {
		                        throw accessDeniedException; // will go to @ControllerAdvice
		                    }))
				.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.addFilterBefore(jwtfiler, UsernamePasswordAuthenticationFilter.class).build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}
}
