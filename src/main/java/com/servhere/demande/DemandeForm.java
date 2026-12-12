package com.servhere.demande;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class DemandeForm {

    @NotBlank(message = "Décrivez votre besoin")
    @Size(max = 2000, message = "Le besoin ne doit pas dépasser 2000 caractères")
    private String besoin;
}
