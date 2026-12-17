package com.porfolio.portfolio.config;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.porfolio.portfolio.model.Utilisateur;
import com.porfolio.portfolio.repository.UtilisateurRepository;

// Crée le premier compte admin si ADMIN_EMAIL et ADMIN_PASSWORD sont définis et que l'email n'existe pas.
@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public AdminBootstrap(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder,
            @Value("${app.admin.email:}") String adminEmail, @Value("${app.admin.password:}") String adminPassword) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail.trim().toLowerCase();
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (adminEmail.isEmpty() || adminPassword.isEmpty()) {
            return;
        }
        if (adminPassword.length() < 12 || adminPassword.length() > 72) {
            log.warn("ADMIN_PASSWORD ignoré : 12 à 72 caractères requis");
            return;
        }
        if (utilisateurRepository.existsByEmail(adminEmail)) {
            return;
        }
        Utilisateur admin = new Utilisateur();
        admin.setEmail(adminEmail);
        admin.setPseudo(utilisateurRepository.existsByPseudoIgnoreCase("admin")
                ? "admin-" + UUID.randomUUID().toString().substring(0, 8)
                : "admin");
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole("ADMIN");
        utilisateurRepository.save(admin);
        log.info("Compte administrateur créé");
    }
}
