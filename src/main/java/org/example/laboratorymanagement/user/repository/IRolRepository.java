package org.example.laboratorymanagement.user.repository;

import org.example.laboratorymanagement.user.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRolRepository extends JpaRepository<Role,Integer> {
}
