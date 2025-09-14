package com.todoapp.dto;

import java.time.LocalDateTime;

/**
 * 待办事项状态切换响应DTO
 */
public class TodoToggleResponse {
    
    private Long id;
    private Boolean completed;
    private LocalDateTime updatedAt;
    
    public TodoToggleResponse(Long id, Boolean completed, LocalDateTime updatedAt) {
        this.id = id;
        this.completed = completed;
        this.updatedAt = updatedAt;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Boolean getCompleted() {
        return completed;
    }
    
    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
