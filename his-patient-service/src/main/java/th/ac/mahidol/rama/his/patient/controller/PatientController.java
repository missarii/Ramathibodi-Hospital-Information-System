package th.ac.mahidol.rama.his.patient.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import th.ac.mahidol.rama.his.common.dto.ApiResponse;
import th.ac.mahidol.rama.his.common.dto.PagedResponse;
import th.ac.mahidol.rama.his.patient.dto.CreatePatientRequest;
import th.ac.mahidol.rama.his.patient.dto.MergePatientRequest;
import th.ac.mahidol.rama.his.patient.dto.PatientDto;
import th.ac.mahidol.rama.his.patient.dto.UpdatePatientRequest;
import th.ac.mahidol.rama.his.patient.service.PatientService;

import java.time.LocalDate;

/**
 * Patient REST Controller.
 * Exposes patient management endpoints under /api/v1/patients.
 *
 * RBAC: Most read operations open to clinical staff.
 *       Write operations restricted to RECEPTIONIST and ADMIN.
 */
@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
@Tag(name = "Patient Management", description = "Patient registration, demographics, search, and record management")
@SecurityRequirement(name = "bearerAuth")
public class PatientController {

    private final PatientService patientService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'ADMIN', 'NURSE')")
    @Operation(summary = "Register new patient", description = "Creates a new patient record and generates a unique Hospital Number (HN).")
    public ResponseEntity<ApiResponse<PatientDto>> registerPatient(
            @Valid @RequestBody CreatePatientRequest request) {
        PatientDto patient = patientService.registerPatient(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(patient, "Patient registered successfully. HN: " + patient.getHn()));
    }

    @GetMapping("/{hn}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'NURSE', 'RECEPTIONIST', 'PHARMACIST', 'LAB_TECHNICIAN', 'BILLING_STAFF', 'ADMIN', 'AUDITOR')")
    @Operation(summary = "Get patient by HN", description = "Retrieves full patient demographic record by Hospital Number.")
    public ResponseEntity<ApiResponse<PatientDto>> getPatientByHn(
            @Parameter(description = "Hospital Number (HN)") @PathVariable String hn) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientByHn(hn)));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('DOCTOR', 'NURSE', 'RECEPTIONIST', 'PHARMACIST', 'LAB_TECHNICIAN', 'BILLING_STAFF', 'ADMIN')")
    @Operation(summary = "Search patients", description = "Full-text search across name, HN, national ID, and phone number.")
    public ResponseEntity<ApiResponse<Page<PatientDto>>> searchPatients(
            @Parameter(description = "Search query") @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<PatientDto> results = patientService.searchPatients(q, pageable);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @PutMapping("/{hn}")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'NURSE', 'ADMIN')")
    @Operation(summary = "Update patient demographics", description = "Updates demographic information for an existing patient.")
    public ResponseEntity<ApiResponse<PatientDto>> updatePatient(
            @PathVariable String hn,
            @Valid @RequestBody UpdatePatientRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                patientService.updatePatient(hn, request), "Patient updated successfully."));
    }

    @PostMapping("/{sourceHn}/merge/{targetHn}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Merge patient records", description = "Merges source patient record into target. Source record is flagged as merged.")
    public ResponseEntity<ApiResponse<Void>> mergePatients(
            @PathVariable String sourceHn,
            @PathVariable String targetHn) {
        patientService.mergePatients(sourceHn, targetHn);
        return ResponseEntity.ok(ApiResponse.success(null,
                "Patient " + sourceHn + " merged into " + targetHn + " successfully."));
    }

    @PatchMapping("/{hn}/deceased")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    @Operation(summary = "Mark patient as deceased")
    public ResponseEntity<ApiResponse<Void>> markDeceased(
            @PathVariable String hn,
            @RequestParam LocalDate deceasedDate) {
        patientService.markDeceased(hn, deceasedDate);
        return ResponseEntity.ok(ApiResponse.success(null, "Patient marked as deceased."));
    }
}
