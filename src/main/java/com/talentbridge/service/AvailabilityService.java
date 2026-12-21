
package com.talentbridge.service;

import com.talentbridge.entity.Availability;
import com.talentbridge.enums.AvailabilityOwnerType;
import com.talentbridge.exception.ObjectNotFound;
import com.talentbridge.exception.ParameterNotFound;
import com.talentbridge.exception.ActionNotAllowed;
import com.talentbridge.repository.AvailabilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final AvailabilityRepository availabilityRepo;




    @Transactional
    public Availability enregistrerDisponibilite(Availability availability) {

        verifierDisponibilite(availability);

        return availabilityRepo.save(availability);
    }






    @Transactional
    public Availability modifierDisponibilite(Long availabilityId, Long organisationId,
                                              Availability nouvellesInformations) {

        if (availabilityId == null || availabilityId <= 0 || organisationId == null || organisationId <= 0 || nouvellesInformations == null) {
            throw new ParameterNotFound("Les informations de modification sont invalides");
        }

        Availability availability = availabilityRepo.findByIdAndOrganisationId(availabilityId,
                        organisationId).orElseThrow(() -> new ObjectNotFound("Disponibilité introuvable"));

        verifierDisponibilite(nouvellesInformations);

        if (!organisationId.equals(nouvellesInformations.getOrganisationId()) ||
                !availability.getOwnerId().equals(nouvellesInformations.getOwnerId()) ||
                availability.getOwnerType() != nouvellesInformations.getOwnerType()) {
            throw new ActionNotAllowed("L'organisation et le propriétaire d'une disponibilité ne peuvent pas être modifiés");
        }//the owner id and typw given shouldn't be different from what we're updating

        availability.setStartDateTime(nouvellesInformations.getStartDateTime());
        availability.setEndDateTime(nouvellesInformations.getEndDateTime());

        return availabilityRepo.save(availability);
    }





    @Transactional
    public void supprimerDisponibilite(Long availabilityId, Long organisationId) {

        if (availabilityId == null || availabilityId <= 0 || organisationId == null ||
                organisationId <= 0) {
            throw new ParameterNotFound("Les informations sont invalides");
        }

        Availability availability = availabilityRepo.findByIdAndOrganisationId(availabilityId,
                        organisationId)
                .orElseThrow(() -> new ObjectNotFound("Disponibilité introuvable"));

        availabilityRepo.delete(availability);
    }





    public Availability getDisponibiliteById(Long availabilityId, Long organisationId) {

        if (availabilityId == null || availabilityId <= 0 || organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("Les informations sont invalides");
        }

        return availabilityRepo.findByIdAndOrganisationId(availabilityId, organisationId)
                .orElseThrow(() -> new ObjectNotFound("Disponibilité introuvable"));
    }





    public List<Availability> getDisponibilitesByOwner(Long organisationId, Long ownerId,
                                                       AvailabilityOwnerType ownerType) {

        if (organisationId == null || organisationId <= 0 || ownerId == null || ownerId <= 0 || ownerType == null) {
            throw new ParameterNotFound("Les informations du propriétaire sont invalides");
        }

        return availabilityRepo.findByOrganisationIdAndOwnerIdAndOwnerType(organisationId, ownerId, ownerType);
    }






    private void verifierDisponibilite(Availability availability) {

        if (availability == null) {
            throw new ParameterNotFound("Les informations de disponibilité sont obligatoires");
        }

        if (availability.getOrganisationId() == null || availability.getOrganisationId() <= 0) {
            throw new ParameterNotFound("L'id de l'organisation est invalide");
        }

        if (availability.getOwnerId() == null || availability.getOwnerId() <= 0) {
            throw new ParameterNotFound("L'id du propriétaire est invalide");
        }

        if (availability.getOwnerType() == null) {
            throw new ParameterNotFound("Le type du propriétaire est obligatoire");
        }

        if (availability.getStartDateTime() == null || availability.getEndDateTime() == null) {
            throw new ParameterNotFound("Les dates de début et de fin sont obligatoires");
        }

        if (!availability.getEndDateTime().isAfter(availability.getStartDateTime())) {
            throw new ParameterNotFound("La date de fin doit être après la date de début");
        }
    }
}
