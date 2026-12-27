package com.talentbridge.service;

import java.util.List;
import com.talentbridge.entity.CandidateProfile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.talentbridge.entity.CvDocument;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.CvDocumentRepository;

@Service
@Transactional
public class DocumentCVService {
    private final CvDocumentRepository repository;

    public DocumentCVService(CvDocumentRepository repository) {
        this.repository = repository;
    }

    public List<CvDocument> findAll() {
        return repository.findAll();
    }

    public CvDocument findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CvDocument introuvable : " + id));
    }

    public List<CvDocument> findByCandidateProfile(CandidateProfile profile) {
        return repository.findByCandidateProfile(profile);
    }

    public CvDocument save(CvDocument object) {
        return repository.save(object);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("CvDocument introuvable : " + id);
        }
        repository.deleteById(id);
    }
}
