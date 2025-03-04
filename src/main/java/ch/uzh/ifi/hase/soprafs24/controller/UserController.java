package ch.uzh.ifi.hase.soprafs24.controller;

import ch.uzh.ifi.hase.soprafs24.constant.UserStatus;
import ch.uzh.ifi.hase.soprafs24.entity.User;
import ch.uzh.ifi.hase.soprafs24.rest.dto.UserGetDTO;
import ch.uzh.ifi.hase.soprafs24.rest.dto.UserPostDTO;
import ch.uzh.ifi.hase.soprafs24.rest.dto.UserPutDTO;
import ch.uzh.ifi.hase.soprafs24.rest.mapper.DTOMapper;
import ch.uzh.ifi.hase.soprafs24.service.UserService;
import ch.uzh.ifi.hase.soprafs24.exceptions.UserAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * User Controller
 * This class is responsible for handling all REST requests related to the user.
 * The controller receives the request, delegates execution to the UserService,
 * and returns the result.
 */
@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }



    //added mapping for users so the user can look at the required list in s2 (who online and not)
    @GetMapping("/users")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public List<UserGetDTO> getUsers(@RequestHeader("Authorization") String authorizationHeader) {
        // Validate authorization header format
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or invalid authorization header");
        }
        // Extract and validate token using existing service method
        String token = authorizationHeader.substring(7);
        userService.findByToken(token); // Throws UNAUTHORIZED if invalid

        return userService.getUsers().stream()
                .map(user -> DTOMapper.INSTANCE.convertEntityToUserGetDTO(user))
                .collect(Collectors.toList());
    }

    @GetMapping("/users/{id}")
    public UserGetDTO getUserById(@PathVariable("id") Long id, @RequestHeader("Authorization") String token) {

        String authToken = token.replace("Bearer ", "");
        User authenticatedUser = userService.findByToken(authToken);   //JWT

        User user = userService.findById(id);
        return DTOMapper.INSTANCE.convertEntityToUserGetDTO(user);

    }
    // this one returns DTO user element that frontend expects when looking for user by id(s2)

// trying to fix "an error occurred while posting the data"
    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public UserGetDTO loginUser(@RequestBody UserPostDTO userPostDTO) {
        User authenticatedUser = userService.authenticateUser(
                userPostDTO.getUsername(),
                userPostDTO.getPassword()
        );

        return DTOMapper.INSTANCE.convertEntityToUserGetDTO(authenticatedUser);
    }
// trying to fix "an error occurred while posting the data"

    @PostMapping ("/users")
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public UserGetDTO createUser(@RequestBody UserPostDTO userPostDTO) {
        User userInput = DTOMapper.INSTANCE.convertUserPostDTOtoEntity(userPostDTO);

        try {
            User createdUser = userService.createUser(userInput);
            UserGetDTO responseDTO = DTOMapper.INSTANCE.convertEntityToUserGetDTO(createdUser);

            // Explicitly set token in the response DTO
            responseDTO.setToken(createdUser.getToken());
            return responseDTO;
        }
        catch (UserAlreadyExistsException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
    }


    @PostMapping("/logout/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public void logoutUser(@PathVariable("userId") Long userId) {
        userService.logoutUser(userId);
    }


    @PutMapping("/users/{id}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public UserGetDTO updateUser(@PathVariable("id") Long id, @RequestBody UserPutDTO userPutDTO,
                                 @RequestHeader("Authorization") String token) {
        System.out.println("PUT request received for user ID: " + id); // Debugging

        String authToken = token.replace("Bearer ", "");  //extract token from header and get auth user
        User authenticatedUser = userService.findByToken(authToken);   //JWT

        User userInput = DTOMapper.INSTANCE.convertUserPutDTOtoEntity(userPutDTO);
        User updatedUser = userService.updateUser(id, userInput, authenticatedUser);

        return DTOMapper.INSTANCE.convertEntityToUserGetDTO(updatedUser);
    }




}
