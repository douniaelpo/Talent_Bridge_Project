package com.talentbridge.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.talentbridge.entity.CandidateProfile;
import com.talentbridge.entity.Organisation;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.CandidateProfileRepository;

@Service
@Transactional
public class CandidateService {
    private final CandidateProfileRepository repository;

    public CandidateService(CandidateProfileRepository repository) {
        this.repository = repository;
    }

    public List<CandidateProfile> findAll() { return repository.findAll(); }

    public CandidateProfile findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profil candidat introuvable : " + id));
    }

    public Optional<CandidateProfile> findByUtilisateur(Utilisateur utilisateur) {
        return repository.findByUtilisateur(utilisateur);
    }

    public List<CandidateProfile> findByOrganisation(Organisation organisation) {
        return repository.findByOrganisation(organisation);
    }

    public CandidateProfile save(CandidateProfile profile) { return repository.save(profile); }

    public void delete(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Profil candidat introuvable : " + id);
        repository.deleteById(id);
    }
}
