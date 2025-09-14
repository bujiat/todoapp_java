package com.todoapp.controller;

import com.todoapp.dto.*;
import com.todoapp.service.TodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 待办事项REST控制器
 */
@RestController
@RequestMapping("/api/v1/todos")
@Tag(name = "Todo Management", description = "待办事项管理API")
public class TodoController {
    
    private static final Logger log = LoggerFactory.getLogger(TodoController.class);
    
    private final TodoService todoService;
    
    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }
    
    /**
     * 获取所有待办事项
     */
    @GetMapping
    @Operation(summary = "获取所有待办事项", description = "支持按完成状态过滤和分页查询")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查询成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "请求参数错误")
    })
    public ResponseEntity<ApiResponse<List<TodoResponse>>> getAllTodos(
            @Parameter(description = "完成状态过滤") @RequestParam(required = false) Boolean completed,
            @Parameter(description = "限制返回数量，默认100") @RequestParam(required = false) Integer limit,
            @Parameter(description = "偏移量，默认0") @RequestParam(required = false) Integer offset) {
        
        log.info("获取所有待办事项请求，completed: {}, limit: {}, offset: {}", completed, limit, offset);
        
        List<TodoResponse> todos = todoService.getAllTodos(completed, limit, offset);
        long total = todoService.getTotalCount(completed);
        
        ApiResponse<List<TodoResponse>> response = ApiResponse.success(todos, total);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 根据ID获取待办事项
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取待办事项", description = "通过ID获取单个待办事项详情")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查询成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "待办事项不存在")
    })
    public ResponseEntity<ApiResponse<TodoResponse>> getTodoById(
            @Parameter(description = "待办事项ID") @PathVariable Long id) {
        
        log.info("根据ID获取待办事项请求，ID: {}", id);
        
        TodoResponse todo = todoService.getTodoById(id);
        ApiResponse<TodoResponse> response = ApiResponse.success(todo);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 创建待办事项
     */
    @PostMapping
    @Operation(summary = "创建待办事项", description = "创建新的待办事项")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "创建成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "请求参数错误")
    })
    public ResponseEntity<ApiResponse<TodoResponse>> createTodo(
            @Parameter(description = "待办事项创建请求") @Valid @RequestBody TodoCreateRequest request) {
        
        log.info("创建待办事项请求: {}", request.getTitle());
        
        TodoResponse todo = todoService.createTodo(request);
        ApiResponse<TodoResponse> response = ApiResponse.created("Todo created successfully", todo);
        
        return ResponseEntity.status(201).body(response);
    }
    
    /**
     * 更新待办事项
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新待办事项", description = "更新指定ID的待办事项")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "更新成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "待办事项不存在"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "请求参数错误")
    })
    public ResponseEntity<ApiResponse<TodoResponse>> updateTodo(
            @Parameter(description = "待办事项ID") @PathVariable Long id,
            @Parameter(description = "待办事项更新请求") @Valid @RequestBody TodoUpdateRequest request) {
        
        log.info("更新待办事项请求，ID: {}", id);
        
        TodoResponse todo = todoService.updateTodo(id, request);
        ApiResponse<TodoResponse> response = ApiResponse.success("Todo updated successfully", todo);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 删除待办事项
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除待办事项", description = "删除指定ID的待办事项")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "删除成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "待办事项不存在")
    })
    public ResponseEntity<ApiResponse<Object>> deleteTodo(
            @Parameter(description = "待办事项ID") @PathVariable Long id) {
        
        log.info("删除待办事项请求，ID: {}", id);
        
        todoService.deleteTodo(id);
        ApiResponse<Object> response = ApiResponse.success("Todo deleted successfully");
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 切换待办事项完成状态
     */
    @PatchMapping("/{id}/toggle")
    @Operation(summary = "切换完成状态", description = "切换指定待办事项的完成状态")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "切换成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "待办事项不存在")
    })
    public ResponseEntity<ApiResponse<TodoToggleResponse>> toggleTodo(
            @Parameter(description = "待办事项ID") @PathVariable Long id) {
        
        log.info("切换待办事项状态请求，ID: {}", id);
        
        TodoToggleResponse result = todoService.toggleTodo(id);
        ApiResponse<TodoToggleResponse> response = ApiResponse.success("Todo status toggled successfully", result);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 批量删除已完成的待办事项
     */
    @DeleteMapping("/completed")
    @Operation(summary = "批量删除已完成项", description = "删除所有已完成的待办事项")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "删除成功")
    })
    public ResponseEntity<ApiResponse<DeleteResponse>> deleteCompletedTodos() {
        
        log.info("批量删除已完成待办事项请求");
        
        DeleteResponse result = todoService.deleteCompletedTodos();
        ApiResponse<DeleteResponse> response = ApiResponse.success("Completed todos deleted successfully", result);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 清空所有待办事项
     */
    @DeleteMapping("/all")
    @Operation(summary = "清空所有待办事项", description = "删除所有待办事项")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "删除成功")
    })
    public ResponseEntity<ApiResponse<DeleteResponse>> deleteAllTodos() {
        
        log.info("清空所有待办事项请求");
        
        DeleteResponse result = todoService.deleteAllTodos();
        ApiResponse<DeleteResponse> response = ApiResponse.success("All todos deleted successfully", result);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 获取过期的待办事项
     */
    @GetMapping("/overdue")
    @Operation(summary = "获取过期待办事项", description = "获取所有已过期但未完成的待办事项")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查询成功")
    })
    public ResponseEntity<ApiResponse<List<TodoResponse>>> getOverdueTodos() {
        
        log.info("获取过期待办事项请求");
        
        List<TodoResponse> todos = todoService.getOverdueTodos();
        ApiResponse<List<TodoResponse>> response = ApiResponse.success(todos);
        
        return ResponseEntity.ok(response);
    }
}
