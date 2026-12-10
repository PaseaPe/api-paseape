package com.paseape.apipaseape.application.repository;

import com.paseape.apipaseape.domain.entity.ApplicationParameter;

public interface IApplicationParameterRepository {

    ApplicationParameter findByName(String name);

    ApplicationParameter save(ApplicationParameter parameter);
}
