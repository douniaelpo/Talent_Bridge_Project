package com.talentbridge.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class InscriptionDTO {
    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    private String prenom;

    @NotBlank
    private String nom;

    @NotBlank
    private String codeOrganisation;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getCodeOrganisation() { return codeOrganisation; }
    public void setCodeOrganisation(String codeOrganisation) { this.codeOrganisation = codeOrganisation; }
}
