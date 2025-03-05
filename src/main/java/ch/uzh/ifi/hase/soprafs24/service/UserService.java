package ch.uzh.ifi.hase.soprafs24.service;

import ch.uzh.ifi.hase.soprafs24.constant.UserStatus;
import ch.uzh.ifi.hase.soprafs24.entity.User;
import ch.uzh.ifi.hase.soprafs24.repository.UserRepository;
import ch.uzh.ifi.hase.soprafs24.rest.dto.UserPostDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * User Service
 * This class is the "worker" and responsible for all functionality related to
 * the user
 * (e.g., it creates, modifies, deletes, finds). The result will be passed back
 * to the caller.
 */
@Service
@Transactional
public class UserService {

  private final Logger log = LoggerFactory.getLogger(UserService.class);

  private final UserRepository userRepository;

  @Autowired
  public UserService(@Qualifier("userRepository") UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  public List<User> getUsers() {
    return this.userRepository.findAll();
  }

  public User createUser(User newUser) {
    newUser.setToken(UUID.randomUUID().toString());
    newUser.setStatus(UserStatus.OFFLINE); // this one should not be online !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
    checkIfUserExists(newUser);
    newUser.setCreationDate(newUser.getCreationDate() != null ? newUser.getCreationDate() : new Date()); // Ensure non-null creationDate

    // saves the given entity but data is only persisted in the database once
    // flush() is called
    newUser = userRepository.save(newUser);
    userRepository.flush();

    log.debug("Created Information for User: {}", newUser);
    return newUser;
  }

  /**
   * This is a helper method that will check the uniqueness criteria of the
   * username and the name
   * defined in the User entity. The method will do nothing if the input is unique
   * and throw an error otherwise.
   *
   * @param userToBeCreated
   * @throws org.springframework.web.server.ResponseStatusException
   * @see User
   */
  private void checkIfUserExists(User userToBeCreated) {
    User userByUsername = userRepository.findByUsername(userToBeCreated.getUsername());
    User userByName = userRepository.findByName(userToBeCreated.getName());

    String baseErrorMessage = "The %s provided %s not unique. Therefore, the user could not be created!";
    if (userByUsername != null && userByName != null) {
      throw new ResponseStatusException(HttpStatus.CONFLICT,
          String.format(baseErrorMessage, "username and the name", "are"));
    } else if (userByUsername != null) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, String.format(baseErrorMessage, "username", "is"));
    } else if (userByName != null) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, String.format(baseErrorMessage, "name", "is"));
    }
  }

    public User authenticateUser(String username, String password) {
        User user = userRepository.findByUsername(username);

        if (user == null || !user.getPassword().equals(password)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password.");
        }

        user.setStatus(UserStatus.ONLINE); // Update status to ONLINE after login
        return userRepository.saveAndFlush(user);
    }
        // the problem is somewhere here for now showing on/offline //remove line 99 to always be online once logged in
    public void logoutUser(Long userId) {
        User user = findById(userId);
        user.setStatus(UserStatus.OFFLINE);
        userRepository.saveAndFlush(user);
    }
  //find by id method so it can open in s2

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User with ID " + id + " not found."
                ));}



    public void setBirthday(Long userId, Date date) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setBirthday(date);
    }



    public User findByToken(String token) {
        return userRepository.findByToken(token) // Returns Optional<User>
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token"));
    }



    public User updateUser(Long id, User userInput, User authenticatedUser) {
      if (!authenticatedUser.getId().equals(id)) {
          throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "You can only edit your own profile."); //editing profile in general
      }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));


      if (userInput.getUsername() != null && !userInput.getUsername().equals(user.getUsername())){
          User existingUser = userRepository.findByUsername(userInput.getUsername());
          if (existingUser != null) {
              throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken"); //editing name
          }
          user.setUsername(userInput.getUsername());
      }


        if (userInput.getBirthday() != null) {
            user.setBirthday(userInput.getBirthday()); // update birthday
        }

        userRepository.saveAndFlush(user); // flush
        return user;
    }




}
