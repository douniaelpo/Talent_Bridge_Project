package com.talentbridge.service;

import com.talentbridge.entity.Availability;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.enums.AvailabilityOwnerType;
import com.talentbridge.exception.BusinessRuleException;
import com.talentbridge.exception.ResourceNotFoundException;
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
    public Availability modifierDisponibilite(Long availabilityId, Availability nouvellesInformations) {

        verifierDisponibilite(nouvellesInformations);

        Availability availability = getMaDisponibilite(availabilityId, nouvellesInformations.getOwner());

        availability.setStartDateTime(nouvellesInformations.getStartDateTime());
        availability.setEndDateTime(nouvellesInformations.getEndDateTime());

        return availabilityRepo.save(availability);
    }






    @Transactional
    public void supprimerDisponibilite(Long availabilityId, Utilisateur owner) {

        availabilityRepo.delete(getMaDisponibilite(availabilityId, owner));
    }






    public Availability getMaDisponibilite(Long availabilityId, Utilisateur owner) {

        return availabilityRepo.findByIdAndOwnerId(availabilityId, owner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Disponibilite introuvable"));
    }






    public List<Availability> getDisponibilitesByOwner(Long ownerId, AvailabilityOwnerType ownerType) {

        return availabilityRepo.findByOwnerIdAndOwnerType(ownerId, ownerType);
    }






    private void verifierDisponibilite(Availability availability) {

        if (availability.getStartDateTime() == null || availability.getEndDateTime() == null) {
            throw new BusinessRuleException("Les dates de debut et de fin sont obligatoires");
        }

        if (!availability.getEndDateTime().isAfter(availability.getStartDateTime())) {
            throw new BusinessRuleException("La date de fin doit etre apres la date de debut");
        }
    }
}
