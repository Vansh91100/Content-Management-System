package com.example.cms.config;

import com.example.cms.model.AdminUser;
import com.example.cms.model.CmsPage;
import com.example.cms.repo.AdminUserRepository;
import com.example.cms.repo.CmsPageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AdminUserRepository users;
    private final CmsPageRepository pages;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;

    public DataInitializer(AdminUserRepository users, CmsPageRepository pages, PasswordEncoder encoder,
                           @Value("${cms.admin.username}") String username,
                           @Value("${cms.admin.password}") String password) {
        this.users = users;
        this.pages = pages;
        this.encoder = encoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (users.count() == 0) {
            AdminUser u = new AdminUser();
            u.setUsername(username);
            u.setPasswordHash(encoder.encode(password));
            users.save(u);
            log.warn("Created initial admin user '{}'. Change CMS_ADMIN_PASSWORD before any real deployment.", username);
        }
        if (pages.count() == 0) {
            CmsPage p = new CmsPage();
            p.setTitle("Welcome");
            p.setSlug("welcome");
            p.setStatus(CmsPage.Status.PUBLISHED);
            p.setContent("<p>This page was created by the CMS. Sign in at <a href=\"/admin\">/admin</a> to edit it.</p>");
            pages.save(p);
        }
    }
}
