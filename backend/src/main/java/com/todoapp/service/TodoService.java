package com.todoapp.service;

import com.todoapp.dto.*;
import com.todoapp.entity.Todo;
import com.todoapp.exception.TodoNotFoundException;
import com.todoapp.repository.TodoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 待办事项业务逻辑层
 */
@Service
@Transactional
public class TodoService {
    
    private static final Logger log = LoggerFactory.getLogger(TodoService.class);
    
    private final TodoRepository todoRepository;
    
    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }
    
    /**
     * 获取所有待办事项
     */
    @Transactional(readOnly = true)
    public List<TodoResponse> getAllTodos(Boolean completed, Integer limit, Integer offset) {
        log.info("获取所有待办事项，completed: {}, limit: {}, offset: {}", completed, limit, offset);
        
        // 设置默认值
        limit = limit != null ? limit : 100;
        offset = offset != null ? offset : 0;
        
        Pageable pageable = PageRequest.of(offset / limit, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        Page<Todo> todoPage;
        if (completed != null) {
            todoPage = todoRepository.findByCompleted(completed, pageable);
        } else {
            todoPage = todoRepository.findAll(pageable);
        }
        
        return todoPage.getContent().stream()
                .map(TodoResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取待办事项总数
     */
    @Transactional(readOnly = true)
    public long getTotalCount(Boolean completed) {
        if (completed != null) {
            return completed ? todoRepository.countCompletedTodos() : todoRepository.countPendingTodos();
        }
        return todoRepository.count();
    }
    
    /**
     * 根据ID获取待办事项
     */
    @Transactional(readOnly = true)
    public TodoResponse getTodoById(Long id) {
        log.info("根据ID获取待办事项: {}", id);
        
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException("Todo with id " + id + " does not exist"));
        
        return TodoResponse.fromEntity(todo);
    }
    
    /**
     * 创建待办事项
     */
    public TodoResponse createTodo(TodoCreateRequest request) {
        log.info("创建待办事项: {}", request.getTitle());
        
        Todo todo = new Todo(
                request.getTitle(),
                request.getDescription(),
                request.getPriority(),
                request.getDueDate()
        );
        
        Todo savedTodo = todoRepository.save(todo);
        log.info("待办事项创建成功，ID: {}", savedTodo.getId());
        
        return TodoResponse.fromEntity(savedTodo);
    }
    
    /**
     * 更新待办事项
     */
    public TodoResponse updateTodo(Long id, TodoUpdateRequest request) {
        log.info("更新待办事项: {}", id);
        
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException("Todo with id " + id + " does not exist"));
        
        // 更新字段
        if (request.getTitle() != null) {
            todo.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            todo.setDescription(request.getDescription());
        }
        if (request.getCompleted() != null) {
            todo.setCompleted(request.getCompleted());
        }
        if (request.getPriority() != null) {
            todo.setPriority(request.getPriority());
        }
        if (request.getDueDate() != null) {
            todo.setDueDate(request.getDueDate());
        }
        
        Todo updatedTodo = todoRepository.save(todo);
        log.info("待办事项更新成功，ID: {}", updatedTodo.getId());
        
        return TodoResponse.fromEntity(updatedTodo);
    }
    
    /**
     * 删除待办事项
     */
    public void deleteTodo(Long id) {
        log.info("删除待办事项: {}", id);
        
        if (!todoRepository.existsById(id)) {
            throw new TodoNotFoundException("Todo with id " + id + " does not exist");
        }
        
        todoRepository.deleteById(id);
        log.info("待办事项删除成功，ID: {}", id);
    }
    
    /**
     * 切换待办事项完成状态
     */
    public TodoToggleResponse toggleTodo(Long id) {
        log.info("切换待办事项状态: {}", id);
        
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException("Todo with id " + id + " does not exist"));
        
        todo.toggleCompleted();
        Todo updatedTodo = todoRepository.save(todo);
        
        log.info("待办事项状态切换成功，ID: {}, 新状态: {}", id, updatedTodo.getCompleted());
        
        return new TodoToggleResponse(
                updatedTodo.getId(),
                updatedTodo.getCompleted(),
                updatedTodo.getUpdatedAt()
        );
    }
    
    /**
     * 批量删除已完成的待办事项
     */
    public DeleteResponse deleteCompletedTodos() {
        log.info("批量删除已完成的待办事项");
        
        int deletedCount = todoRepository.deleteCompletedTodos();
        log.info("批量删除完成，删除数量: {}", deletedCount);
        
        return new DeleteResponse((long) deletedCount);
    }
    
    /**
     * 清空所有待办事项
     */
    public DeleteResponse deleteAllTodos() {
        log.info("清空所有待办事项");
        
        int deletedCount = todoRepository.deleteAllTodos();
        log.info("清空完成，删除数量: {}", deletedCount);
        
        return new DeleteResponse((long) deletedCount);
    }
    
    /**
     * 获取过期的待办事项
     */
    @Transactional(readOnly = true)
    public List<TodoResponse> getOverdueTodos() {
        log.info("获取过期的待办事项");
        
        List<Todo> overdueTodos = todoRepository.findOverdueTodos();
        
        return overdueTodos.stream()
                .map(TodoResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
