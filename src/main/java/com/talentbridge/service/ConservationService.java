package com.talentbridge.service;

import com.talentbridge.entity.Application;
import com.talentbridge.entity.Journal;
import com.talentbridge.entity.Organisation;
import com.talentbridge.entity.PolitiqueConservation;
import com.talentbridge.enums.ApplicationStatut;
import com.talentbridge.exception.BusinessRuleException;
import com.talentbridge.repository.ApplicationRepository;
import com.talentbridge.repository.JournalRepository;
import com.talentbridge.repository.PolitiqueConservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConservationService {

    private final PolitiqueConservationRepository politiqueRepo;
    private final ApplicationRepository appRepo;
    private final JournalRepository journalRepo;




    public PolitiqueConservation getPolitique(Long organisationId) {
        return politiqueRepo.findFirstByOrganisationIdAndActiveTrue(organisationId).orElse(null);
    }



    @Transactional
    public PolitiqueConservation enregistrerPolitique(Organisation organisation, Integer mois) {

        if (mois == null || mois < 1) {
            throw new BusinessRuleException("La duree doit etre d'au moins 1 mois");
        }

        PolitiqueConservation politique = getPolitique(organisation.getId());

        if (politique == null) {
            politique = new PolitiqueConservation();
            politique.setOrganisation(organisation);
            politique.setDataType("CANDIDATURES");
            politique.setAnonymizer(true);
            politique.setActive(true);
            politique.setDateCreation(LocalDateTime.now());
        }

        politique.setDureeConservationMois(mois);

        return politiqueRepo.save(politique);
    }




    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void anonymiserToutesLesOrganisations() {
        for (PolitiqueConservation politique : politiqueRepo.findByActiveTrue()) {
            anonymiser(politique);
        }
    }



    @Transactional
    public int anonymiser(PolitiqueConservation politique) {

        LocalDateTime limite = LocalDateTime.now().minusMonths(politique.getDureeConservationMois());

        List<Application> candidatures = appRepo.findByOrganisationIdAndAnonymiseFalseAndStatutInAndApplicationDateBefore(
                politique.getOrganisation().getId(),
                List.of(ApplicationStatut.ACCEPTE, ApplicationStatut.REJETE),
                limite);

        for (Application application : candidatures) {

            application.setAnonymise(true);
            application.setSource(null);
            appRepo.save(application);

            Journal journal = new Journal();
            journal.setAction("ANONYMISATION");
            journal.setEntityType("Application");
            journal.setEntityId(application.getId());
            journal.setDetails("Duree de conservation depassee (" + politique.getDureeConservationMois() + " mois)");
            journal.setDateCreation(LocalDateTime.now());
            journalRepo.save(journal);
        }

        return candidatures.size();
    }
}
