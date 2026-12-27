package com.talentbridge.dto;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DisponibiliteRequest {
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
}
