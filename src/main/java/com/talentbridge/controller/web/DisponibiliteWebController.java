package com.talentbridge.controller.web;

import com.talentbridge.dto.DisponibiliteRequest;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Availability;
import com.talentbridge.enums.AvailabilityOwnerType;
import com.talentbridge.service.AvailabilityService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/disponibilites")
public class DisponibiliteWebController {

    private final AvailabilityService availabilityService;
    private final UtilisateurConnecte utilisateurConnecte;



    @GetMapping
    public String liste(Model model) {
        Appartenance appartenance = moi();
        model.addAttribute("disponibilites", availabilityService.getDisponibilitesByOwner(
                appartenance.getOrganisation().getId(), appartenance.getUtilisateur().getId(), typeDe(appartenance)));
        model.addAttribute("dispo", new DisponibiliteRequest());
        return "disponibilites";
    }



    @PostMapping
    public String ajouter(@ModelAttribute("dispo") DisponibiliteRequest dispo, RedirectAttributes redirect) {
        Appartenance appartenance = moi();

        Availability availability = new Availability();
        availability.setOrganisation(appartenance.getOrganisation());
        availability.setOwner(appartenance.getUtilisateur());
        availability.setOwnerType(typeDe(appartenance));
        availability.setStartDateTime(dispo.getStartDateTime());
        availability.setEndDateTime(dispo.getEndDateTime());

        try {
            availabilityService.enregistrerDisponibilite(availability);
            redirect.addFlashAttribute("message", "Disponibilite ajoutee.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/disponibilites";
    }



    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        Appartenance appartenance = moi();
        availabilityService.supprimerDisponibilite(id, appartenance.getOrganisation().getId(), appartenance.getUtilisateur());
        redirect.addFlashAttribute("message", "Disponibilite supprimee.");
        return "redirect:/disponibilites";
    }



    private Appartenance moi() {
        return utilisateurConnecte.getAppartenance(UtilisateurConnecte.CANDIDAT, UtilisateurConnecte.EVALUATEUR);
    }

    private AvailabilityOwnerType typeDe(Appartenance appartenance) {
        if (appartenance.getRole().getNomRole().equals(UtilisateurConnecte.CANDIDAT)) {
            return AvailabilityOwnerType.CANDIDAT;
        }
        return AvailabilityOwnerType.EVALUATEUR;
    }
}
