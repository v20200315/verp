package com.lsxuan.verp.interfaces.product;

import com.lsxuan.verp.application.product.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CategoryController.class)
@AutoConfigureMockMvc(addFilters = false)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService service;

    @Test
    void createTopLevel_returnsUuid() throws Exception {
        UUID categoryId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        when(service.createTopLevel("Electronics")).thenReturn(categoryId);

        mockMvc.perform(post("/api/categories/top-level")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Electronics"}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string("\"123e4567-e89b-12d3-a456-426614174000\""));
    }

    @Test
    void createTopLevel_delegatesToService() throws Exception {
        UUID categoryId = UUID.fromString("123e4567-e89b-12d3-a456-426614174001");
        when(service.createTopLevel("Electronics")).thenReturn(categoryId);

        mockMvc.perform(post("/api/categories/top-level")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Electronics"}
                                """))
                .andExpect(status().isOk());

        verify(service, times(1)).createTopLevel("Electronics");
    }

    @Test
    void createTopLevel_withEmptyName_stillDelegatesToService() throws Exception {
        UUID categoryId = UUID.fromString("123e4567-e89b-12d3-a456-426614174002");
        when(service.createTopLevel("")).thenReturn(categoryId);

        mockMvc.perform(post("/api/categories/top-level")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":""}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        "123e4567-e89b-12d3-a456-426614174002"
                        """));

        verify(service, times(1)).createTopLevel("");
    }

    @Test
    void createTopLevel_missingBody_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/categories/top-level")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}
