package re.edu.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import re.edu.model.*;
import re.edu.model.dto.ApiResponse;
import re.edu.model.dto.PageResponse;
import re.edu.model.dto.UserQueryAdvancedRequest;
import re.edu.model.dto.UserQueryBasicRequest;
import re.edu.service.UserService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping
    public ResponseEntity<?> findAll() {

        List<User> lists = userService.findAll();
        if (lists.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return new ResponseEntity<>(ApiResponse.ok("List result", lists), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable long id) {
        try {
            User user = userService.findById(id);
            return new ResponseEntity<>(ApiResponse.ok("User found", user), HttpStatus.OK);
        } catch (ResponseStatusException e) {
            return new ResponseEntity<>(ApiResponse.error(e.getReason()), e.getStatusCode());
        }
    }

    @PostMapping
    public ResponseEntity<?> save(@RequestBody User user) {
        try {
            User saveuser = userService.save(user);
            return new ResponseEntity<>(ApiResponse.ok("User saved", saveuser), HttpStatus.CREATED);

        } catch (ResponseStatusException e) {
            return new ResponseEntity<>(ApiResponse.error(e.getReason()), e.getStatusCode());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable long id, @RequestBody User user) {
        try {
            User updateuser = userService.update(id, user);
            return new ResponseEntity<>(ApiResponse.ok("User updated", updateuser), HttpStatus.OK);
        } catch (ResponseStatusException e) {
            return new ResponseEntity<>(ApiResponse.error(e.getReason()), e.getStatusCode());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable long id) {
        try {
            User deleteuser = userService.delete(id);
            return new ResponseEntity<>(ApiResponse.ok("User deleted", deleteuser), HttpStatus.OK);
        } catch (ResponseStatusException e) {
            return new ResponseEntity<>(ApiResponse.error(e.getReason()), e.getStatusCode());
        }
    }

    @PostMapping("/query-advanced")
    public ResponseEntity<?> queryAdvanced(@RequestBody UserQueryAdvancedRequest req) {
        try {
            PageResponse<User> result = userService.queryAdvanced(req);
            return new ResponseEntity<>(ApiResponse.ok("Query success", result), HttpStatus.OK);


        } catch (ResponseStatusException e) {
            return new ResponseEntity<>(ApiResponse.error(e.getReason()), e.getStatusCode());
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> patch(@PathVariable long id, @RequestBody Map<String, Object> fields) {
        try {
            User patchedUser = userService.patch(id, fields);
            return new ResponseEntity<>(ApiResponse.ok("User patched", patchedUser), HttpStatus.OK);

        } catch (ResponseStatusException e) {
            return new ResponseEntity<>(ApiResponse.error(e.getReason()), e.getStatusCode());
        }
    }

    @PostMapping("/query-basic")
    public ResponseEntity<?> queryBasic(@RequestBody UserQueryBasicRequest req) {
        try {
            PageResponse<User> result = userService.queryBasic(req);
            return new ResponseEntity<>(ApiResponse.ok("Query success", result), HttpStatus.OK);


        } catch (ResponseStatusException e) {
            return new ResponseEntity<>(ApiResponse.error(e.getReason()), e.getStatusCode());
        }


    }
}

