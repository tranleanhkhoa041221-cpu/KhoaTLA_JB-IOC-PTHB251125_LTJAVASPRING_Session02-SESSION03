package re.edu.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import re.edu.model.Course;
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class EnrollmentDetail {
    private Long id;
    private String studentName;
    private Course course;
}
