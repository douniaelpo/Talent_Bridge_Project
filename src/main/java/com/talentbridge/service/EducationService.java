package com.talentbridge.service;

import java.util.List;
import com.talentbridge.entity.CandidateProfile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.talentbridge.entity.Education;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.EducationRepository;

@Service
@Transactional
public class EducationService {
    private final EducationRepository repository;

    public EducationService(EducationRepository repository) {
        this.repository = repository;
    }

    public List<Education> findAll() {
        return repository.findAll();
    }

    public Education findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Education introuvable : " + id));
    }

    public List<Education> findByCandidateProfile(CandidateProfile profile) {
        return repository.findByCandidateProfile(profile);
    }

    public Education save(Education object) {
        return repository.save(object);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Education introuvable : " + id);
        }
        repository.deleteById(id);
    }
}
