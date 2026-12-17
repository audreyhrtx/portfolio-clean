package com.porfolio.portfolio.control;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.porfolio.portfolio.dto.RoleUpdateRequest;
import com.porfolio.portfolio.dto.UserResponse;
import com.porfolio.portfolio.model.Utilisateur;
import com.porfolio.portfolio.repository.UtilisateurRepository;

import jakarta.validation.Valid;

// Réservé aux administrateurs (voir SecurityConfig). Aucun mot de passe n'est exposé.
@RestController
@RequestMapping("/users")
public class UtilisateurControl {

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurControl(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping("")
    public List<UserResponse> getAll() {
        return ((List<Utilisateur>) utilisateurRepository.findAll()).stream().map(UserResponse::from).toList();
    }

    @GetMapping("/pseudo/{pseudo}")
    public UserResponse getByPseudo(@PathVariable String pseudo) {
        return utilisateurRepository.findByPseudo(pseudo).map(UserResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
    }

    @PutMapping("/{id}/role")
    public UserResponse updateRole(@PathVariable Long id, @Valid @RequestBody RoleUpdateRequest request) {
        Utilisateur user = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        user.setRole(request.role());
        return UserResponse.from(utilisateurRepository.save(user));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication authentication) {
        Utilisateur user = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        if (user.getEmail() != null && user.getEmail().equalsIgnoreCase(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible de supprimer son propre compte");
        }
        utilisateurRepository.delete(user);
    }
}
