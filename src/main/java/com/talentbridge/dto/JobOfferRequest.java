package com.talentbridge.dto;

import com.talentbridge.enums.ContractType;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobOfferRequest {

    @NotBlank
    private String title;

    private String description;

    private String missions;

    @Min(0)
    private Integer minExperienceYears;

    @NotBlank
    private String location;

    @NotNull
    private ContractType contractType;

}

// defines the strucutre of the upcoming data
//Because the frontend should only send information it is allowed to modify.
//
//For example, the frontend should not choose the database ID, version number or organization ID.