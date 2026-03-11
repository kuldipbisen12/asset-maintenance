package com.example.maintenance.service;

import com.example.maintenance.domain.*;
import com.example.maintenance.repo.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Profile("!prod")
public class DataInitializer implements CommandLineRunner {
	private final AppUserRepository users = null;
	private final PasswordEncoder encoder = null;

	@Override
	public void run(String... args) {
		if (users.count() > 0)
			return;
		users.save(AppUser.builder().username("manager").password(encoder.encode("pass")).role(Role.MANAGER)
				.department("Ops").build());
		users.save(AppUser.builder().username("tech").password(encoder.encode("pass")).role(Role.TECHNICIAN)
				.department("Ops").build());
		users.save(AppUser.builder().username("user").password(encoder.encode("pass")).role(Role.USER).department("MFG")
				.build());
	}
}
