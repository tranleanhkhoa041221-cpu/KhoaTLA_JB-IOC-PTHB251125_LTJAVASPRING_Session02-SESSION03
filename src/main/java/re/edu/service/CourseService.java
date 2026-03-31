package re.edu.service;



import re.edu.model.Course;
import re.edu.model.dto.CourseQueryAdvancedRequest;
import re.edu.model.dto.CourseQueryBasicRequest;
import re.edu.model.dto.PageResponse;

import java.util.List;
import java.util.Map;

public interface CourseService {
    List<Course> findAll();
    Course findById(long id);
    Course save(Course course);
    Course update(long id, Course course);
    Course patch(long id, Map<String, Object> fields);
    Course delete(long id);
    PageResponse<Course> queryAdvanced(CourseQueryAdvancedRequest req);
    PageResponse<Course> queryBasic(CourseQueryBasicRequest req);
}
