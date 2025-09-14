package com.todoapp.service;

import com.todoapp.dto.TodoCreateRequest;
import com.todoapp.dto.TodoResponse;
import com.todoapp.dto.TodoUpdateRequest;
import com.todoapp.entity.Todo;
import com.todoapp.exception.TodoNotFoundException;
import com.todoapp.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * TodoService单元测试
 */
@ExtendWith(MockitoExtension.class)
class TodoServiceTest {
    
    @Mock
    private TodoRepository todoRepository;
    
    @InjectMocks
    private TodoService todoService;
    
    private Todo testTodo;
    private TodoCreateRequest createRequest;
    private TodoUpdateRequest updateRequest;
    
    @BeforeEach
    void setUp() {
        testTodo = new Todo();
        testTodo.setId(1L);
        testTodo.setTitle("测试待办事项");
        testTodo.setDescription("测试描述");
        testTodo.setCompleted(false);
        testTodo.setPriority(1);
        testTodo.setCreatedAt(LocalDateTime.now());
        testTodo.setUpdatedAt(LocalDateTime.now());
        
        createRequest = new TodoCreateRequest();
        createRequest.setTitle("新待办事项");
        createRequest.setDescription("新描述");
        createRequest.setPriority(2);
        
        updateRequest = new TodoUpdateRequest();
        updateRequest.setTitle("更新后的标题");
        updateRequest.setCompleted(true);
    }
    
    @Test
    void testGetAllTodos() {
        // Given
        List<Todo> todos = Arrays.asList(testTodo);
        when(todoRepository.findAll(any(org.springframework.data.domain.Pageable.class))).thenReturn(new org.springframework.data.domain.PageImpl<>(todos));
        when(todoRepository.count()).thenReturn(1L);
        
        // When
        List<TodoResponse> result = todoService.getAllTodos(null, 10, 0);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("测试待办事项", result.get(0).getTitle());
        verify(todoRepository).findAll(any(org.springframework.data.domain.Pageable.class));
    }
    
    @Test
    void testGetTodoById_Success() {
        // Given
        when(todoRepository.findById(1L)).thenReturn(Optional.of(testTodo));
        
        // When
        TodoResponse result = todoService.getTodoById(1L);
        
        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("测试待办事项", result.getTitle());
        verify(todoRepository).findById(1L);
    }
    
    @Test
    void testGetTodoById_NotFound() {
        // Given
        when(todoRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(TodoNotFoundException.class, () -> todoService.getTodoById(999L));
        verify(todoRepository).findById(999L);
    }
    
    @Test
    void testCreateTodo() {
        // Given
        when(todoRepository.save(any(Todo.class))).thenReturn(testTodo);
        
        // When
        TodoResponse result = todoService.createTodo(createRequest);
        
        // Then
        assertNotNull(result);
        assertEquals("测试待办事项", result.getTitle());
        verify(todoRepository).save(any(Todo.class));
    }
    
    @Test
    void testUpdateTodo_Success() {
        // Given
        when(todoRepository.findById(1L)).thenReturn(Optional.of(testTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(testTodo);
        
        // When
        TodoResponse result = todoService.updateTodo(1L, updateRequest);
        
        // Then
        assertNotNull(result);
        verify(todoRepository).findById(1L);
        verify(todoRepository).save(any(Todo.class));
    }
    
    @Test
    void testUpdateTodo_NotFound() {
        // Given
        when(todoRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(TodoNotFoundException.class, () -> todoService.updateTodo(999L, updateRequest));
        verify(todoRepository).findById(999L);
        verify(todoRepository, never()).save(any(Todo.class));
    }
    
    @Test
    void testDeleteTodo_Success() {
        // Given
        when(todoRepository.existsById(1L)).thenReturn(true);
        
        // When
        todoService.deleteTodo(1L);
        
        // Then
        verify(todoRepository).existsById(1L);
        verify(todoRepository).deleteById(1L);
    }
    
    @Test
    void testDeleteTodo_NotFound() {
        // Given
        when(todoRepository.existsById(999L)).thenReturn(false);
        
        // When & Then
        assertThrows(TodoNotFoundException.class, () -> todoService.deleteTodo(999L));
        verify(todoRepository).existsById(999L);
        verify(todoRepository, never()).deleteById(anyLong());
    }
    
    @Test
    void testToggleTodo_Success() {
        // Given
        when(todoRepository.findById(1L)).thenReturn(Optional.of(testTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(testTodo);
        
        // When
        var result = todoService.toggleTodo(1L);
        
        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(todoRepository).findById(1L);
        verify(todoRepository).save(any(Todo.class));
    }
    
    @Test
    void testDeleteCompletedTodos() {
        // Given
        when(todoRepository.deleteCompletedTodos()).thenReturn(3);
        
        // When
        var result = todoService.deleteCompletedTodos();
        
        // Then
        assertNotNull(result);
        assertEquals(3L, result.getDeletedCount());
        verify(todoRepository).deleteCompletedTodos();
    }
    
    @Test
    void testDeleteAllTodos() {
        // Given
        when(todoRepository.deleteAllTodos()).thenReturn(5);
        
        // When
        var result = todoService.deleteAllTodos();
        
        // Then
        assertNotNull(result);
        assertEquals(5L, result.getDeletedCount());
        verify(todoRepository).deleteAllTodos();
    }
}
