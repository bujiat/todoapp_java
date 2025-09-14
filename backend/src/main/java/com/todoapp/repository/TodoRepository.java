package com.todoapp.repository;

import com.todoapp.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 待办事项数据访问层
 */
@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
    
    /**
     * 根据完成状态查询待办事项
     */
    List<Todo> findByCompleted(Boolean completed);
    
    /**
     * 根据完成状态分页查询待办事项
     */
    Page<Todo> findByCompleted(Boolean completed, Pageable pageable);
    
    /**
     * 根据优先级查询待办事项
     */
    List<Todo> findByPriority(Integer priority);
    
    /**
     * 查询所有待办事项（分页）
     */
    Page<Todo> findAll(Pageable pageable);
    
    /**
     * 根据完成状态和优先级查询
     */
    List<Todo> findByCompletedAndPriority(Boolean completed, Integer priority);
    
    /**
     * 删除所有已完成的待办事项
     */
    @Modifying
    @Query("DELETE FROM Todo t WHERE t.completed = true")
    int deleteCompletedTodos();
    
    /**
     * 删除所有待办事项
     */
    @Modifying
    @Query("DELETE FROM Todo")
    int deleteAllTodos();
    
    /**
     * 统计已完成的待办事项数量
     */
    @Query("SELECT COUNT(t) FROM Todo t WHERE t.completed = true")
    long countCompletedTodos();
    
    /**
     * 统计未完成的待办事项数量
     */
    @Query("SELECT COUNT(t) FROM Todo t WHERE t.completed = false")
    long countPendingTodos();
    
    /**
     * 根据标题模糊查询
     */
    @Query("SELECT t FROM Todo t WHERE t.title LIKE %:title%")
    List<Todo> findByTitleContaining(@Param("title") String title);
    
    /**
     * 查询过期的待办事项
     */
    @Query("SELECT t FROM Todo t WHERE t.dueDate < CURRENT_TIMESTAMP AND t.completed = false")
    List<Todo> findOverdueTodos();
}
