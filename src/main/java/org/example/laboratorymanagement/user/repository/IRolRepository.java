package org.example.laboratorymanagement.user.repository;

import org.example.laboratorymanagement.user.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;import org.springframework.stereotype.Repository;

@Repository
public interface IRolRepository extends JpaRepository<Role,Integer> {
}
