package repository;

import entity.Term;

import java.util.Optional;

public interface TermRepository extends CrudRepository<Term, Long> {
    Optional<Term> findByName(String name);
}
