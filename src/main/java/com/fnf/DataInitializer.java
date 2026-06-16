package com.fnf;

import com.fnf.entity.auth.Role;
import com.fnf.entity.auth.User;
import com.fnf.enums.RoleType;
import com.fnf.repository.auth.RoleRepository;
import com.fnf.repository.auth.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        seedRoles();
        seedAdmin();
    }

    private void seedRoles() {
        if (!roleRepository.existsByName(RoleType.ADMIN)) {
            Role role = new Role();
            role.setName(RoleType.ADMIN);
            roleRepository.save(role);
        }
        if (!roleRepository.existsByName(RoleType.CUSTOMER)) {
            Role role = new Role();
            role.setName(RoleType.CUSTOMER);
            roleRepository.save(role);
        }
    }

    private void seedAdmin() {
        if (userRepository.existsByEmail("admin@fnf.com")) {
            return;
        }

        Role adminRole = roleRepository.findByName(RoleType.ADMIN).orElseThrow();

        User admin = User.builder()
                .firstName("Super")
                .lastName("Admin")
                .email("admin@fnf.com")
                .mobileNumber("9999999999")
                .password(passwordEncoder.encode("Admin@123"))
                .role(adminRole)
                .build();

        userRepository.save(admin);
    }
}
