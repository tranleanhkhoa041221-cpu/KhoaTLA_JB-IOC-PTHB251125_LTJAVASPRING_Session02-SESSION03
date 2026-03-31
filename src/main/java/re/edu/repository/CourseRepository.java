package re.edu.repository;

import re.edu.model.Course;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CourseRepository {
    List<Course> findAll();
    Optional<Course> findById(long id);
    Optional<Course> findByTitle(String title);
    Course save(Course Course);
    Course update(long id, Course course);
    Course patch(long id, Map<String, Object> fields);
    Course delete(long id);
    long getMaxId();

}

