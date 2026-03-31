package re.edu.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import re.edu.model.Course;
import re.edu.model.CourseStatus;
import re.edu.model.dto.CourseQueryAdvancedRequest;
import re.edu.model.dto.CourseQueryBasicRequest;
import re.edu.model.dto.PageResponse;
import re.edu.repository.CourseRepository;
import re.edu.repository.UserRepository;
import re.edu.service.CourseService;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {
        private final CourseRepository courseRepo;
        private final UserRepository userRepo;

        private static final List<String> VALID_FIELDS =
                List.of("id", "title", "status", "instructorId");

        private static final List<String> VALID_DIRECTIONS =
                List.of("asc", "desc");

        private static final List<String> VALID_STATUS =
                Arrays.stream(CourseStatus.values())
                        .map(Enum::name)
                        .map(String::toLowerCase)
                        .toList();

        private static final List<String> PATCH_FIELDS =
                List.of("title", "status", "instructorId");


        private void validateCourse(Course course, Long excludeId) {

            if (course.getTitle() == null || course.getTitle().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title cannot be blank");
            }

            if (course.getStatus() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status cannot be null");
            }

            if (!VALID_STATUS.contains(course.getStatus().name().toLowerCase())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid status: " + course.getStatus() +
                                ". Valid status: " + VALID_STATUS
                );
            }

            if (course.getInstructorId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "InstructorId cannot be null");
            }

            userRepo.findById(course.getInstructorId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Instructor not found with id: " + course.getInstructorId()
                    ));

            courseRepo.findByTitle(course.getTitle()).ifPresent(c -> {
                if (!c.getId().equals(excludeId)) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Course title already exists"
                    );
                }
            });
        }


        private String getFieldValue(Course c, String field) {
            return switch (field) {
                case "id" -> String.valueOf(c.getId());
                case "title" -> c.getTitle();
                case "status" -> c.getStatus().name();
                case "instructorId" -> String.valueOf(c.getInstructorId());
                default -> "";
            };
        }

        private Comparator<Course> getComparator(String field, String direction) {
            Comparator<Course> c = switch (field) {
                case "id" -> Comparator.comparing(Course::getId);
                case "title" -> Comparator.comparing(Course::getTitle);
                case "status" -> Comparator.comparing(Course::getStatus);
                case "instructorid" -> Comparator.comparing(Course::getInstructorId);
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort field");
            };
            return direction.equals("desc") ? c.reversed() : c;
        }

        private PageResponse<Course> toPageResponse(List<Course> result, Integer page, Integer size) {

            int p = (page == null || page <= 0) ? 1 : page;
            int s = (size == null || size <= 0) ? (result.isEmpty() ? 1 : result.size()) : size;

            long total = result.size();
            int totalPages = (int) Math.ceil((double) total / s);

            if (p > totalPages && totalPages != 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page exceeds total pages");
            }

            List<Course> content = result.stream()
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
        public Course save(Course course) {
            validateCourse(course, null);
            return courseRepo.save(course);
        }

        @Override
        public Course update(long id, Course course) {
            validateCourse(course, id);
            return courseRepo.update(id, course);
        }

        @Override
        public Course delete(long id) {
            return courseRepo.delete(id);
        }

        @Override
        public Course findById(long id) {
            return courseRepo.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Course not found"
                    ));
        }

        @Override
        public List<Course> findAll() {
            return courseRepo.findAll();
        }


        @Override
        public Course patch(long id, Map<String, Object> fields) {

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

                courseRepo.findByTitle(title)
                        .ifPresent(c -> {
                            if (!c.getId().equals(id)) {
                                throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Course title already exists"
                                );
                            }
                        });
            }

            if (fields.containsKey("status")) {
                try {
                    CourseStatus.valueOf(fields.get("status").toString().trim().toUpperCase());
                } catch (Exception e) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid status: " + fields.get("status") +
                                    ". Valid status: " + Arrays.toString(CourseStatus.values())
                    );
                }
            }

            if (fields.containsKey("instructorId")) {
                long instructorId = Long.valueOf(fields.get("instructorId").toString());


                userRepo.findById(instructorId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Instructor not found with id: " + instructorId
                        ));
            }

            return courseRepo.patch(id, fields);
        }


        @Override
        public PageResponse<Course> queryBasic(CourseQueryBasicRequest req) {

            List<Course> result = courseRepo.findAll();

            if (req.getStatus() != null && !req.getStatus().isBlank()) {
                CourseStatus status;
                try {
                    status = CourseStatus.valueOf(req.getStatus().trim().toUpperCase());
                } catch (Exception e) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid status: " + req.getStatus() +
                                    ". Valid status: " + Arrays.toString(CourseStatus.values())
                    );
                }

                result = result.stream()
                        .filter(c -> c.getStatus() == status)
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
                        .filter(c -> {
                            String value = getFieldValue(c, field).toLowerCase();
                            return isContain ? value.contains(keyword) : value.equals(keyword);
                        })
                        .toList();

                if (result.isEmpty()) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No course found");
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
        public PageResponse<Course> queryAdvanced(CourseQueryAdvancedRequest req) {

            if (req.getPage() == null || req.getSize() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page & size required");
            }

            if (req.getPage() <= 0 || req.getSize() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page & size must be > 0");
            }

            List<Course> result = courseRepo.findAll();


            if (req.getStatus() != null && !req.getStatus().isEmpty()) {

                List<CourseStatus> statuses = req.getStatus().stream()
                        .map(s -> {
                            try {
                                return CourseStatus.valueOf(s.trim().toUpperCase());
                            } catch (Exception e) {
                                throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Invalid status: " + s +
                                                ". Valid status: " + Arrays.toString(CourseStatus.values())
                                );
                            }
                        })
                        .toList();

                result = result.stream()
                        .filter(c -> statuses.contains(c.getStatus()))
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
                        .filter(c -> {

                            if (isAll) {
                                return keywords.stream().allMatch(k ->
                                        fields.stream().anyMatch(f -> {
                                            String value = getFieldValue(c, f).toLowerCase();
                                            return isContain ? value.contains(k) : value.equals(k);
                                        })
                                );
                            }

                            return keywords.stream().anyMatch(k ->
                                    fields.stream().anyMatch(f -> {
                                        String value = getFieldValue(c, f).toLowerCase();
                                        return isContain ? value.contains(k) : value.equals(k);
                                    })
                            );
                        })
                        .toList();
            }

            if (result.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No course found");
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

                Comparator<Course> comparator = null;

                for (int i = 0; i < sortFields.size(); i++) {

                    String f = sortFields.get(i);
                    String d = sortDirs.get(i);

                    Comparator<Course> c = getComparator(f, d);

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


