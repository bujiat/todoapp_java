package com.todoapp.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * 更新待办事项请求DTO
 */
public class TodoUpdateRequest {
    
    @Size(max = 255, message = "标题长度不能超过255个字符")
    private String title;
    
    @Size(max = 1000, message = "描述长度不能超过1000个字符")
    private String description;
    
    private Boolean completed;
    
    private Integer priority; // 0-低，1-中，2-高
    
    private LocalDateTime dueDate;
    
    // Getters and Setters
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Boolean getCompleted() {
        return completed;
    }
    
    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }
    
    public Integer getPriority() {
        return priority;
    }
    
    public void setPriority(Integer priority) {
        this.priority = priority;
    }
    
    public LocalDateTime getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }
}
