package com.talentbridge.controller;

import com.talentbridge.dto.MembreRequest;
import com.talentbridge.dto.OrganisationRequest;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Organisation;
import com.talentbridge.service.AdminService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.talentbridge.enums.RoleType.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/talentbridge/admin/organisations")
public class AdminController {

    private final AdminService adminService;
    private final UtilisateurConnecte utilisateurConnecte;

    @GetMapping
    public List<Organisation> getOrganisations() {
        utilisateurConnecte.getAppartenance(PLATFORM_ADMIN);
        return adminService.getOrganisations();
    }

    @PostMapping
    public Organisation creerOrganisation(@RequestBody OrganisationRequest request) {
        utilisateurConnecte.getAppartenance(PLATFORM_ADMIN);
        return adminService.creerOrganisation(request);
    }

    @PutMapping("/{id}/etat")
    public Organisation changerEtatOrganisation(@PathVariable Long id) {
        utilisateurConnecte.getAppartenance(PLATFORM_ADMIN);
        return adminService.changerEtatOrganisation(id);
    }

    @GetMapping("/{id}/membres")
    public List<Appartenance> getMembres(@PathVariable Long id) {
        utilisateurConnecte.getAppartenance(PLATFORM_ADMIN);
        return adminService.getMembres(adminService.getOrganisation(id));
    }

    @PostMapping("/{id}/membres")
    public Appartenance ajouterMembre(@PathVariable Long id, @RequestBody MembreRequest request) {
        utilisateurConnecte.getAppartenance(PLATFORM_ADMIN);
        return adminService.ajouterMembre(adminService.getOrganisation(id), request);
    }

    @PutMapping("/{id}/membres/{appartenanceId}/etat")
    public Appartenance changerEtatMembre(@PathVariable Long id, @PathVariable Long appartenanceId) {
        utilisateurConnecte.getAppartenance(PLATFORM_ADMIN);
        return adminService.changerEtatMembre(appartenanceId, adminService.getOrganisation(id));
    }
}
