/*
@author   User
@project   websecurity
@class  AccesTests
@version  1.0.0
@since 28.11.2025 - 11.01
*/
package com.redko.websecurity;

import com.redko.websecurity.book.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ExtendWith(SpringExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AccessTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @BeforeEach
    void beforeAll() {
        this.mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
    }

    @Test
    @WithAnonymousUser
    public void whenAnonymThenStatusUnautorized() throws Exception {

        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "admin", password = "admin", roles = {"ADMIN"})
    void whenAuthenticatedThenStatusOk() throws Exception {
        mockMvc.perform(get("/api/v1/books/hello/admin"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", password = "admin", roles = {"ADMIN"})
    void whenAuthenticatedThenStatus403() throws Exception {
        mockMvc.perform(get("/api/v1/books/hello/user"))
                .andExpect(status().isForbidden());
    }

    // --- 1. Тест на доступ без авторизації (401) ---
    @Test
    @WithAnonymousUser
    void whenAnonymous_thenUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isUnauthorized());
    }

    // --- 2. Тест загального доступу для авторизованого користувача (200) ---
    @Test
    @WithMockUser(username = "anyuser", roles = "USER")
    void whenAuthenticated_thenOk() throws Exception {
        // Мокаємо сервіс, щоб він не повертав null
        when(bookService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk());
    }

    // --- 3. ADMIN доступ до admin-ресурсу (200) ---
    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void whenAdminAccessAdminEndpoint_thenOk() throws Exception {
        mockMvc.perform(get("/api/v1/books/hello/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello Admin!"));
    }

    // --- 4. USER доступ до admin-ресурсу (403 Forbidden) ---
    @Test
    @WithMockUser(username = "user", roles = "USER")
    void whenUserAccessAdminEndpoint_thenForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/books/hello/admin"))
                .andExpect(status().isForbidden());
    }

    // --- 5. USER доступ до user-ресурсу (200) ---
    @Test
    @WithMockUser(username = "user", roles = "USER")
    void whenUserAccessUserEndpoint_thenOk() throws Exception {
        mockMvc.perform(get("/api/v1/books/hello/user"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello User!"));
    }

    // --- 6. ADMIN доступ до user-ресурсу (403 Forbidden) ---
    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void whenAdminAccessUserEndpoint_thenForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/books/hello/user"))
                .andExpect(status().isForbidden());
    }

    // --- 7. SUPERADMIN доступ до свого ресурсу (200) ---
    @Test
    @WithMockUser(username = "super", roles = "SUPERADMIN")
    void whenSuperadminAccessSuperEndpoint_thenOk() throws Exception {
        mockMvc.perform(get("/api/v1/books/hello/superadmin"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello superadmin!"));
    }

    // --- 8. Спільний ресурс (ADMIN) (200) ---
    // Endpoint: hasAnyRole("ADMIN", "USER")
    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void whenAdminAccessSharedEndpoint_thenOk() throws Exception {
        mockMvc.perform(get("/api/v1/books/hello/shared"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello Admin or User!"));
    }

    // --- 9. Спільний ресурс (USER) (200) ---
    @Test
    @WithMockUser(username = "user", roles = "USER")
    void whenUserAccessSharedEndpoint_thenOk() throws Exception {
        mockMvc.perform(get("/api/v1/books/hello/shared"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello Admin or User!"));
    }

    // --- 10. Спільний ресурс (SUPERADMIN) (403 Forbidden) ---
    // Оскільки в конфігу сказано hasAnyRole("ADMIN", "USER"), SUPERADMIN не повинен мати доступу
    @Test
    @WithMockUser(username = "super", roles = "SUPERADMIN")
    void whenSuperadminAccessSharedEndpoint_thenForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/books/hello/shared"))
                .andExpect(status().isForbidden());
    }
}
