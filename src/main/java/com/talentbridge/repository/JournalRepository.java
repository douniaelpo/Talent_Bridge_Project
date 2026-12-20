package com.talentbridge.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.talentbridge.entity.Journal;
import com.talentbridge.entity.Utilisateur;

@Repository
public interface JournalRepository extends JpaRepository<Journal, Long> {
    List<Journal> findByUtilisateur(Utilisateur utilisateur);
}
