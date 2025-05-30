package repository;

import entity.Student;
import entity.Term;
import exception.ResourceNotFoundException;
import jakarta.persistence.EntityManager;

import java.util.Optional;

public class TermRepositoryImpl extends CrudRepositoryImpl<Term, Long> implements TermRepository {
    private final EntityManager entityManager;

    public TermRepositoryImpl(EntityManager entityManager) {
        super(Term.class);
        this.entityManager = entityManager;
    }


    @Override
    public Optional<Term> findByName(String name) {
        try {
            return Optional.ofNullable(entityManager.createQuery("select t from Term t where t.name = :name", Term.class)
                    .setParameter("name", name)
                    .getSingleResult());
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException ("term with name " + name + " not found");
        }
    }
}
