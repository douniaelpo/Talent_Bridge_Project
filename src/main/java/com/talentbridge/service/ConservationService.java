package com.talentbridge.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.talentbridge.entity.PolitiqueConservation;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.PolitiqueConservationRepository;

@Service
@Transactional
public class ConservationService {
    private final PolitiqueConservationRepository repository;

    public ConservationService(PolitiqueConservationRepository repository) {
        this.repository = repository;
    }

    public List<PolitiqueConservation> findAll() {
        return repository.findAll();
    }

    public PolitiqueConservation findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PolitiqueConservation introuvable : " + id));
    }

    public List<PolitiqueConservation> findActivePolicies() {
        return repository.findByActiveTrue();
    }

    public List<PolitiqueConservation> findByDataType(String dataType) {
        return repository.findByDataType(dataType);
    }

    public PolitiqueConservation save(PolitiqueConservation object) {
        return repository.save(object);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("PolitiqueConservation introuvable : " + id);
        }
        repository.deleteById(id);
    }
}
