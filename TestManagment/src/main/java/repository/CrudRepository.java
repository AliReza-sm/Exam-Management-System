package repository;

import entity.BaseEntity;
import org.hibernate.sql.ast.tree.cte.SearchClauseSpecification;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

public interface CrudRepository<T extends BaseEntity<Long>, ID extends Serializable> {

    T save (T entity);

    Optional<T> findById(ID id);
    List<T> findAll();
    void delete(T entity);
    void deleteById(ID id);
    T update (T entity);
    long count();

    public void startTransaction();
    public void commitTransaction();

    void rollbackTransaction();
}
