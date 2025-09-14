package com.todoapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todoapp.dto.TodoCreateRequest;
import com.todoapp.entity.Todo;
import com.todoapp.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 集成测试
 */
@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class TodoApplicationIntegrationTest {
    
    @Autowired
    private WebApplicationContext webApplicationContext;
    
    @Autowired
    private TodoRepository todoRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private MockMvc mockMvc;
    
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        todoRepository.deleteAll();
    }
    
    @Test
    void testCreateAndGetTodo() throws Exception {
        // Given
        TodoCreateRequest createRequest = new TodoCreateRequest();
        createRequest.setTitle("集成测试待办事项");
        createRequest.setDescription("集成测试描述");
        createRequest.setPriority(1);
        
        // When & Then - 创建待办事项
        mockMvc.perform(post("/api/v1/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(201))
                .andExpect(jsonPath("$.message").value("Todo created successfully"))
                .andExpect(jsonPath("$.data.title").value("集成测试待办事项"));
        
        // When & Then - 获取所有待办事项
        mockMvc.perform(get("/api/v1/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].title").value("集成测试待办事项"))
                .andExpect(jsonPath("$.total").value(1));
    }
    
    @Test
    void testUpdateTodo() throws Exception {
        // Given - 创建测试数据
        Todo todo = new Todo();
        todo.setTitle("原始标题");
        todo.setDescription("原始描述");
        todo.setCompleted(false);
        todo.setPriority(0);
        todo = todoRepository.save(todo);
        
        // When & Then - 更新待办事项
        String updateJson = """
                {
                    "title": "更新后的标题",
                    "description": "更新后的描述",
                    "completed": true,
                    "priority": 2
                }
                """;
        
        mockMvc.perform(put("/api/v1/todos/" + todo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Todo updated successfully"))
                .andExpect(jsonPath("$.data.title").value("更新后的标题"))
                .andExpect(jsonPath("$.data.completed").value(true))
                .andExpect(jsonPath("$.data.priority").value(2));
    }
    
    @Test
    void testToggleTodo() throws Exception {
        // Given - 创建测试数据
        Todo todo = new Todo();
        todo.setTitle("测试待办事项");
        todo.setCompleted(false);
        todo = todoRepository.save(todo);
        
        // When & Then - 切换完成状态
        mockMvc.perform(patch("/api/v1/todos/" + todo.getId() + "/toggle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Todo status toggled successfully"))
                .andExpect(jsonPath("$.data.completed").value(true));
    }
    
    @Test
    void testDeleteTodo() throws Exception {
        // Given - 创建测试数据
        Todo todo = new Todo();
        todo.setTitle("待删除的待办事项");
        todo = todoRepository.save(todo);
        
        // When & Then - 删除待办事项
        mockMvc.perform(delete("/api/v1/todos/" + todo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Todo deleted successfully"));
        
        // 验证已删除
        assert todoRepository.findById(todo.getId()).isEmpty();
    }
    
    @Test
    void testDeleteCompletedTodos() throws Exception {
        // Given - 创建测试数据
        Todo completedTodo1 = new Todo();
        completedTodo1.setTitle("已完成1");
        completedTodo1.setCompleted(true);
        todoRepository.save(completedTodo1);
        
        Todo completedTodo2 = new Todo();
        completedTodo2.setTitle("已完成2");
        completedTodo2.setCompleted(true);
        todoRepository.save(completedTodo2);
        
        Todo pendingTodo = new Todo();
        pendingTodo.setTitle("未完成");
        pendingTodo.setCompleted(false);
        todoRepository.save(pendingTodo);
        
        // When & Then - 删除已完成的待办事项
        mockMvc.perform(delete("/api/v1/todos/completed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Completed todos deleted successfully"))
                .andExpect(jsonPath("$.data.deletedCount").value(2));
        
        // 验证只有未完成的待办事项存在
        assert todoRepository.count() == 1;
        assert todoRepository.findByCompleted(false).size() == 1;
    }
    
    @Test
    void testGetTodosWithFilter() throws Exception {
        // Given - 创建测试数据
        Todo completedTodo = new Todo();
        completedTodo.setTitle("已完成");
        completedTodo.setCompleted(true);
        todoRepository.save(completedTodo);
        
        Todo pendingTodo = new Todo();
        pendingTodo.setTitle("未完成");
        pendingTodo.setCompleted(false);
        todoRepository.save(pendingTodo);
        
        // When & Then - 获取已完成的待办事项
        mockMvc.perform(get("/api/v1/todos?completed=true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].title").value("已完成"))
                .andExpect(jsonPath("$.total").value(1));
        
        // When & Then - 获取未完成的待办事项
        mockMvc.perform(get("/api/v1/todos?completed=false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].title").value("未完成"))
                .andExpect(jsonPath("$.total").value(1));
    }
}
