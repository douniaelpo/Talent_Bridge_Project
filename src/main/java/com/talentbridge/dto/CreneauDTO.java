package com.talentbridge.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
public class CreneauDTO {
    private LocalDate date;
    private LocalTime debut;
    private LocalTime fin;
}
