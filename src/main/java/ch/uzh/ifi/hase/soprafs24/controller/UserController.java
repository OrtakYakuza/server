package ch.uzh.ifi.hase.soprafs24.controller;

import ch.uzh.ifi.hase.soprafs24.entity.User;
import ch.uzh.ifi.hase.soprafs24.rest.dto.UserGetDTO;
import ch.uzh.ifi.hase.soprafs24.rest.dto.UserPostDTO;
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
    public List<UserGetDTO> getUsers() {
        return userService.getUsers().stream()
                .map(user -> DTOMapper.INSTANCE.convertEntityToUserGetDTO(user))
                .collect(Collectors.toList());
    }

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
            return DTOMapper.INSTANCE.convertEntityToUserGetDTO(createdUser);
        }
        catch (UserAlreadyExistsException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
    }
}
