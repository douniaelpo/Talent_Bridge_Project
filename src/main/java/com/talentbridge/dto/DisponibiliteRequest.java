package com.talentbridge.dto;


import com.talentbridge.enums.AvailabilityOwnerType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DisponibiliteRequest {
    private Long ownerId;
    private AvailabilityOwnerType ownerType;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
}
