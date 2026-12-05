package com.paseape.apipaseape.infrastructure.repository.jpa;

import com.paseape.apipaseape.infrastructure.entity.ApplicationParameterEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IJpaApplicationParameterRepository extends JpaRepository<ApplicationParameterEntity, Integer> {

    ApplicationParameterEntity findByName(String name);
}
