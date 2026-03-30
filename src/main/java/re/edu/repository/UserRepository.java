package re.edu.repository;
import re.edu.model.User;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface UserRepository {
    List<User> findAll();
    Optional<User> findById(long id);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    User save(User user);
    User update(long id, User user);
    User patch(long id, Map<String, Object> fields);
    User delete(long id);
    long getMaxId();

}
