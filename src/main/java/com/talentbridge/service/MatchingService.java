package com.talentbridge.service;

import com.talentbridge.dto.CandidateSkillData;
import com.talentbridge.dto.MatchingCriteriaRequest;
import com.talentbridge.dto.MatchingResultResponse;
import com.talentbridge.entity.*;
import com.talentbridge.exception.BusinessRuleException;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class MatchingService {

    private final MatchingCriteriaRepository criteriaRepository;
    private final MatchingCriteriaVersionRepository criteriaVersionRepository;
    private final MatchingResultRepository resultRepository;
    private final JobOfferVersionRepository offerVersionRepository;
    private final RequiredCompetencyRepository competencyRepository;
    private final CandidateSkillProvider candidateSkillProvider;
    private final OrganisationRepository organisationRepository;
    private final CandidateProfileRepository candidateProfileRepository;

    public MatchingService(
            MatchingCriteriaRepository criteriaRepository,
            MatchingCriteriaVersionRepository criteriaVersionRepository,
            MatchingResultRepository resultRepository,
            JobOfferVersionRepository offerVersionRepository,
            RequiredCompetencyRepository competencyRepository,
            CandidateSkillProvider candidateSkillProvider,
            OrganisationRepository organisationRepository,
            CandidateProfileRepository candidateProfileRepository) {

        this.criteriaRepository = criteriaRepository;
        this.criteriaVersionRepository = criteriaVersionRepository;
        this.resultRepository = resultRepository;
        this.offerVersionRepository = offerVersionRepository;
        this.competencyRepository = competencyRepository;
        this.candidateSkillProvider = candidateSkillProvider;
        this.organisationRepository = organisationRepository;
        this.candidateProfileRepository = candidateProfileRepository;
    }

    @Transactional
    public MatchingCriteriaVersion createCriteria(
            MatchingCriteriaRequest request,
            Long organizationId) {

        if (request.getName() == null || request.getName().isBlank()) {
            throw new BusinessRuleException("Criteria name is required");
        }

        MatchingCriteria criteria = new MatchingCriteria();

        criteria.setOrganisation(organisationRepository.getReferenceById(organizationId));
        criteria.setName(request.getName());
        criteria.setCurrentVersionNumber(1);

        criteria = criteriaRepository.save(criteria);

        return saveVersion(criteria, 1, request);
    }

    @Transactional
    public MatchingCriteriaVersion createNewCriteriaVersion(
            Long criteriaId,
            MatchingCriteriaRequest request,
            Long organizationId) {

        MatchingCriteria criteria = getCriteria(criteriaId, organizationId);

        int newVersionNumber = criteria.getCurrentVersionNumber() + 1;

        MatchingCriteriaVersion version =
                saveVersion(criteria, newVersionNumber, request);

        criteria.setCurrentVersionNumber(newVersionNumber);

        criteriaRepository.save(criteria);

        return version;
    }

    public List<MatchingCriteriaVersion> getCriteriaVersions(Long criteriaId, Long organizationId) {

        getCriteria(criteriaId, organizationId);

        return criteriaVersionRepository
                .findByCriteriaIdOrderByVersionNumberDesc(criteriaId);
    }

    private MatchingCriteria getCriteria(Long criteriaId, Long organizationId) {

        return criteriaRepository.findById(criteriaId)
                .filter(c -> c.getOrganisation().getId().equals(organizationId))
                .orElseThrow(() ->
                        new ResourceNotFoundException("Matching criteria not found")
                );
    }

    private MatchingCriteriaVersion saveVersion(
            MatchingCriteria criteria,
            int versionNumber,
            MatchingCriteriaRequest request) {

        MatchingCriteriaVersion version = new MatchingCriteriaVersion();

        version.setCriteria(criteria);
        version.setVersionNumber(versionNumber);
        version.setMandatorySkillMultiplier(request.getMandatorySkillMultiplier());
        version.setOptionalSkillMultiplier(request.getOptionalSkillMultiplier());

        return criteriaVersionRepository.save(version);
    }

    public double calculateSkillScore(
            double weight,
            int candidateLevel,
            int requiredLevel) {

        if (requiredLevel <= 0) {
            throw new IllegalArgumentException(
                    "Required level must be positive"
            );
        }

        double ratio = Math.min(
                1.0,
                (double) candidateLevel / requiredLevel
        );

        return weight * ratio;
    }

    @Transactional
    public MatchingResultResponse calculate(
            Long candidateId,
            Long offerVersionId,
            Long criteriaVersionId,
            Long organizationId) {

        JobOfferVersion offerVersion = offerVersionRepository.findById(offerVersionId)
                .filter(v -> v.getOffer().getOrganisation().getId().equals(organizationId))
                .orElseThrow(() ->
                        new ResourceNotFoundException("Offer version not found")
                );

        if (criteriaVersionId == null && offerVersion.getCriteriaVersion() != null) {
            criteriaVersionId = offerVersion.getCriteriaVersion().getId();
        }

        if (criteriaVersionId == null) {
            throw new BusinessRuleException("This offer version has no matching criteria");
        }

        MatchingCriteriaVersion criteriaVersion = criteriaVersionRepository.findById(criteriaVersionId)
                .filter(v -> v.getCriteria().getOrganisation().getId().equals(organizationId))
                .orElseThrow(() ->
                        new ResourceNotFoundException("Criteria version not found")
                );

        List<RequiredCompetency> required =
                competencyRepository.findByOfferVersionIdOrderByIdAsc(offerVersionId);

        if (required.isEmpty()) {
            throw new BusinessRuleException(
                    "This offer version has no required competencies"
            );
        }

        Map<Long, CandidateSkillData> candidateSkills = new TreeMap<>();

        for (CandidateSkillData data : candidateSkillProvider.getCandidateSkills(candidateId, organizationId)) {
            candidateSkills.merge(
                    data.getSkillId(),
                    data,
                    (a, b) -> a.getLevel().ordinal() >= b.getLevel().ordinal() ? a : b
            );
        }

        double earnedTotal = 0;
        double maxTotal = 0;
        boolean missingMandatory = false;
        List<String> breakdown = new ArrayList<>();

        for (RequiredCompetency rc : required) {

            double multiplier = rc.isMandatory()
                    ? criteriaVersion.getMandatorySkillMultiplier()
                    : criteriaVersion.getOptionalSkillMultiplier();

            double weight = rc.getWeight() * multiplier;

            CandidateSkillData candidateSkill = candidateSkills.get(rc.getSkill().getId());

            double earned = 0;
            String candidateLevel = "MISSING";

            if (candidateSkill == null) {
                if (rc.isMandatory()) {
                    missingMandatory = true;
                }
            } else {

                earned = calculateSkillScore(
                        weight,
                        candidateSkill.getLevel().ordinal() + 1,
                        rc.getExpectedLevel().ordinal() + 1
                );
                candidateLevel = candidateSkill.getLevel().name();
            }

            earnedTotal += earned;
            maxTotal += weight;

            breakdown.add(String.format(
                    Locale.ROOT,
                    "%s | %s | required %s | candidate %s | %.2f/%.2f",
                    rc.getSkill().getName(),
                    rc.isMandatory() ? "MANDATORY" : "OPTIONAL",
                    rc.getExpectedLevel().name(),
                    candidateLevel,
                    earned,
                    weight
            ));
        }

        double totalScore = maxTotal > 0
                ? Math.round(earnedTotal / maxTotal * 10000.0) / 100.0
                : 0.0;

        MatchingResult result = new MatchingResult();

        result.setOrganisation(organisationRepository.getReferenceById(organizationId));
        result.setCandidat(candidateProfileRepository.getReferenceById(candidateId));
        result.setOfferVersion(offerVersion);
        result.setCriteriaVersion(criteriaVersion);
        result.setTotalScore(totalScore);
        result.setMissingMandatorySkills(missingMandatory);
        result.setCandidateSnapshot(buildSnapshot(candidateSkills));
        result.setBreakdown(String.join("\n", breakdown));
        result.setCalculatedAt(LocalDateTime.now());

        return toResponse(resultRepository.save(result));
    }

    private String buildSnapshot(Map<Long, CandidateSkillData> candidateSkills) {

        List<String> parts = new ArrayList<>();

        for (CandidateSkillData data : candidateSkills.values()) {
            parts.add("skillId=" + data.getSkillId()
                    + ",level=" + data.getLevel()
                    + ",years=" + data.getExperienceYears());
        }

        return String.join(";", parts);
    }

    @Transactional(readOnly = true)
    public List<MatchingCriteriaVersion> getAllCriteriaVersions(Long organizationId) {
        return criteriaVersionRepository.findByCriteriaOrganisationIdOrderByIdDesc(organizationId);
    }

    @Transactional(readOnly = true)
    public List<MatchingResultResponse> getResultsByOfferVersion(Long offerVersionId, Long organizationId) {

        offerVersionRepository.findById(offerVersionId)
                .filter(v -> v.getOffer().getOrganisation().getId().equals(organizationId))
                .orElseThrow(() ->
                        new ResourceNotFoundException("Offer version not found")
                );

        return resultRepository
                .findByOfferVersionIdOrderByTotalScoreDesc(offerVersionId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MatchingResultResponse> getResultsByCandidate(Long candidateId, Long organizationId) {

        return resultRepository
                .findByCandidatIdAndOrganisationId(candidateId, organizationId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MatchingResultResponse getDernierResultat(Long candidateId, Long offerVersionId, Long organizationId) {

        MatchingResultResponse dernier = null;

        for (MatchingResultResponse r : getResultsByCandidate(candidateId, organizationId)) {
            if (r.getOfferVersionId().equals(offerVersionId)
                    && (dernier == null || r.getCalculatedAt().isAfter(dernier.getCalculatedAt()))) {
                dernier = r;
            }
        }
        return dernier;
    }

    private MatchingResultResponse toResponse(MatchingResult result) {

        List<String> lines = result.getBreakdown() == null
                ? List.of()
                : Arrays.asList(result.getBreakdown().split("\n"));

        return new MatchingResultResponse(
                result.getId(),
                result.getCandidat().getId(),
                result.getOfferVersion().getId(),
                result.getCriteriaVersion().getId(),
                result.getTotalScore(),
                result.getMissingMandatorySkills(),
                lines,
                result.getCandidateSnapshot(),
                result.getCalculatedAt(),
                result.getCandidat().getUtilisateur().getPrenom() + " " + result.getCandidat().getUtilisateur().getNom()
        );
    }
}
