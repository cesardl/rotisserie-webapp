package org.sanmarcux.polleria.identity.repository;

import java.util.Optional;
import org.sanmarcux.polleria.identity.model.RoleName;
import org.sanmarcux.polleria.identity.model.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    @EntityGraph(attributePaths = "role")
    Optional<User> findByEmail(String email);

    boolean existsByRoleName(RoleName role);
}
