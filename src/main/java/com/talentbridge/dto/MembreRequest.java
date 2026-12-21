package com.talentbridge.dto;


import com.talentbridge.enums.RoleType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MembreRequest {
    private String email;
    private String prenom;
    private String nom;
    private String password;
    private RoleType role;
}
