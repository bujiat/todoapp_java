package com.todoapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todoapp.dto.*;
import com.todoapp.service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * TodoController单元测试
 */
@WebMvcTest(TodoController.class)
class TodoControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private TodoService todoService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private TodoResponse testTodoResponse;
    private TodoCreateRequest createRequest;
    private TodoUpdateRequest updateRequest;
    
    @BeforeEach
    void setUp() {
        testTodoResponse = new TodoResponse();
        testTodoResponse.setId(1L);
        testTodoResponse.setTitle("测试待办事项");
        testTodoResponse.setDescription("测试描述");
        testTodoResponse.setCompleted(false);
        testTodoResponse.setPriority(1);
        testTodoResponse.setCreatedAt(LocalDateTime.now());
        testTodoResponse.setUpdatedAt(LocalDateTime.now());
        
        createRequest = new TodoCreateRequest();
        createRequest.setTitle("新待办事项");
        createRequest.setDescription("新描述");
        createRequest.setPriority(2);
        
        updateRequest = new TodoUpdateRequest();
        updateRequest.setTitle("更新后的标题");
        updateRequest.setCompleted(true);
    }
    
    @Test
    void testGetAllTodos() throws Exception {
        // Given
        List<TodoResponse> todos = Arrays.asList(testTodoResponse);
        when(todoService.getAllTodos(any(), any(), any())).thenReturn(todos);
        when(todoService.getTotalCount(any())).thenReturn(1L);
        
        // When & Then
        mockMvc.perform(get("/api/v1/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("success"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].title").value("测试待办事项"))
                .andExpect(jsonPath("$.total").value(1));
    }
    
    @Test
    void testGetTodoById() throws Exception {
        // Given
        when(todoService.getTodoById(1L)).thenReturn(testTodoResponse);
        
        // When & Then
        mockMvc.perform(get("/api/v1/todos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("success"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("测试待办事项"));
    }
    
    @Test
    void testCreateTodo() throws Exception {
        // Given
        when(todoService.createTodo(any(TodoCreateRequest.class))).thenReturn(testTodoResponse);
        
        // When & Then
        mockMvc.perform(post("/api/v1/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(201))
                .andExpect(jsonPath("$.message").value("Todo created successfully"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("测试待办事项"));
    }
    
    @Test
    void testUpdateTodo() throws Exception {
        // Given
        when(todoService.updateTodo(anyLong(), any(TodoUpdateRequest.class))).thenReturn(testTodoResponse);
        
        // When & Then
        mockMvc.perform(put("/api/v1/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Todo updated successfully"))
                .andExpect(jsonPath("$.data.id").value(1));
    }
    
    @Test
    void testDeleteTodo() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/v1/todos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Todo deleted successfully"));
    }
    
    @Test
    void testToggleTodo() throws Exception {
        // Given
        TodoToggleResponse toggleResponse = new TodoToggleResponse(1L, true, LocalDateTime.now());
        when(todoService.toggleTodo(1L)).thenReturn(toggleResponse);
        
        // When & Then
        mockMvc.perform(patch("/api/v1/todos/1/toggle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Todo status toggled successfully"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.completed").value(true));
    }
    
    @Test
    void testDeleteCompletedTodos() throws Exception {
        // Given
        DeleteResponse deleteResponse = new DeleteResponse(3L);
        when(todoService.deleteCompletedTodos()).thenReturn(deleteResponse);
        
        // When & Then
        mockMvc.perform(delete("/api/v1/todos/completed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Completed todos deleted successfully"))
                .andExpect(jsonPath("$.data.deletedCount").value(3));
    }
    
    @Test
    void testDeleteAllTodos() throws Exception {
        // Given
        DeleteResponse deleteResponse = new DeleteResponse(5L);
        when(todoService.deleteAllTodos()).thenReturn(deleteResponse);
        
        // When & Then
        mockMvc.perform(delete("/api/v1/todos/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("All todos deleted successfully"))
                .andExpect(jsonPath("$.data.deletedCount").value(5));
    }
    
    @Test
    void testGetOverdueTodos() throws Exception {
        // Given
        List<TodoResponse> overdueTodos = Arrays.asList(testTodoResponse);
        when(todoService.getOverdueTodos()).thenReturn(overdueTodos);
        
        // When & Then
        mockMvc.perform(get("/api/v1/todos/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("success"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value(1));
    }
}
