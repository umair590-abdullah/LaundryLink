package com.laundrylink.db.dao;

import com.laundrylink.bl.model.IdentifiedEntity;
import java.util.List;
import java.util.Optional;

/** Basic CRUD contract shared by the table DAOs. */
public interface CrudDao<T extends IdentifiedEntity> {
    T save(T entity);
    Optional<T> findById(int id);
    List<T> findAll();
    T update(T entity);
    boolean delete(int id);
}
