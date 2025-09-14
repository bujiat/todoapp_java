package com.todoapp.dto;

/**
 * 删除操作响应DTO
 */
public class DeleteResponse {
    
    private Long deletedCount;
    
    public DeleteResponse(Long deletedCount) {
        this.deletedCount = deletedCount;
    }
    
    // Getters and Setters
    public Long getDeletedCount() {
        return deletedCount;
    }
    
    public void setDeletedCount(Long deletedCount) {
        this.deletedCount = deletedCount;
    }
}
