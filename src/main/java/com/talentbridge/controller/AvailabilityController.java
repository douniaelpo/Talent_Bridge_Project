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

import static com.talentbridge.enums.RoleType.*;


@RequiredArgsConstructor

@RestController
@RequestMapping("/talentbridge/disponibilites")
public class AvailabilityController {
    private final AvailabilityService availabilityService;
    private final UtilisateurConnecte utilisateurConnecte;

    @PostMapping
    public Availability enregistrerDisponibilite(@RequestBody DisponibiliteRequest request) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(CANDIDATE, EVALUATOR);
        return availabilityService.enregistrerDisponibilite(creerDisponibilite(appartenance, request));
    }

    @PutMapping("/{availabilityId}")
    public Availability modifierDisponibilite(@PathVariable Long availabilityId,
                                              @RequestBody DisponibiliteRequest request) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(CANDIDATE, EVALUATOR);
        return availabilityService.modifierDisponibilite(availabilityId, creerDisponibilite(appartenance, request));
    }

    @DeleteMapping("/{availabilityId}")
    public void supprimerDisponibilite(@PathVariable Long availabilityId) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(CANDIDATE, EVALUATOR);
        availabilityService.supprimerDisponibilite(availabilityId, appartenance.getUtilisateur());
    }

    @GetMapping("/{availabilityId}")
    public Availability getDisponibiliteById(@PathVariable Long availabilityId) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(CANDIDATE, EVALUATOR);
        return availabilityService.getMaDisponibilite(availabilityId, appartenance.getUtilisateur());
    }

    @GetMapping("/mes-disponibilites")
    public List<Availability> getMesDisponibilites() {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(CANDIDATE, EVALUATOR);
        return availabilityService.getDisponibilitesByOwner(appartenance.getUtilisateur().getId(), getOwnerType(appartenance));
    }

    @GetMapping
    public List<Availability> getDisponibilitesByOwner(@RequestParam Long ownerId,
                                                       @RequestParam AvailabilityOwnerType ownerType) {
        utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);
        return availabilityService.getDisponibilitesByOwner(ownerId, ownerType);
    }

    private Availability creerDisponibilite(Appartenance appartenance, DisponibiliteRequest request) {
        Availability availability = new Availability();
        availability.setOwner(appartenance.getUtilisateur());
        availability.setOwnerType(getOwnerType(appartenance));
        availability.setStartDateTime(request.getStartDateTime());
        availability.setEndDateTime(request.getEndDateTime());

        return availability;
    }

    private AvailabilityOwnerType getOwnerType(Appartenance appartenance) {
        if (appartenance.getRole() == CANDIDATE) {
            return AvailabilityOwnerType.CANDIDAT;
        }
        return AvailabilityOwnerType.EVALUATEUR;
    }

}
