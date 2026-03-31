package re.edu.repository.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import re.edu.model.Priority;
import re.edu.model.Task;
import re.edu.repository.TaskRepository;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
@Repository
public class TaskRepositoryImpl implements TaskRepository {
        private final List<Task> taskList;

        public TaskRepositoryImpl() {
            this.taskList = new ArrayList<>();
            taskList.add(new Task(1L, "Fix login bug",
                    "Resolve null pointer exception when user logs in",
                    Priority.HIGH, 1L));

            taskList.add(new Task(2L, "Update UI",
                    "Redesign dashboard layout for better UX",
                    Priority.MEDIUM, 2L));

            taskList.add(new Task(3L, "Write unit tests",
                    "Add unit tests for TaskService class",
                    Priority.LOW, 3L));

            taskList.add(new Task(4L, "Optimize database",
                    "Improve query performance for task retrieval",
                    Priority.HIGH, 1L));

            taskList.add(new Task(5L, "Email notification",
                    "Implement email notifications for overdue tasks",
                    Priority.MEDIUM, 1L));

            taskList.add(new Task(6L, "Add logging",
                    "Integrate SLF4J logging into service layer",
                    Priority.LOW, 1L));

            taskList.add(new Task(7L, "Refactor code",
                    "Refactor TaskController to reduce duplication",
                    Priority.MEDIUM, 2L));

            taskList.add(new Task(8L, "Security audit",
                    "Review authentication and authorization logic",
                    Priority.HIGH, 2L));

            taskList.add(new Task(9L, "API documentation",
                    "Write Swagger documentation for all endpoints",
                    Priority.LOW, 3L));

            taskList.add(new Task(10L, "Deploy to server",
                    "Deploy latest build to production environment",
                    Priority.HIGH, 3L));


        }

        @Override
        public List<Task> findAll() {
            return taskList;
        }

        @Override
        public Optional<Task> findById(long id) {
            return taskList.stream().filter(task -> task.getId().equals(id))
                    .findFirst();
        }

        @Override
        public Optional<Task> findByTitle(String title) {
            return taskList.stream()
                    .filter(t -> t.getTitle().equalsIgnoreCase(title))
                    .findFirst();
        }


        @Override
        public Task save(Task task) {
            task.setId(getMaxId() + 1);
            taskList.add(task);
            return task;
        }

        @Override
        public Task update(long id, Task task) {
            Task oldTask = findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
            oldTask.setTitle(task.getTitle());
            oldTask.setDescription(task.getDescription());
            oldTask.setPriority(task.getPriority());
            oldTask.setAssignedTo(task.getAssignedTo());
            return oldTask;
        }

        @Override
        public Task patch(long id, Map<String, Object> fields) {
            Task old = findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));

            fields.forEach((k, v) -> {
                switch (k) {
                    case "title" -> old.setTitle((String) v);
                    case "description" -> old.setDescription((String) v);
                    case "priority" -> old.setPriority(Priority.valueOf(v.toString().toUpperCase()));
                    case "assignedTo" -> old.setAssignedTo((Long) v);
                    default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid field: " + k);
                }
            });

            return old;
        }

        @Override
        public Task delete(long id) {
            Task oldTask = findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
            taskList.remove(oldTask);
            return oldTask;
        }

        @Override
        public long getMaxId() {
            return taskList.stream()
                    .mapToLong(Task::getId).max().orElse(0L);
        }


    }



