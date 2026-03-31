package re.edu.repository;

import re.edu.model.Instructor;


import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface InstructorRepository {
    List<Instructor> findAll();
    Optional<Instructor> findById(long id);
    Optional<Instructor> findByName(String name);
    Optional<Instructor> findByEmail(String email);
    Instructor save(Instructor user);
    Instructor update(long id, Instructor user);
    Instructor patch(long id, Map<String, Object> fields);
    Instructor delete(long id);
    long getMaxId();
}
