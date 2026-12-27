package com.talentbridge.entity;

import java.time.LocalDateTime;

import com.talentbridge.entity.CandidateProfile;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "CV_DOCUMENTS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CvDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
                    generator = "cv_seq")
    @SequenceGenerator(name = "cv_seq",
                       sequenceName = "CV_SEQ",
                       allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_profile_id", nullable = false)
    @JsonIgnore
    private CandidateProfile candidateProfile;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "content_type")
    private String contentType;

    @JsonIgnore
    @Lob
    @Column(name = "file_content", nullable = false)
    private byte[] fileContent;

    @Builder.Default
    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt = LocalDateTime.now();
}