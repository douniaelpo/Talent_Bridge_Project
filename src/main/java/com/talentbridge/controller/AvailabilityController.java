package com.talentbridge.controller;


import com.talentbridge.dto.DisponibiliteRequest;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Availability;
import com.talentbridge.enums.AvailabilityOwnerType;
import com.talentbridge.service.AvailabilityService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.talentbridge.service.UtilisateurConnecte.*;


@RequiredArgsConstructor

@RestController
@RequestMapping("/talentbridge/disponibilites")
public class AvailabilityController {
    private final AvailabilityService availabilityService;
    private final UtilisateurConnecte utilisateurConnecte;

    @PostMapping
    public Availability enregistrerDisponibilite(@RequestBody DisponibiliteRequest request) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(CANDIDAT, EVALUATEUR);
        return availabilityService.enregistrerDisponibilite(creerDisponibilite(appartenance, request));
    }

    @PutMapping("/{availabilityId}")
    public Availability modifierDisponibilite(@PathVariable Long availabilityId,
                                              @RequestBody DisponibiliteRequest request) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(CANDIDAT, EVALUATEUR);
        return availabilityService.modifierDisponibilite(availabilityId, appartenance.getOrganisation().getId(),
                creerDisponibilite(appartenance, request));
    }

    @DeleteMapping("/{availabilityId}")
    public void supprimerDisponibilite(@PathVariable Long availabilityId) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(CANDIDAT, EVALUATEUR);
        availabilityService.supprimerDisponibilite(availabilityId, appartenance.getOrganisation().getId(),
                appartenance.getUtilisateur());
    }

    @GetMapping("/{availabilityId}")
    public Availability getDisponibiliteById(@PathVariable Long availabilityId) {
        Long organisationId = utilisateurConnecte.getAppartenance(CANDIDAT, EVALUATEUR, RECRUTEUR, MANAGER)
                .getOrganisation().getId();
        return availabilityService.getDisponibiliteById(availabilityId, organisationId);
    }

    @GetMapping("/mes-disponibilites")
    public List<Availability> getMesDisponibilites() {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(CANDIDAT, EVALUATEUR);
        return availabilityService.getDisponibilitesByOwner(appartenance.getOrganisation().getId(),
                appartenance.getUtilisateur().getId(), getOwnerType(appartenance));
    }

    @GetMapping
    public List<Availability> getDisponibilitesByOwner(@RequestParam Long ownerId,
                                                       @RequestParam AvailabilityOwnerType ownerType) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUTEUR, MANAGER).getOrganisation().getId();
        return availabilityService.getDisponibilitesByOwner(organisationId, ownerId, ownerType);
    }

    private Availability creerDisponibilite(Appartenance appartenance, DisponibiliteRequest request) {
        Availability availability = new Availability();
        availability.setOrganisation(appartenance.getOrganisation());
        availability.setOwner(appartenance.getUtilisateur());
        availability.setOwnerType(getOwnerType(appartenance));
        availability.setStartDateTime(request.getStartDateTime());
        availability.setEndDateTime(request.getEndDateTime());

        return availability;
    }

    private AvailabilityOwnerType getOwnerType(Appartenance appartenance) {
        if (appartenance.getRole().getNomRole().equals(CANDIDAT)) {
            return AvailabilityOwnerType.CANDIDAT;
        }
        return AvailabilityOwnerType.EVALUATEUR;
    }



}
