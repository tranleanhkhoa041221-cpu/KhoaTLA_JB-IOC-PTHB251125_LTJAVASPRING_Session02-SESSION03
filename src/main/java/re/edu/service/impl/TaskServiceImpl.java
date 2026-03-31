package re.edu.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import re.edu.model.Priority;
import re.edu.model.Task;
import re.edu.model.dto.*;
import re.edu.repository.TaskRepository;
import re.edu.repository.UserRepository;
import re.edu.service.TaskService;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {
        private final TaskRepository taskRepo;
        private final UserRepository userRepo;

        private static final List<String> VALID_FIELDS =
                List.of("id", "title", "description", "priority", "assignedto");

        private static final List<String> VALID_DIRECTIONS =
                List.of("asc", "desc");

        private static final List<String> PATCH_FIELDS =
                List.of("title", "description", "priority", "assignedTo");



        private void validateTask(Task task, Long excludeId) {

            if (task.getTitle() == null || task.getTitle().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title cannot be blank");
            }

            if (task.getDescription() == null || task.getDescription().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Description cannot be blank");
            }

            if (task.getPriority() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Priority cannot be null");
            }

            if (task.getAssignedTo() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "assignedTo cannot be null");
            }

            userRepo.findById(task.getAssignedTo())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Assigned user not found with id: " + task.getAssignedTo()
                    ));

            taskRepo.findByTitle(task.getTitle()).ifPresent(t -> {
                if (!t.getId().equals(excludeId)) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Task title already exists"
                    );
                }
            });
        }


        private String getFieldValue(Task t, String field) {
            return switch (field) {
                case "id" -> String.valueOf(t.getId());
                case "title" -> t.getTitle();
                case "description" -> t.getDescription();
                case "priority" -> t.getPriority().name();
                case "assignedto" -> String.valueOf(t.getAssignedTo());
                default -> "";
            };
        }

        private Comparator<Task> getComparator(String field, String direction) {
            Comparator<Task> c = switch (field) {
                case "id" -> Comparator.comparing(Task::getId);
                case "title" -> Comparator.comparing(Task::getTitle);
                case "description" -> Comparator.comparing(Task::getDescription);
                case "priority" -> Comparator.comparing(Task::getPriority);
                case "assignedto" -> Comparator.comparing(Task::getAssignedTo);
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort field");
            };
            return direction.equals("desc") ? c.reversed() : c;
        }

        private PageResponse<Task> toPageResponse(List<Task> result, Integer page, Integer size) {

            int p = (page == null || page <= 0) ? 1 : page;
            int s = (size == null || size <= 0) ? (result.isEmpty() ? 1 : result.size()) : size;

            long total = result.size();
            int totalPages = (int) Math.ceil((double) total / s);

            if (p > totalPages && totalPages != 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page exceeds total pages");
            }

            List<Task> content = result.stream()
                    .skip((long) (p - 1) * s)
                    .limit(s)
                    .toList();

            return new PageResponse<>(
                    content,
                    p,
                    s,
                    total,
                    totalPages,
                    p < totalPages,
                    p > 1,
                    p == 1,
                    p == totalPages || totalPages == 0
            );
        }



        @Override
        public Task save(Task task) {
            validateTask(task, null);
            return taskRepo.save(task);
        }

        @Override
        public Task update(long id, Task task) {

            taskRepo.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Task not found"
                    ));

            validateTask(task, id);

            return taskRepo.update(id, task);
        }

        @Override
        public Task delete(long id) {
            return taskRepo.delete(id);
        }

        @Override
        public Task findById(long id) {
            return taskRepo.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Task not found"
                    ));
        }

        @Override
        public List<Task> findAll() {
            return taskRepo.findAll();
        }


        @Override
        public Task patch(long id, Map<String, Object> fields) {

            if (fields == null || fields.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No fields provided");
            }

            fields.keySet().stream()
                    .filter(f -> !PATCH_FIELDS.contains(f))
                    .findAny()
                    .ifPresent(f -> {
                        throw new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Invalid field: " + f + ". Valid fields: " + PATCH_FIELDS
                        );
                    });


            if (fields.containsKey("title")) {
                String title = fields.get("title").toString();
                if (title.isBlank()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title cannot be blank");
                }

                taskRepo.findByTitle(title)
                        .ifPresent(t -> {
                            if (!t.getId().equals(id)) {
                                throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Task title already exists"
                                );
                            }
                        });
            }

            if (fields.containsKey("description")) {
                String desc = fields.get("description").toString();
                if (desc.isBlank()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Description cannot be blank");
                }
            }

            if (fields.containsKey("priority")) {
                try {
                    Priority.valueOf(fields.get("priority").toString().trim().toUpperCase());
                } catch (Exception e) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid priority: " + fields.get("priority") +
                                    ". Valid priorities: " + Arrays.toString(Priority.values())
                    );
                }
            }

            if (fields.containsKey("assignedTo")) {
                long assignedTo = Long.parseLong(fields.get("assignedTo").toString());

                userRepo.findById(assignedTo)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Assigned user not found with id: " + assignedTo
                        ));
            }

            return taskRepo.patch(id, fields);
        }

        // ========================= QUERY BASIC =========================

        @Override
        public PageResponse<Task> queryBasic(TaskQueryBasicRequest req) {

            List<Task> result = taskRepo.findAll();

            if (req.getPriority() != null && !req.getPriority().isBlank()) {
                Priority priority;
                try {
                    priority = Priority.valueOf(req.getPriority().trim().toUpperCase());
                } catch (Exception e) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid priority: " + req.getPriority() +
                                    ". Valid priorities: " + Arrays.toString(Priority.values())
                    );
                }

                result = result.stream()
                        .filter(t -> t.getPriority() == priority)
                        .toList();
            }

            if (req.getKeyword() != null && req.getField() != null && req.getCompareType() != null) {

                String field = req.getField().toLowerCase();
                String keyword = req.getKeyword().toLowerCase();
                boolean isContain = req.getCompareType().equalsIgnoreCase("CONTAIN");

                if (!VALID_FIELDS.contains(field)) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid field: " + field +
                                    ". Valid fields: " + VALID_FIELDS
                    );
                }

                result = result.stream()
                        .filter(t -> {
                            String value = getFieldValue(t, field).toLowerCase();
                            return isContain ? value.contains(keyword) : value.equals(keyword);
                        })
                        .toList();

                if (result.isEmpty()) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No task found");
                }
            }


            if (req.getSortField() != null && req.getSortDir() != null) {

                String f = req.getSortField().toLowerCase();
                String d = req.getSortDir().toLowerCase();

                if (!VALID_FIELDS.contains(f)) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid sort field: " + f +
                                    ". Valid fields: " + VALID_FIELDS
                    );
                }

                if (!VALID_DIRECTIONS.contains(d)) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid sort direction: " + d +
                                    ". Valid directions: " + VALID_DIRECTIONS
                    );
                }

                result = result.stream()
                        .sorted(getComparator(f, d))
                        .toList();
            }

            return toPageResponse(result, req.getPage(), req.getSize());
        }


        @Override
        public PageResponse<Task> queryAdvanced(TaskQueryAdvancedRequest req) {

            if (req.getPage() == null || req.getSize() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page & size required");
            }

            if (req.getPage() <= 0 || req.getSize() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page & size must be > 0");
            }

            List<Task> result = taskRepo.findAll();

            if (req.getPriorities() != null && !req.getPriorities().isEmpty()) {

                List<Priority> priorities = req.getPriorities().stream()
                        .map(p -> {
                            try {
                                return Priority.valueOf(p.trim().toUpperCase());
                            } catch (Exception e) {
                                throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Invalid priority: " + p +
                                                ". Valid priorities: " + Arrays.toString(Priority.values())
                                );
                            }
                        })
                        .toList();

                result = result.stream()
                        .filter(t -> priorities.contains(t.getPriority()))
                        .toList();
            }


            if (req.getKeywords() != null && !req.getKeywords().isEmpty()
                    && req.getFields() != null && !req.getFields().isEmpty()) {

                boolean isAll = "ALL".equalsIgnoreCase(req.getMatchType());
                boolean isContain = "CONTAIN".equalsIgnoreCase(req.getCompareType());

                List<String> keywords = req.getKeywords().stream()
                        .map(String::toLowerCase)
                        .toList();

                List<String> fields = req.getFields().stream()
                        .map(String::toLowerCase)
                        .toList();

                fields.stream()
                        .filter(f -> !VALID_FIELDS.contains(f))
                        .findAny()
                        .ifPresent(f -> {
                            throw new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST,
                                    "Invalid field: " + f +
                                            ". Valid fields: " + VALID_FIELDS
                            );
                        });

                result = result.stream()
                        .filter(t -> {

                            if (isAll) {
                                return keywords.stream().allMatch(k ->
                                        fields.stream().anyMatch(f -> {
                                            String value = getFieldValue(t, f).toLowerCase();
                                            return isContain ? value.contains(k) : value.equals(k);
                                        })
                                );
                            }

                            return keywords.stream().anyMatch(k ->
                                    fields.stream().anyMatch(f -> {
                                        String value = getFieldValue(t, f).toLowerCase();
                                        return isContain ? value.contains(k) : value.equals(k);
                                    })
                            );
                        })
                        .toList();
            }

            if (result.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No task found");
            }


            if (req.getSortFields() != null && !req.getSortFields().isEmpty()) {

                if (req.getSortFields().size() != req.getSortDirs().size()) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "sortFields and sortDirs must have the same size"
                    );
                }

                List<String> sortFields = req.getSortFields().stream()
                        .map(String::toLowerCase)
                        .toList();

                List<String> sortDirs = req.getSortDirs().stream()
                        .map(String::toLowerCase)
                        .toList();

                sortFields.stream()
                        .filter(f -> !VALID_FIELDS.contains(f))
                        .findAny()
                        .ifPresent(f -> {
                            throw new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST,
                                    "Invalid sort field: " + f +
                                            ". Valid fields: " + VALID_FIELDS
                            );
                        });

                sortDirs.stream()
                        .filter(d -> !VALID_DIRECTIONS.contains(d))
                        .findAny()
                        .ifPresent(d -> {
                            throw new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST,
                                    "Invalid sort direction: " + d +
                                            ". Valid directions: " + VALID_DIRECTIONS
                            );
                        });

                Comparator<Task> comparator = null;

                for (int i = 0; i < sortFields.size(); i++) {

                    String f = sortFields.get(i);
                    String d = sortDirs.get(i);

                    Comparator<Task> c = getComparator(f, d);

                    if (comparator == null) comparator = c;
                    else comparator = comparator.thenComparing(c);
                }

                if (comparator != null) {
                    result = result.stream().sorted(comparator).toList();
                }
            }

            return toPageResponse(result, req.getPage(), req.getSize());
        }
    }

