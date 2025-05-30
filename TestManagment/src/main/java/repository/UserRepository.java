package repository;

import dto.UserDto.UserSearchCriteria;
import entity.Role;
import entity.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends CrudRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findUsersByCriteria(UserSearchCriteria userSearchCriteria);
}
