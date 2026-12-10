package com.projeto.sol_de_verao.repository;

import com.projeto.sol_de_verao.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
}
