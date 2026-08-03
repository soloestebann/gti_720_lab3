package com.gti719.idperso.repository;

import com.gti719.idperso.model.IdPersoUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IdPersoUserRepository extends JpaRepository<IdPersoUser, Long> {

    Optional<IdPersoUser> findByEmailIgnoreCase(String email);
}
