package com.example.maintenance.config;

import com.example.maintenance.repo.AppUserRepository;
import org.springframework.context.annotation.*;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	UserDetailsService userDetailsService(AppUserRepository users) {
		return username -> users.findByUsername(username).map(
				u -> User.withUsername(u.getUsername()).password(u.getPassword()).roles(u.getRole().name()).build())
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
	}

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable())
				.authorizeHttpRequests(auth -> auth.requestMatchers("/actuator/**", "/h2-console/**", "/v3/api-docs/**",
						"/swagger-ui.html", "/swagger-ui/**").permitAll().anyRequest().authenticated())
				.httpBasic(Customizer.withDefaults());
		http.headers(h -> h.frameOptions(f -> f.disable()));
		return http.build();
	}
}
