package com.talentbridge.service;

import java.util.List;
import com.talentbridge.entity.CandidateProfile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.talentbridge.entity.CandidateLanguage;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.CandidateLanguageRepository;

@Service
@Transactional
public class LangueCandidatService {
    private final CandidateLanguageRepository repository;

    public LangueCandidatService(CandidateLanguageRepository repository) {
        this.repository = repository;
    }

    public List<CandidateLanguage> findAll() {
        return repository.findAll();
    }

    public CandidateLanguage findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CandidateLanguage introuvable : " + id));
    }

    public List<CandidateLanguage> findByCandidateProfile(CandidateProfile profile) {
        return repository.findByCandidateProfile(profile);
    }

    public CandidateLanguage save(CandidateLanguage object) {
        return repository.save(object);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("CandidateLanguage introuvable : " + id);
        }
        repository.deleteById(id);
    }
}
