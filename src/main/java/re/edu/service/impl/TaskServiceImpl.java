package re.edu.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import re.edu.model.Task;
import re.edu.model.dto.PageResponse;
import re.edu.model.dto.UserQueryAdvancedRequest;
import re.edu.model.dto.UserQueryBasicRequest;
import re.edu.repository.TaskRepository;
import re.edu.repository.UserRepository;
import re.edu.service.TaskService;

import java.util.List;
import java.util.Map;
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepo;
    private final UserRepository userRepo;

    @Override
    public List<Task> findAll() {
        return List.of();
    }

    @Override
    public Task findById(long id) {
        return null;
    }

    @Override
    public Task save(Task task) {
        userRepo.findById(task.getAssignedTo()).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found with id: " + task.getAssignedTo()));
        return taskRepo.save(task);
    }


    @Override
    public Task update(long id, Task task) {
        return null;
    }

    @Override
    public Task patch(long id, Map<String, Object> fields) {
        return null;
    }

    @Override
    public Task delete(long id) {
        return null;
    }

    @Override
    public PageResponse<Task> queryAdvanced(UserQueryAdvancedRequest req) {
        return null;
    }

    @Override
    public PageResponse<Task> queryBasic(UserQueryBasicRequest req) {
        return null;
    }
}
