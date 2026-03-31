package re.edu.service;

import re.edu.model.Task;
import re.edu.model.dto.PageResponse;
import re.edu.model.dto.TaskQueryAdvancedRequest;
import re.edu.model.dto.TaskQueryBasicRequest;


import java.util.List;
import java.util.Map;

public interface TaskService {
    List<Task> findAll();
    Task findById(long id);
    Task save(Task task);
    Task update(long id, Task task);
    Task patch(long id, Map<String, Object> fields);
    Task delete(long id);
    PageResponse<Task> queryAdvanced(TaskQueryAdvancedRequest req);
    PageResponse<Task> queryBasic(TaskQueryBasicRequest req);
}
