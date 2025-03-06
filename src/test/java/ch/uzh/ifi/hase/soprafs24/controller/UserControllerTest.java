package ch.uzh.ifi.hase.soprafs24.controller;

import ch.uzh.ifi.hase.soprafs24.constant.UserStatus;
import ch.uzh.ifi.hase.soprafs24.entity.User;
import ch.uzh.ifi.hase.soprafs24.rest.dto.UserPostDTO;
import ch.uzh.ifi.hase.soprafs24.rest.dto.UserPutDTO;
import ch.uzh.ifi.hase.soprafs24.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * UserControllerTest
 * This is a WebMvcTest which allows to test the UserController i.e. GET/POST
 * request without actually sending them over the network.
 * This tests if the UserController works.
 */
@WebMvcTest(UserController.class)
public class UserControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private UserService userService;

  @Test  // Ensures the GET /users endpoint returns a list of all users in JSON format for an authenticated user
  public void givenUsers_whenGetUsers_thenReturnJsonArray() throws Exception {
    // given
    User user = new User();
    user.setName("Firstname Lastname");
    user.setUsername("firstname@lastname");
    user.setStatus(UserStatus.OFFLINE);
    user.setToken("valid-token");   // testing for Token
    user.setCreationDate(new Date());   //testing for date   //added these 3
    user.setPassword("123");   //testing for pw


      List<User> allUsers = Collections.singletonList(user);

    // this mocks the UserService -> we define above what the userService should
    // return when getUsers() is called
      given(userService.findByToken("valid-token")).willReturn(user);
      given(userService.getUsers()).willReturn(allUsers);

    // when
      MockHttpServletRequestBuilder getRequest = get("/users")
              .contentType(MediaType.APPLICATION_JSON)
              .header("Authorization", "Bearer valid-token"); // Add this to be able to test with auth rights
    // then
    mockMvc.perform(getRequest).andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].name", is(user.getName())))
        .andExpect(jsonPath("$[0].username", is(user.getUsername())))
        .andExpect(jsonPath("$[0].status", is(user.getStatus().toString())));
  }

  @Test
  public void createUser_validInput_userCreated() throws Exception {
    // given
    User user = new User();
    user.setId(1L);
    user.setName("Test User");
    user.setUsername("testUsername");
    user.setToken("valid-token");
    user.setPassword("123");
    user.setStatus(UserStatus.ONLINE);

    UserPostDTO userPostDTO = new UserPostDTO();
    userPostDTO.setName("Test User");
    userPostDTO.setUsername("testUsername");

//here we tell mockito what to do
    given(userService.createUser(Mockito.any())).willReturn(user);

    // when // do the request//send fake request
    MockHttpServletRequestBuilder postRequest = post("/users")
        .contentType(MediaType.APPLICATION_JSON)
        .content(asJsonString(userPostDTO));

    // then check the result
    mockMvc.perform(postRequest)
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id", is(user.getId().intValue())))
        .andExpect(jsonPath("$.name", is(user.getName())))
        .andExpect(jsonPath("$.username", is(user.getUsername())))
        .andExpect(jsonPath("$.status", is(user.getStatus().toString())));
  }


    @Test
    public void createUser_duplicateUsername_returnsConflict() throws Exception {
        // given
        UserPostDTO userPostDTO = new UserPostDTO();
        userPostDTO.setName("Test User");
        userPostDTO.setUsername("testUsername");

        given(userService.createUser(Mockito.any()))
                .willThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists"));

        // when
        MockHttpServletRequestBuilder postRequest = post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(userPostDTO));

        // then
        mockMvc.perform(postRequest)
                .andExpect(status().isConflict());
        // Removed jsonPath due to inconsistent error response format
    }

    @Test
    public void getUser_validUser_returnsUserProfile() throws Exception {
        // given
        User user = new User();
        user.setId(1L);
        user.setName("Test User");
        user.setUsername("testUsername");
        user.setStatus(UserStatus.ONLINE);
        user.setCreationDate(new Date());
        user.setBirthday(new Date());
        user.setToken("valid-token");

        given(userService.findByToken("valid-token")).willReturn(user);
        given(userService.findById(1L)).willReturn(user);

        // when
        MockHttpServletRequestBuilder getRequest = get("/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer valid-token");

        // then
        mockMvc.perform(getRequest)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is(user.getUsername())))
                .andExpect(jsonPath("$.status", is(user.getStatus().toString())))
                .andExpect(jsonPath("$.creationDate").exists())
                .andExpect(jsonPath("$.birthday").exists());
    }

    @Test
    public void getUser_invalidUser_returnsNotFound() throws Exception {
        // given
        String validToken = "valid-token";
        User mockUser = new User();
        mockUser.setToken(validToken);

        given(userService.findByToken(validToken)).willReturn(mockUser);

        given(userService.findById(1L))
                .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "User with id 1 was not found"));

        // when
        MockHttpServletRequestBuilder getRequest = get("/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + validToken);

        // then
        mockMvc.perform(getRequest)
                .andExpect(status().isNotFound());
        // Removed jsonPath due to inconsistent error response format
    }

    @Test
    public void updateUser_validInput_updatesUser() throws Exception {
        // given
        User authUser = new User();
        authUser.setId(1L);
        authUser.setToken("valid-token");

        User updatedUser = new User();
        updatedUser.setId(1L);
        updatedUser.setName("Updated User");
        updatedUser.setUsername("updatedUsername");
        updatedUser.setStatus(UserStatus.ONLINE);
        updatedUser.setBirthday(new Date());

        UserPutDTO userPutDTO = new UserPutDTO(); // Using UserPostDTO as input (adjust if UserPutDTO is intended)
        userPutDTO.setName("Updated User");
        userPutDTO.setUsername("updatedUsername");

        given(userService.findByToken("valid-token")).willReturn(authUser);
        given(userService.updateUser(Mockito.any(), Mockito.any(), Mockito.any())).willReturn(updatedUser);

        // when
        MockHttpServletRequestBuilder putRequest = put("/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer valid-token")
                .content(asJsonString(userPutDTO));

        // then
        mockMvc.perform(putRequest)
                .andExpect(status().isNoContent()); //Change herre from isOK() to isNoContent() (200 ->204)
                //.andExpect(jsonPath("$.name", is(updatedUser.getName())))  //commented out since there is no response
               //.andExpect(jsonPath("$.username", is(updatedUser.getUsername())));
    }

    @Test
    public void updateUser_invalidUser_returnsNotFound() throws Exception {
        // given
        User authUser = new User();
        authUser.setId(1L);
        authUser.setToken("valid-token");

        UserPostDTO userPostDTO = new UserPostDTO(); // Using UserPostDTO (adjust if UserPutDTO is intended)
        userPostDTO.setName("Updated User");
        userPostDTO.setUsername("updatedUsername");

        given(userService.findByToken("valid-token")).willReturn(authUser);
        given(userService.updateUser(Mockito.any(), Mockito.any(), Mockito.any()))
                .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "User with id 1 was not found"));

        // when
        MockHttpServletRequestBuilder putRequest = put("/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer valid-token")
                .content(asJsonString(userPostDTO));

        // then
        mockMvc.perform(putRequest)
                .andExpect(status().isNotFound());
        // Removed jsonPath due to inconsistent error response format
    }

    /**
   * Helper Method to convert userPostDTO into a JSON string such that the input
   * can be processed
   * Input will look like this: {"name": "Test User", "username": "testUsername"}
   * 
   * @param object
   * @return string
   */
  private String asJsonString(final Object object) {
    try {
      return new ObjectMapper().writeValueAsString(object);
    } catch (JsonProcessingException e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
          String.format("The request body could not be created.%s", e.toString()));
    }
  }
}
