package re.edu.repository.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import re.edu.model.Course;
import re.edu.model.CourseStatus;
import re.edu.repository.CourseRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
@Repository
public class CourseRepositoryImpl implements CourseRepository {
    private final List<Course> courseList;

    public CourseRepositoryImpl() {
        this.courseList = new ArrayList<>();
        courseList.add(new Course(1L, "Java Core", CourseStatus.ACTIVE, 1L));
        courseList.add(new Course(2L, "Spring Boot", CourseStatus.ACTIVE, 2L));
        courseList.add(new Course(3L, "Database Design", CourseStatus.INACTIVE, 3L));
        courseList.add(new Course(4L, "ReactJS", CourseStatus.INACTIVE, 4L));



    }

    @Override
    public List<Course> findAll() {
        return courseList;
    }

    @Override
    public Optional<Course> findById(long id) {
        return courseList.stream().filter(course -> course.getId().equals(id))
                .findFirst();
    }

    @Override
    public Optional<Course> findByTitle(String title) {
        return courseList.stream()
                .filter(t -> t.getTitle().equalsIgnoreCase(title))
                .findFirst();
    }


    @Override
    public Course save(Course course) {
        course.setId(getMaxId() + 1);
        courseList.add(course);
        return course;
    }

    @Override
    public Course update(long id, Course course) {
        Course oldCourse = findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        oldCourse.setTitle(course.getTitle());
        oldCourse.setStatus(course.getStatus());
        oldCourse.setInstructorId(course.getInstructorId());
        return oldCourse;
    }

    @Override
    public Course patch(long id, Map<String, Object> fields) {
        Course old = findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));

        fields.forEach((k, v) -> {
            switch (k) {
                case "title" -> old.setTitle((String) v);
                case "status" -> old.setStatus(CourseStatus.valueOf(v.toString().toUpperCase()));
                case "instructorId" -> old.setInstructorId(Long.valueOf(v.toString()));
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid field: " + k);
            }
        });

        return old;
    }

    @Override
    public Course delete(long id) {
        Course oldCourse = findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        courseList.remove(oldCourse);
        return oldCourse;
    }

    @Override
    public long getMaxId() {
        return courseList.stream()
                .mapToLong(Course::getId).max().orElse(0L);
    }


}
