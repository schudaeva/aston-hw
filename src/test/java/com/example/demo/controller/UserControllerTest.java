package com.example.demo.controller;


import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class UserControllerTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    @Test
    void index_ShouldReturnUsersList() throws Exception {
        User user = new User();
        user.setName("Web User");
        user.setEmail("web@test.com");
        user.setAge(25);
        userRepository.save(user);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("users"));
    }

    @Test
    void showCreateForm_ShouldReturnForm() throws Exception {
        mockMvc.perform(get("/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("form"))
                .andExpect(model().attributeExists("user"))
                .andExpect(model().attribute("isEdit", false));
    }

    @Test
    void showEditForm_ShouldReturnFormWithUser() throws Exception {
        User user = new User();
        user.setName("Edit User");
        user.setEmail("edit@test.com");
        user.setAge(30);
        User saved = userRepository.save(user);

        mockMvc.perform(get("/{id}/edit", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("form"))
                .andExpect(model().attributeExists("user"))
                .andExpect(model().attribute("isEdit", true))
                .andExpect(model().attribute("userId", saved.getId()));
    }

    @Test
    void createUser_ShouldRedirectToIndex() throws Exception {
        mockMvc.perform(post("/users")
                        .param("name", "Form User")
                        .param("email", "form@test.com")
                        .param("age", "22"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void createUser_ShouldShowError_WhenDuplicateEmail() throws Exception {
        User existingUser = new User();
        existingUser.setName("Existing");
        existingUser.setEmail("duplicate@test.com");
        existingUser.setAge(20);
        userRepository.save(existingUser);

        mockMvc.perform(post("/users")
                        .param("name", "New User")
                        .param("email", "duplicate@test.com")
                        .param("age", "25"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/new"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void deleteUser_ShouldRedirectToIndex() throws Exception {
        User user = new User();
        user.setName("To Delete Web");
        user.setEmail("deleteweb@test.com");
        user.setAge(25);
        User saved = userRepository.save(user);

        mockMvc.perform(post("/users/{id}/delete", saved.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }
}