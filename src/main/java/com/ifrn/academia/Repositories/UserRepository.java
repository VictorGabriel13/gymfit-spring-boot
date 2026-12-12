package com.ifrn.academia.Repositories;

import com.ifrn.academia.Models.UserModel;
import com.ifrn.academia.entities.RoleUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserModel, Long> {

    Optional<UserModel> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByCpf(String cpf);

    List<UserModel> findByRoleOrderByName(RoleUser role);

    long countByRole(RoleUser role);
    long countByRoleAndCreatedAtAfter(RoleUser role, LocalDateTime date);
}