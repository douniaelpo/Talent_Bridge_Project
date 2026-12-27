package com.talentbridge.dto;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ExperienceRequest {
    private String entreprise;
    private String poste;
    private String description;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private boolean posteActuel;
}
