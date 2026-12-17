package com.porfolio.portfolio.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.porfolio.portfolio.model.Utilisateur;
import com.porfolio.portfolio.repository.UtilisateurRepository;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public AppUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur u = utilisateurRepository.findByEmail(email.trim().toLowerCase())
                .filter(user -> user.getPassword() != null)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));
        String role = u.getRole() == null ? "USER" : u.getRole().trim().toUpperCase();
        return User.withUsername(u.getEmail()).password(u.getPassword()).roles(role).build();
    }
}
