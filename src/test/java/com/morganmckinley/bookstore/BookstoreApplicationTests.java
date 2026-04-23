package com.morganmckinley.bookstore;

import com.morganmckinley.bookstore.model.Author;
import com.morganmckinley.bookstore.model.Book;
import com.morganmckinley.bookstore.model.BookInput;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookstoreApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoads() {
    }

    @Test
    @WithMockUser(roles = "USER")
    void searchReturnsInitialBooks() throws Exception {
        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    @WithMockUser(roles = "USER")
    void searchByAuthorReturnsMatchingBooks() throws Exception {
        mockMvc.perform(get("/api/v1/books").param("author", "Kathleen Olaybal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Mr. Midnight"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getByIsbnReturnsBook() throws Exception {
        mockMvc.perform(get("/api/v1/books/{isbn}", "000-0-000-00000-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("I Am Nice"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getByUnknownIsbnReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/books/{isbn}", "does-not-exist"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER")
    void createAndUpdateBook() throws Exception {
        BookInput input = new BookInput();
        input.setIsbn("978-0-111-22233-4");
        input.setTitle("Test Driven Fantasy");
        input.setYear(2024);
        input.setPrice(9.99);
        input.setGenre("Fiction");
        Author a = new Author();
        a.setName("Test Author");
        a.setBirthday(LocalDate.of(1970, 1, 1));
        input.setAuthors(List.of(a));

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isbn").value(input.getIsbn()));

        // Update
        input.setPrice(12.99);
        mockMvc.perform(put("/api/v1/books/{isbn}", input.getIsbn())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(12.99));
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteAsRegularUserIsForbidden() throws Exception {
        mockMvc.perform(delete("/api/v1/books/{isbn}", "000-0-000-00000-1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = { "ADMIN", "USER" })
    void deleteAsAdminSucceeds() throws Exception {
        BookInput input = new BookInput();
        input.setIsbn("978-9-999-99999-9");
        input.setTitle("Ephemeral");
        input.setYear(2025);
        input.setPrice(1.00);
        input.setGenre("Test");
        Author a = new Author();
        a.setName("Ephemeral Author");
        input.setAuthors(List.of(a));
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/v1/books/{isbn}", input.getIsbn()))
                .andExpect(status().isNoContent());
    }

    @Test
    void unauthenticatedAccessIsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isUnauthorized());
    }

    // Silence unused import warning if no Book reference remains.
    @SuppressWarnings("unused")
    private Book unusedModelRef() {
        return new Book();
    }
}
