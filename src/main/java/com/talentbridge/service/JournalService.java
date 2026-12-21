package com.talentbridge.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.talentbridge.entity.Journal;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.JournalRepository;

@Service
@Transactional
public class JournalService {
    private final JournalRepository repository;

    public JournalService(JournalRepository repository) {
        this.repository = repository;
    }

    public List<Journal> findAll() {
        return repository.findAll();
    }

    public Journal findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Journal introuvable : " + id));
    }

    public List<Journal> findByUtilisateur(Utilisateur utilisateur) {
        return repository.findByUtilisateur(utilisateur);
    }

    public Journal save(Journal object) {
        return repository.save(object);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Journal introuvable : " + id);
        }
        repository.deleteById(id);
    }
}
