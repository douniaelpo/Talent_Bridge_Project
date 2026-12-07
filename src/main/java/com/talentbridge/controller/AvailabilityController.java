package com.talentbridge.controller;


import com.talentbridge.dto.DisponibiliteRequest;
import com.talentbridge.entity.Availability;
import com.talentbridge.enums.AvailabilityOwnerType;
import com.talentbridge.service.AvailabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RequiredArgsConstructor

@RestController
@RequestMapping("/talentbridge/disponibilites")
public class AvailabilityController {
    private final AvailabilityService availabilityService;

    @PostMapping
    public Availability enregistrerDisponibilite(@RequestParam Long organisationId,
                                                 @RequestBody DisponibiliteRequest request) {
        Availability availability = new Availability();
        availability.setOrganisationId(organisationId);
        availability.setOwnerId(request.getOwnerId());
        availability.setOwnerType(request.getOwnerType());
        availability.setStartDateTime(request.getStartDateTime());
        availability.setEndDateTime(request.getEndDateTime());

        return availabilityService.enregistrerDisponibilite(availability);
    }

    @PutMapping("/{availabilityId}")
    public Availability modifierDisponibilite(@RequestParam Long organisationId, @PathVariable Long availabilityId,
                                              @RequestBody DisponibiliteRequest request) {
        Availability availability = new Availability();
        availability.setOrganisationId(organisationId);
        availability.setOwnerId(request.getOwnerId());
        availability.setOwnerType(request.getOwnerType());
        availability.setStartDateTime(request.getStartDateTime());
        availability.setEndDateTime(request.getEndDateTime());

        return availabilityService.modifierDisponibilite(availabilityId, organisationId, availability);
    }

    @DeleteMapping("/{availabilityId}")
    public void supprimerDisponibilite(@RequestParam Long organisationId, @PathVariable Long availabilityId) {
        availabilityService.supprimerDisponibilite(availabilityId, organisationId);
    }

    @GetMapping("/{availabilityId}")
    public Availability getDisponibiliteById(@RequestParam Long organisationId,
                                             @PathVariable Long availabilityId) {
        return availabilityService.getDisponibiliteById(availabilityId, organisationId);
    }

    @GetMapping
    public List<Availability> getDisponibilitesByOwner(@RequestParam Long organisationId, @RequestParam Long ownerId,
                                                       @RequestParam AvailabilityOwnerType ownerType) {
        return availabilityService.getDisponibilitesByOwner(organisationId, ownerId, ownerType);
    }



}
