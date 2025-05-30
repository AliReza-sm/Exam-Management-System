package repository;

import dto.UserDto.UserSearchCriteria;
import entity.Role;
import entity.User;
import exception.ResourceNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class UserRepositoryImpl extends CrudRepositoryImpl<User, Long> implements UserRepository {

    public UserRepositoryImpl(EntityManager entityManager) {
        super(User.class);
        this.entityManager = entityManager;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        try {
            return Optional.ofNullable(entityManager.createQuery("select u from User u where u.username = :username", User.class)
                    .setParameter("username", username)
                    .getSingleResult());
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException("User with username " + username + " not found");
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        try {
            return Optional.ofNullable(entityManager.createQuery("select u from User u where u.email = :email", User.class)
                    .setParameter("email", email)
                    .getSingleResult());
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException("User with email " + email + " not found");
        }
    }


    @Override
    public List<User> findUsersByCriteria(UserSearchCriteria userSearchCriteria) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<User> cq = cb.createQuery(User.class);
        Root<User> userRoot = cq.from(User.class);
        List<Predicate> predicates = new ArrayList<>();

        if (userSearchCriteria.getRole() != null) {
            predicates.add(cb.equal(userRoot.get("role"), userSearchCriteria.getRole()));
        }
        if (!userSearchCriteria.getFirstName().isEmpty()) {
            predicates.add(cb.like(cb.lower(userRoot.get("firstName")), "%" + userSearchCriteria.getFirstName().toLowerCase() + "%"));
        }
        if (!userSearchCriteria.getLastName().isEmpty()) {
            predicates.add(cb.like(cb.lower(userRoot.get("lastName")), "%" + userSearchCriteria.getLastName().toLowerCase() + "%"));
        }
        if (userSearchCriteria.getUserStatus() != null) {
            predicates.add(cb.equal(userRoot.get("userStatus"), userSearchCriteria.getUserStatus()));
        }
        if (!userSearchCriteria.getEmail().isEmpty()) {
            predicates.add(cb.equal(userRoot.get("email"), userSearchCriteria.getEmail()));
        }
        if (!userSearchCriteria.getUsername().isEmpty()) {
            predicates.add(cb.equal(userRoot.get("username"), userSearchCriteria.getUsername()));
        }

        cq.where(predicates.toArray(new Predicate[0]));
        TypedQuery<User> query = entityManager.createQuery(cq);
        return query.getResultList();
    }
}
