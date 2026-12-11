package com.projeto.sol_de_verao.repository;

import com.projeto.sol_de_verao.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PermissionRepository extends JpaRepository<Permission, Long> {

    @Query("SELECT p FROM Permission AS p WHERE p.description = :description")
    Permission findByName(@Param("description") String description);
}
