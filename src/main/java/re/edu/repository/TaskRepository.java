package re.edu.repository;

import re.edu.model.Task;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface TaskRepository {
    List<Task> findAll();
    Optional<Task> findById(long id);
    Optional<Task> findByTitle(String title);
    Task save(Task task);
    Task update(long id, Task task);
    Task patch(long id, Map<String, Object> fields);
    Task delete(long id);
    long getMaxId();

}

