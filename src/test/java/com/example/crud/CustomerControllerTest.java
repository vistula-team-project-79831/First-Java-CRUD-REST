package com.example.crud;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({CustomerController.class, InfoController.class})
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerRepository repository;

    private static Customer customer(long id, String firstName, String lastName, String email) {
        Customer c = new Customer(firstName, lastName, email);
        ReflectionTestUtils.setField(c, "id", id);
        return c;
    }

    @Test
    void getAllReturnsCustomers() throws Exception {
        when(repository.findAll()).thenReturn(List.of(
                customer(1, "Jack", "Bauer", "jack.bauer@example.com"),
                customer(2, "Chloe", "O'Brian", "chloe.obrian@example.com")));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].firstName").value("Jack"));
    }

    @Test
    void filterByName() throws Exception {
        when(repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase("bauer", "bauer"))
                .thenReturn(List.of(customer(1, "Jack", "Bauer", "jack.bauer@example.com")));

        mockMvc.perform(get("/api/customers").param("name", "bauer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].lastName").value("Bauer"));
    }

    @Test
    void getByIdReturnsCustomer() throws Exception {
        when(repository.findById(1L)).thenReturn(Optional.of(customer(1, "Jack", "Bauer", "jack.bauer@example.com")));

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("jack.bauer@example.com"));
    }

    @Test
    void getByIdReturns404WhenMissing() throws Exception {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/customers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Customer with id 99 not found"));
    }

    @Test
    void getByIdReturns400ForInvalidId() throws Exception {
        mockMvc.perform(get("/api/customers/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createReturns201() throws Exception {
        when(repository.save(any(Customer.class))).thenReturn(customer(6, "John", "Smith", "john.smith@example.com"));

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"John","lastName":"Smith","email":"john.smith@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/customers/6"))
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void createReturns400ForInvalidData() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"","lastName":"Smith","email":"not-an-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").exists())
                .andExpect(jsonPath("$.errors.email").exists());

        verify(repository, never()).save(any());
    }

    @Test
    void createReturns400ForBrokenJson() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ broken"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateReturns200() throws Exception {
        when(repository.findById(1L)).thenReturn(Optional.of(customer(1, "Jack", "Bauer", "jack.bauer@example.com")));
        when(repository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Jack","lastName":"Bauer","email":"jack@ctu.gov"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("jack@ctu.gov"));
    }

    @Test
    void updateReturns404WhenMissing() throws Exception {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/customers/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"A","lastName":"B","email":"a@b.com"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns204() throws Exception {
        Customer existing = customer(1, "Jack", "Bauer", "jack.bauer@example.com");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isNoContent());

        verify(repository).delete(existing);
    }

    @Test
    void deleteReturns404WhenMissing() throws Exception {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/customers/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void statisticsReturnsNumberOfCustomers() throws Exception {
        when(repository.count()).thenReturn(5L);

        mockMvc.perform(get("/api/customers/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers").value(5))
                .andExpect(jsonPath("$.contributorStudentId").value("79836"));
    }

    @Test
    void infoEndpoint() throws Exception {
        mockMvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value("79831"))
                .andExpect(jsonPath("$.applicationName").value("First-Java-CRUD-REST"))
                .andExpect(jsonPath("$.version").value("1.0.0"));
    }
}
