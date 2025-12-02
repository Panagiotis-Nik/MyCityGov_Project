package gr.hua.dit.project.mycitygov.core.repository;

import gr.hua.dit.project.mycitygov.core.model.User;
import gr.hua.dit.project.mycitygov.core.model.UserType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Citizen entity (replaces PersonRepository).
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailAddressIgnoreCase(final String emailAddress);

    List<User> findAllByTypeOrderByLastName(final UserType type);

    boolean existsByEmailAddressIgnoreCase(final String emailAddress);

    boolean existsByIdNumberIgnoreCase(final String idNumber);
}