package com.porfolio.portfolio.dto;

import com.porfolio.portfolio.model.Utilisateur;

public record UserResponse(Long idUser, String pseudo, String email, String firstName, String lastname, String role) {

    public static UserResponse from(Utilisateur u) {
        return new UserResponse(u.getIdUser(), u.getPseudo(), u.getEmail(), u.getFirstName(), u.getLastname(),
                u.getRole());
    }
}
