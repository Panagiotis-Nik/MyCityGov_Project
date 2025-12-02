package gr.hua.dit.project.mycitygov.core.repository;

import gr.hua.dit.project.mycitygov.core.model.Request;
import gr.hua.dit.project.mycitygov.core.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Request entity.
 * Updated with JOIN FETCH queries to solve LazyInitializationException.
 */
@Repository
public interface RequestRepository extends JpaRepository<Request, Long> {

    // FIXED: Uses JOIN FETCH to eagerly load the User and Department associations
    // This prevents LazyInitializationException when accessing these fields in the Mapper/View.
    @Query("SELECT r FROM Request r JOIN FETCH r.department JOIN FETCH r.user WHERE r.user.id = :userId ORDER BY r.submittedAt DESC")
    List<Request> findAllByUserIdOrderBySubmittedAtDesc(@Param("userId") long userId);

    @Query("SELECT r FROM Request r JOIN FETCH r.department JOIN FETCH r.user WHERE r.department.id = :departmentId AND r.status IN :statuses ORDER BY r.submittedAt ASC")
    List<Request> findAllByDepartmentIdAndStatusInOrderBySubmittedAtAsc(@Param("departmentId") long departmentId, @Param("statuses") List<RequestStatus> statuses);

    List<Request> findAllByAssignedEmployeeIdAndStatusInOrderBySubmittedAtAsc(long employeeId, List<RequestStatus> statuses);

    @Query("SELECT r FROM Request r JOIN FETCH r.department JOIN FETCH r.user WHERE r.protocolNumber = :protocolNumber")
    Optional<Request> findByProtocolNumber(@Param("protocolNumber") String protocolNumber);

    // Override findById to fetch associations if needed for detail view
    @Query("SELECT r FROM Request r JOIN FETCH r.department JOIN FETCH r.user LEFT JOIN FETCH r.assignedEmployee WHERE r.id = :id")
    Optional<Request> findById(@Param("id") Long id);

    long countByAssignedEmployeeIdAndStatusIn(long employeeId, List<RequestStatus> statuses);

    // For SLA check (Admin reporting)
    @Query("SELECT r FROM Request r JOIN FETCH r.department JOIN FETCH r.user WHERE r.slaDeadline < :deadline AND r.status IN :statuses")
    List<Request> findBySlaDeadlineBeforeAndStatusIn(@Param("deadline") Instant deadline, @Param("statuses") List<RequestStatus> statuses);
}