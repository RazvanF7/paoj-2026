package com.pao.proiect.magazin.repository;

import java.util.List;
import java.util.Optional;

// interfata generica pentru operatii crud
public interface Repository<T, ID> {
    void save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    void update(T entity);
    void delete(ID id);
}
