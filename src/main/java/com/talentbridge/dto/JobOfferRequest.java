package com.talentbridge.dto;

import jakarta.validation.constraints.Size;
import com.talentbridge.enums.ContractType;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobOfferRequest {

    @NotBlank
    @Size(max = 255)
    private String title;

    @Size(max = 3000)
    private String description;

    @Size(max = 3000)
    private String missions;

    @Min(0)
    private Integer minExperienceYears;

    @NotBlank
    @Size(max = 255)
    private String location;

    @NotNull
    private ContractType contractType;

    private Long criteriaVersionId;

}
