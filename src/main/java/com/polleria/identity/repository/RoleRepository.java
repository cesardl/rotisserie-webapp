package com.polleria.identity.repository;

import com.polleria.identity.model.Role;
import com.polleria.identity.model.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Role getByName(RoleName name);
}
