package re.edu.repository.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import re.edu.model.Instructor;
import re.edu.repository.InstructorRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
@Repository
public class InstructorRepositoryImpl implements InstructorRepository {
        private final List<Instructor> instructorList;

        public InstructorRepositoryImpl() {
            this.instructorList = new ArrayList<>();
            instructorList.add(new Instructor(1L, "Nguyen Van A", "a.nguyen@example.com"));
            instructorList.add(new Instructor(2L, "Tran Thi B", "b.tran@example.com"));
            instructorList.add(new Instructor(3L, "Le Van C", "c.le@example.com"));
        }

        @Override
        public List<Instructor> findAll() {
            return instructorList;
        }

        @Override
        public Optional<Instructor> findById(long id) {
            return instructorList.stream()
                    .filter(i -> i.getId().equals(id))
                    .findFirst();
        }
        @Override
        public Optional<Instructor> findByName(String name) {
            return instructorList.stream()
                    .filter(i -> i.getName().equalsIgnoreCase(name))
                    .findFirst();
        }

        @Override
        public Optional<Instructor> findByEmail(String email) {
            return instructorList.stream()
                    .filter(i -> i.getEmail().equalsIgnoreCase(email))
                    .findFirst();
        }

        @Override
        public Instructor save(Instructor instructor) {
            instructor.setId(getMaxId() + 1);
            instructorList.add(instructor);
            return instructor;
        }

        @Override
        public Instructor update(long id, Instructor instructor) {
            Instructor old = findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Instructor not found"));

            old.setName(instructor.getName());
            old.setEmail(instructor.getEmail());

            return old;
        }

        @Override
        public Instructor patch(long id, Map<String, Object> fields) {
            Instructor old = findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Instructor not found"));

            fields.forEach((k, v) -> {
                switch (k) {
                    case "name" -> old.setName((String) v);
                    case "email" -> old.setEmail((String) v);
                    default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid field: " + k);
                }
            });

            return old;
        }

        @Override
        public Instructor delete(long id) {
            Instructor old = findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Instructor not found"));
            instructorList.remove(old);
            return old;
        }

        @Override
        public long getMaxId() {
            return instructorList.stream()
                    .mapToLong(Instructor::getId)
                    .max()
                    .orElse(0L);
        }
    }
