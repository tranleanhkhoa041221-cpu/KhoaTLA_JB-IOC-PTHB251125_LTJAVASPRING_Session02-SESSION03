package re.edu.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import re.edu.model.Instructor;
import re.edu.model.dto.InstructorQueryAdvancedRequest;
import re.edu.model.dto.InstructorQueryBasicRequest;
import re.edu.model.dto.PageResponse;
import re.edu.repository.InstructorRepository;
import re.edu.service.InstructorService;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InstructorServiceImpl implements InstructorService {

        private final InstructorRepository repo;

        private static final List<String> VALID_FIELDS =
                List.of("id", "name", "email");

        private static final List<String> VALID_DIRECTIONS =
                List.of("asc", "desc");

        private static final List<String> PATCH_FIELDS =
                List.of("name", "email");


        private void validateInstructor(Instructor instructor, Long excludeId) {

            if (instructor.getName() == null || instructor.getName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name cannot be blank");
            }

            if (instructor.getEmail() == null || instructor.getEmail().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email cannot be blank");
            }

            repo.findByName(instructor.getName()).ifPresent(i -> {
                if (!i.getId().equals(excludeId)) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Instructor name already exists"
                    );
                }
            });

            repo.findByEmail(instructor.getEmail()).ifPresent(i -> {
                if (!i.getId().equals(excludeId)) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Instructor email already exists"
                    );
                }
            });
        }


        private String getFieldValue(Instructor i, String field) {
            return switch (field) {
                case "id" -> String.valueOf(i.getId());
                case "name" -> i.getName();
                case "email" -> i.getEmail();
                default -> "";
            };
        }

        private Comparator<Instructor> getComparator(String field, String direction) {
            Comparator<Instructor> c = switch (field) {
                case "id" -> Comparator.comparing(Instructor::getId);
                case "name" -> Comparator.comparing(Instructor::getName);
                case "email" -> Comparator.comparing(Instructor::getEmail);
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort field");
            };
            return direction.equals("desc") ? c.reversed() : c;
        }

        private PageResponse<Instructor> toPageResponse(List<Instructor> result, Integer page, Integer size) {

            int p = (page == null || page <= 0) ? 1 : page;
            int s = (size == null || size <= 0) ? (result.isEmpty() ? 1 : result.size()) : size;

            long total = result.size();
            int totalPages = (int) Math.ceil((double) total / s);

            if (p > totalPages && totalPages != 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page exceeds total pages");
            }

            List<Instructor> content = result.stream()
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
        public Instructor save(Instructor instructor) {
            validateInstructor(instructor, null);
            return repo.save(instructor);
        }

        @Override
        public Instructor update(long id, Instructor instructor) {
            validateInstructor(instructor, id);

            return repo.update(id, instructor);
        }

        @Override
        public Instructor delete(long id) {
            return repo.delete(id);
        }

        @Override
        public Instructor findById(long id) {
            return repo.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Instructor not found"
                    ));
        }

        @Override
        public List<Instructor> findAll() {
            return repo.findAll();
        }


        @Override
        public Instructor patch(long id, Map<String, Object> fields) {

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


            if (fields.containsKey("name")) {
                String name = fields.get("name").toString();
                if (name.isBlank()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name cannot be blank");
                }

                repo.findByName(name)
                        .ifPresent(i -> {
                            if (!i.getId().equals(id)) {
                                throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Instructor name already exists"
                                );
                            }
                        });
            }

            if (fields.containsKey("email")) {
                String email = fields.get("email").toString();
                if (email.isBlank()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email cannot be blank");
                }

                repo.findByEmail(email)
                        .ifPresent(i -> {
                            if (!i.getId().equals(id)) {
                                throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Instructor email already exists"
                                );
                            }
                        });
            }

            return repo.patch(id, fields);
        }


        @Override
        public PageResponse<Instructor> queryBasic(InstructorQueryBasicRequest req) {

            List<Instructor> result = repo.findAll();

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
                        .filter(i -> {
                            String value = getFieldValue(i, field).toLowerCase();
                            return isContain ? value.contains(keyword) : value.equals(keyword);
                        })
                        .toList();

                if (result.isEmpty()) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No instructor found");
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
        public PageResponse<Instructor> queryAdvanced(InstructorQueryAdvancedRequest req) {

            if (req.getPage() == null || req.getSize() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page & size required");
            }

            if (req.getPage() <= 0 || req.getSize() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page & size must be > 0");
            }

            List<Instructor> result = repo.findAll();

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
                        .filter(i -> {

                            if (isAll) {
                                return keywords.stream().allMatch(k ->
                                        fields.stream().anyMatch(f -> {
                                            String value = getFieldValue(i, f).toLowerCase();
                                            return isContain ? value.contains(k) : value.equals(k);
                                        })
                                );
                            }

                            return keywords.stream().anyMatch(k ->
                                    fields.stream().anyMatch(f -> {
                                        String value = getFieldValue(i, f).toLowerCase();
                                        return isContain ? value.contains(k) : value.equals(k);
                                    })
                            );
                        })
                        .toList();
            }

            if (result.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No instructor found");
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

                Comparator<Instructor> comparator = null;

                for (int i = 0; i < sortFields.size(); i++) {

                    String f = sortFields.get(i);
                    String d = sortDirs.get(i);

                    Comparator<Instructor> c = getComparator(f, d);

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



