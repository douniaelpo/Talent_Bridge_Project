package com.talentbridge.service;

import java.util.List;
import com.talentbridge.entity.CandidateProfile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.talentbridge.entity.CandidateCompetences;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.CandidateCompetencesRepository;

@Service
@Transactional
public class CompetenceCandidatService {
    private final CandidateCompetencesRepository repository;

    public CompetenceCandidatService(CandidateCompetencesRepository repository) {
        this.repository = repository;
    }

    public List<CandidateCompetences> findAll() {
        return repository.findAll();
    }

    public CandidateCompetences findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CandidateCompetences introuvable : " + id));
    }

    public List<CandidateCompetences> findByCandidateProfile(CandidateProfile profile) {
        return repository.findByCandidateProfile(profile);
    }

    public List<CandidateCompetences> findByCompetenceId(Long competenceId) {
        return repository.findByCompetenceId(competenceId);
    }

    public CandidateCompetences save(CandidateCompetences object) {
        return repository.save(object);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("CandidateCompetences introuvable : " + id);
        }
        repository.deleteById(id);
    }
}
