package com.talentbridge.dto;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class EducationRequest {
    private String etablissement;
    private String diplome;
    private String domaineEtudes;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String description;
}
