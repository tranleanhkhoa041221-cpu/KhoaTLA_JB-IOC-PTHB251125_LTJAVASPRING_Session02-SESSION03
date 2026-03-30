package re.edu.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import re.edu.model.*;
import re.edu.model.dto.PageResponse;
import re.edu.model.dto.UserQueryAdvancedRequest;
import re.edu.model.dto.UserQueryBasicRequest;
import re.edu.repository.UserRepository;
import re.edu.service.UserService;

import java.util.*;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
        private final UserRepository repo;

        private static final List<String> VALID_FIELDS = List.of("id", "username", "email", "role");
        private static final List<String> VALID_DIRECTIONS = List.of("asc", "desc");
        private static final List<String> PATCH_FIELDS = List.of("username", "email", "role");


        private void validateUser(User user, Long excludeId) {

            if (user.getUsername() == null || user.getUsername().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username cannot be blank");
            }
            if (user.getEmail() == null || user.getEmail().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email cannot be blank");
            }
            if (user.getRole() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role cannot be null");
            }

            repo.findByUsername(user.getUsername()).ifPresent(u -> {
                if (!u.getId().equals(excludeId)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
                }
            });

            repo.findByEmail(user.getEmail()).ifPresent(u -> {
                if (!u.getId().equals(excludeId)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
                }
            });
        }

        private String getFieldValue(User u, String field) {
            return switch (field) {
                case "id" -> String.valueOf(u.getId());
                case "username" -> u.getUsername();
                case "email" -> u.getEmail();
                case "role" -> u.getRole().name();
                default -> "";
            };
        }

        private Comparator<User> getComparator(String field, String direction) {
            Comparator<User> c = switch (field) {
                case "id" -> Comparator.comparing(User::getId);
                case "username" -> Comparator.comparing(User::getUsername);
                case "email" -> Comparator.comparing(User::getEmail);
                case "role" -> Comparator.comparing(User::getRole);
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort field");
            };
            return direction.equals("desc") ? c.reversed() : c;
        }

        private PageResponse<User> toPageResponse(List<User> result, Integer page, Integer size) {

            int p = (page == null || page <= 0) ? 1 : page;
            int s = (size == null || size <= 0) ? (result.isEmpty() ? 1 : result.size()) : size;

            long total = result.size();
            int totalPages = (int) Math.ceil((double) total / s);

            if (p > totalPages && totalPages != 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page exceeds total pages");
            }

            List<User> content = result.stream()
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
        public List<User> findAll() {
            return repo.findAll();
        }

        @Override
        public User findById(long id) {
            return repo.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        }

        @Override
        public User save(User user) {
            validateUser(user, null);
            return repo.save(user);
        }

        @Override
        public User update(long id, User user) {
            validateUser(user, id);
            return repo.update(id, user);
        }

        @Override
        public User delete(long id) {
            return repo.delete(id);
        }


        @Override
        public User patch(long id, Map<String, Object> fields) {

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

            if (fields.containsKey("username")) {
                String username = fields.get("username").toString();
                if (username.isBlank()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username cannot be blank");
                }

                repo.findByUsername(username)
                        .ifPresent(u -> {
                            if (!u.getId().equals(id)) {
                                throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
                            }
                        });
            }

            if (fields.containsKey("email")) {
                String email = fields.get("email").toString();
                if (email.isBlank()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email cannot be blank");
                }

                repo.findByEmail(email)
                        .ifPresent(u -> {
                            if (!u.getId().equals(id)) {
                                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
                            }
                        });
            }

            if (fields.containsKey("role")) {
                try {
                    Role.valueOf(fields.get("role").toString().trim().toUpperCase());
                } catch (Exception e) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid role: " + fields.get("role") +
                                    ". Valid roles: " + Arrays.toString(Role.values())
                    );
                }
            }

            return repo.patch(id, fields);
        }



        @Override
        public PageResponse<User> queryBasic(UserQueryBasicRequest req) {

            List<User> result = repo.findAll();

            if (req.getRole() != null && !req.getRole().isBlank()) {
                Role role;
                try {
                    role = Role.valueOf(req.getRole().trim().toUpperCase());
                } catch (Exception e) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid role: " + req.getRole() +
                                    ". Valid roles: " + Arrays.toString(Role.values())
                    );
                }

                result = result.stream()
                        .filter(u -> u.getRole() == role)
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
                        .filter(u -> {
                            String value = getFieldValue(u, field).toLowerCase();
                            return isContain ? value.contains(keyword) : value.equals(keyword);
                        })
                        .toList();

                if (result.isEmpty()) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No user found");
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

                result = result.stream().sorted(getComparator(f, d)).toList();
            }

            return toPageResponse(result, req.getPage(), req.getSize());
        }


        @Override
        public PageResponse<User> queryAdvanced(UserQueryAdvancedRequest req) {

            if (req.getPage() == null || req.getSize() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page & size required");
            }

            if (req.getPage() <= 0 || req.getSize() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page & size must be > 0");
            }

            List<User> result = repo.findAll();

            if (req.getRoles() != null && !req.getRoles().isEmpty()) {

                List<Role> roles = req.getRoles().stream()
                        .map(r -> {
                            try {
                                return Role.valueOf(r.trim().toUpperCase());
                            } catch (Exception e) {
                                throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Invalid role: " + r +
                                                ". Valid roles: " + Arrays.toString(Role.values())
                                );
                            }
                        })
                        .toList();

                result = result.stream()
                        .filter(u -> roles.contains(u.getRole()))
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
                        .filter(u -> {

                            if (isAll) {
                                return keywords.stream().allMatch(k ->
                                        fields.stream().anyMatch(f -> {
                                            String value = getFieldValue(u, f).toLowerCase();
                                            return isContain ? value.contains(k) : value.equals(k);
                                        })
                                );
                            }

                            return keywords.stream().anyMatch(k ->
                                    fields.stream().anyMatch(f -> {
                                        String value = getFieldValue(u, f).toLowerCase();
                                        return isContain ? value.contains(k) : value.equals(k);
                                    })
                            );
                        })
                        .toList();
            }

            if (result.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No user found");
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

                Comparator<User> comparator = null;

                for (int i = 0; i < sortFields.size(); i++) {

                    String f = sortFields.get(i);
                    String d = sortDirs.get(i);

                    Comparator<User> c = getComparator(f, d);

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
