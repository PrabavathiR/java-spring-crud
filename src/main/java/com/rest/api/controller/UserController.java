
package com.rest.api.controller;

import com.rest.api.model.User;
import com.rest.api.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/users")
public class UserController {

  private static final Logger logger =
          LoggerFactory.getLogger(UserController.class);

  @Autowired
  private UserRepository userRepository;

  // GET - Fetch all users
  @GetMapping
  public List<User> getAllUsers() {

    logger.info("Fetching all users - API request started and request received");


    return userRepository.findAll();
  }

  // GET - Fetch user by ID
  @GetMapping("/{id}")
  public ResponseEntity<User> getUserById(@PathVariable Long id) {

    logger.info("Fetching user with ID: {}", id);

    Optional<User> user = userRepository.findById(id);

    return user.map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
  }

  // POST - Create a new user
  @PostMapping
  public User createUser(@RequestBody User user) {

    logger.info("Creating a new user");

    return userRepository.save(user);
  }

  // PUT - Update complete user details
  @PutMapping("/{id}")
  public ResponseEntity<User> updateUser(
          @PathVariable Long id,
          @RequestBody User userDetails) {

    logger.info("Updating user with ID: {}", id);

    Optional<User> user = userRepository.findById(id);

    if (user.isPresent()) {

      User existingUser = user.get();

      existingUser.setName(userDetails.getName());
      existingUser.setEmail(userDetails.getEmail());

      User updatedUser = userRepository.save(existingUser);

      return ResponseEntity.ok(updatedUser);

    } else {

      return ResponseEntity.notFound().build();
    }
  }

  // PATCH - Partially update user details
  @PatchMapping("/{id}")
  public ResponseEntity<User> patchUser(
          @PathVariable Long id,
          @RequestBody Map<String, Object> updates) {

    logger.info("Partially updating user with ID: {}", id);

    Optional<User> user = userRepository.findById(id);

    if (user.isEmpty()) {
      return ResponseEntity.notFound().build();
    }

    if (updates == null || updates.isEmpty()) {
      return ResponseEntity.badRequest().build();
    }

    User existingUser = user.get();

    for (String field : updates.keySet()) {

      Object value = updates.get(field);

      if (!(value instanceof String) || ((String) value).isBlank()) {
        return ResponseEntity.badRequest().build();
      }

      switch (field) {

        case "name":
          existingUser.setName((String) value);
          break;

        case "email":
          existingUser.setEmail((String) value);
          break;

        default:
          logger.warn("Invalid PATCH field: {}", field);
          return ResponseEntity.badRequest().build();
      }
    }

    User updatedUser = userRepository.save(existingUser);

    logger.info("User partially updated successfully: {}", id);

    return ResponseEntity.ok(updatedUser);
  }

  // DELETE - Delete user by ID
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteUser(@PathVariable Long id) {

    logger.info("Deleting user with ID: {}", id);

    Optional<User> user = userRepository.findById(id);

    if (user.isPresent()) {

      userRepository.delete(user.get());

      return ResponseEntity.noContent().build();

    } else {

      return ResponseEntity.notFound().build();
    }
  }
}
