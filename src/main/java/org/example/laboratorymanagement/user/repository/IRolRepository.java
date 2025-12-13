package org.example.laboratorymanagement.user.repository;

import org.example.laboratorymanagement.user.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IRolRepository extends JpaRepository<Role,Long> {
    Optional<Role> findByName(String name);
}
