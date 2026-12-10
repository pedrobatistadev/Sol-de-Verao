package com.projeto.sol_de_verao.repository;

import com.projeto.sol_de_verao.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query("SELECT u FROM User as u WHERE u.userName = :userName")
    User findByUserName(@Param("userName") String username);
}
