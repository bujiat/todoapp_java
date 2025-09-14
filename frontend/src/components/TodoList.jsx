import React from 'react';
import TodoItem from './TodoItem';
import './TodoList.css';

const TodoList = ({ todos, onToggle, onDelete, loading, error }) => {
  if (loading) {
    return (
      <div className="todo-list-container">
        <div className="loading-container">
          <div className="loading-spinner"></div>
          <p className="loading-text">正在加载任务...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="todo-list-container">
        <div className="error-container">
          <div className="error-icon">⚠️</div>
          <p className="error-text">{error}</p>
          <button 
            className="retry-btn"
            onClick={() => window.location.reload()}
          >
            重新加载
          </button>
        </div>
      </div>
    );
  }

  if (!todos || todos.length === 0) {
    return (
      <div className="todo-list-container">
        <div className="empty-container">
          <div className="empty-icon">📝</div>
          <h3 className="empty-title">暂无任务</h3>
          <p className="empty-text">点击上方"添加任务"按钮创建您的第一个任务吧！</p>
        </div>
      </div>
    );
  }

  return (
    <div className="todo-list-container">
      <div className="todo-list-header">
        <h2 className="list-title">
          📋 任务列表 
          <span className="task-count">({todos.length})</span>
        </h2>
      </div>
      
      <div className="todo-list">
        {todos.map((todo) => (
          <TodoItem
            key={todo.id}
            todo={todo}
            onToggle={onToggle}
            onDelete={onDelete}
          />
        ))}
      </div>
    </div>
  );
};

export default TodoList;
