package com.talentbridge.service;

import java.util.List;
import com.talentbridge.entity.CandidateProfile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.talentbridge.entity.Experience;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.ExperienceRepository;

@Service
@Transactional
public class ExperienceService {
    private final ExperienceRepository repository;

    public ExperienceService(ExperienceRepository repository) {
        this.repository = repository;
    }

    public List<Experience> findAll() {
        return repository.findAll();
    }

    public Experience findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Experience introuvable : " + id));
    }

    public List<Experience> findByCandidateProfile(CandidateProfile profile) {
        return repository.findByCandidateProfile(profile);
    }

    public Experience save(Experience object) {
        return repository.save(object);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Experience introuvable : " + id);
        }
        repository.deleteById(id);
    }
}
