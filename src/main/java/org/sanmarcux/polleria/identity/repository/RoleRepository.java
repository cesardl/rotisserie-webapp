package org.sanmarcux.polleria.identity.repository;

import org.sanmarcux.polleria.identity.model.Role;
import org.sanmarcux.polleria.identity.model.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Role getByName(RoleName name);
}
