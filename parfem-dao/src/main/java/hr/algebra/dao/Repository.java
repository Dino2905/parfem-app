package hr.algebra.dao;

import java.util.List;
import java.util.Optional;

public interface Repository<T> {

    List<T> findAll();
    Optional<T> findById(Integer id);
    void save(T t);
    void update(T t);
    void delete(Integer id);
}