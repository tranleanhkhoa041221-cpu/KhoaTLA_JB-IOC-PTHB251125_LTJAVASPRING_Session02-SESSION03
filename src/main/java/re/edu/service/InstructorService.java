package re.edu.service;


import re.edu.model.Instructor;
import re.edu.model.dto.InstructorQueryAdvancedRequest;
import re.edu.model.dto.InstructorQueryBasicRequest;
import re.edu.model.dto.PageResponse;


import java.util.List;
import java.util.Map;

public interface InstructorService {
    List<Instructor> findAll();
    Instructor findById(long id);
    Instructor save(Instructor user);
    Instructor update(long id, Instructor user);
    Instructor patch(long id, Map<String, Object> fields);
    Instructor delete(long id);
    PageResponse<Instructor> queryAdvanced(InstructorQueryAdvancedRequest req);
    PageResponse<Instructor> queryBasic(InstructorQueryBasicRequest req);

}
