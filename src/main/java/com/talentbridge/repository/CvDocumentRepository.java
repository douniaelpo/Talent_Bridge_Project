package com.talentbridge.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.talentbridge.entity.CvDocument;
import com.talentbridge.entity.CandidateProfile;

@Repository
public interface CvDocumentRepository extends JpaRepository<CvDocument, Long> {
    List<CvDocument> findByCandidateProfile(CandidateProfile candidateProfile);
}
