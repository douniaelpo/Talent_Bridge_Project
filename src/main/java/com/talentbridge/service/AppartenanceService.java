package com.talentbridge.service;

import java.util.List;

import com.talentbridge.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Organisation;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.repository.AppartenanceRepository;

@Service
@Transactional
public class AppartenanceService {
    private final AppartenanceRepository repository;

    public AppartenanceService(AppartenanceRepository repository) {
        this.repository = repository;
    }

    public List<Appartenance> findByUtilisateur(Utilisateur utilisateur) {
        return repository.findByUtilisateur(utilisateur);
    }

    public List<Appartenance> findByOrganisation(Organisation organisation) {
        return repository.findByOrganisation(organisation);
    }

    public Appartenance save(Appartenance appartenance) {
        return repository.save(appartenance);
    }
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Appartenance introuvable : " + id
            );
        }

        repository.deleteById(id);
    }
}
