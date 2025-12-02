package gr.hua.dit.project.mycitygov.core.repository;

import gr.hua.dit.project.mycitygov.core.model.ServiceDepartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for ServiceDepartment entity.
 */
@Repository
public interface ServiceDepartmentRepository extends JpaRepository<ServiceDepartment, Long> {

    List<ServiceDepartment> findAllByIsActive(boolean isActive);
}