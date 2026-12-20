package com.careflow.auth.bootstrap;

import com.careflow.auth.domain.entity.Role;
import com.careflow.auth.domain.entity.User;
import com.careflow.auth.domain.repository.RoleRepository;
import com.careflow.auth.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${careflow.auth.bootstrap-admin-username:admin}")
    private String adminUsername;
    @Value("${careflow.auth.bootstrap-admin-password:Admin@123}")
    private String adminPassword;
    @Value("${careflow.auth.bootstrap-admin-fullname:System Administrator}")
    private String adminFullName;
    @Value("${careflow.auth.bootstrap-admin-email:admin@careflow.local}")
    private String adminEmail;

    public DataInitializer(UserRepository userRepo, RoleRepository roleRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepo.findByUsername(adminUsername).isPresent()) {
            log.info("Bootstrap admin user '{}' already exists â€” skipping seeding", adminUsername);
            return;
        }
        Role adminRole = roleRepo.findByRoleCode("ADMIN")
                .orElseThrow(() -> new IllegalStateException("ADMIN role missing â€” check V18 seed"));

        User admin = new User();
        admin.setUsername(adminUsername);
        admin.setFullName(adminFullName);
        admin.setEmail(adminEmail);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setStatus("ACTIVE");
        admin.setMustChangePassword(true);
        admin.getRoles().add(adminRole);
        userRepo.save(admin);

        log.warn("Bootstrap admin user created â€” username={} â€” please change password after first login", adminUsername);
    }
}