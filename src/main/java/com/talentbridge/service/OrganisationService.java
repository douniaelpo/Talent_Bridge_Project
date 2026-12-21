package com.talentbridge.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.talentbridge.entity.Organisation;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.OrganisationRepository;

@Service
@Transactional
public class OrganisationService {
    private final OrganisationRepository repository;

    public OrganisationService(OrganisationRepository repository) {
        this.repository = repository;
    }

    public List<Organisation> findAll() {
        return repository.findAll();
    }

    public Organisation findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation introuvable : " + id));
    }

    public Organisation save(Organisation object) {
        return repository.save(object);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Organisation introuvable : " + id);
        }
        repository.deleteById(id);
    }
}
