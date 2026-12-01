package com.laundrylink.db.dao;

import com.laundrylink.bl.model.User;
import java.util.Optional;

/** Authentication can search each user table through the same repository type. */
public interface UserRepository<T extends User> extends CrudDao<T> {
    Optional<T> findByEmail(String email);
}
