package th.ac.mahidol.rama.his.patient.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import th.ac.mahidol.rama.his.common.exception.BusinessRuleViolationException;
import th.ac.mahidol.rama.his.common.exception.ResourceNotFoundException;
import th.ac.mahidol.rama.his.common.util.HnGenerator;
import th.ac.mahidol.rama.his.patient.domain.Patient;
import th.ac.mahidol.rama.his.patient.dto.CreatePatientRequest;
import th.ac.mahidol.rama.his.patient.dto.PatientDto;
import th.ac.mahidol.rama.his.patient.dto.UpdatePatientRequest;
import th.ac.mahidol.rama.his.patient.mapper.PatientMapper;
import th.ac.mahidol.rama.his.patient.repository.PatientRepository;

import java.util.Optional;

/**
 * Patient domain service.
 * Handles registration, search, merge, and demographic updates.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;

    /**
     * Registers a new patient and generates a unique HN.
     * Validates uniqueness of Thai National ID.
     */
    public PatientDto registerPatient(CreatePatientRequest request) {
        // Check for duplicate national ID
        if (request.getNationalId() != null && !request.getNationalId().isBlank()) {
            if (patientRepository.existsByNationalId(request.getNationalId())) {
                throw new BusinessRuleViolationException("DUPLICATE_NATIONAL_ID",
                        "A patient with National ID " + request.getNationalId() + " already exists.");
            }
        }

        Patient patient = patientMapper.toEntity(request);
        patient.setHn(HnGenerator.generate());

        Patient saved = patientRepository.save(patient);
        log.info("Registered new patient HN={} by user={}", saved.getHn(), "current-user");
        return patientMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public PatientDto getPatientByHn(String hn) {
        return patientRepository.findActiveByHn(hn)
                .map(patientMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", hn));
    }

    @Transactional(readOnly = true)
    public Page<PatientDto> searchPatients(String query, Pageable pageable) {
        return patientRepository.searchPatients(query, pageable)
                .map(patientMapper::toDto);
    }

    public PatientDto updatePatient(String hn, UpdatePatientRequest request) {
        Patient patient = patientRepository.findActiveByHn(hn)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", hn));

        patientMapper.updateEntity(request, patient);
        return patientMapper.toDto(patientRepository.save(patient));
    }

    /**
     * Merges sourceHn into targetHn.
     * The source record is flagged as merged and linked to the target.
     */
    public void mergePatients(String sourceHn, String targetHn) {
        Patient source = patientRepository.findActiveByHn(sourceHn)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", sourceHn));
        Patient target = patientRepository.findActiveByHn(targetHn)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", targetHn));

        if (sourceHn.equals(targetHn)) {
            throw new BusinessRuleViolationException("MERGE_SAME_PATIENT",
                    "Cannot merge a patient record into itself.");
        }

        source.setStatus(Patient.PatientStatus.MERGED);
        source.setMergedIntoHn(targetHn);
        source.setDeleted(true);

        patientRepository.save(source);
        log.info("Merged patient HN={} into HN={}", sourceHn, targetHn);
    }

    public void markDeceased(String hn, java.time.LocalDate deceasedDate) {
        Patient patient = patientRepository.findActiveByHn(hn)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", hn));

        patient.setDeceasedFlag(true);
        patient.setDeceasedDate(deceasedDate);
        patient.setStatus(Patient.PatientStatus.DECEASED);
        patientRepository.save(patient);
        log.info("Patient HN={} marked as deceased on {}", hn, deceasedDate);
    }
}
