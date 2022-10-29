package th.ac.mahidol.rama.his.patient.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import th.ac.mahidol.rama.his.patient.domain.Patient;

import java.util.Optional;

/**
 * Patient repository with custom search queries.
 * Supports HN lookup, national ID search, and full-text name search.
 */
@Repository
public interface PatientRepository
        extends JpaRepository<Patient, Long>, JpaSpecificationExecutor<Patient> {

    Optional<Patient> findByHn(String hn);

    Optional<Patient> findByNationalId(String nationalId);

    boolean existsByHn(String hn);

    boolean existsByNationalId(String nationalId);

    @Query("""
            SELECT p FROM Patient p
            WHERE p.deleted = false
              AND (
                LOWER(p.firstNameTh) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(p.lastNameTh) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(p.firstNameEn) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(p.lastNameEn) LIKE LOWER(CONCAT('%', :query, '%'))
                OR p.hn LIKE CONCAT(:query, '%')
                OR p.nationalId LIKE CONCAT(:query, '%')
                OR p.phone LIKE CONCAT('%', :query, '%')
                OR p.mobile LIKE CONCAT('%', :query, '%')
              )
            """)
    Page<Patient> searchPatients(@Param("query") String query, Pageable pageable);

    @Query("""
            SELECT p FROM Patient p
            WHERE p.deleted = false
              AND p.status = 'ACTIVE'
              AND p.hn = :hn
            """)
    Optional<Patient> findActiveByHn(@Param("hn") String hn);
}
