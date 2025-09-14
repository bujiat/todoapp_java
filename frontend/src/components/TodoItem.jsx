import React from 'react';
import './TodoItem.css';

const TodoItem = ({ todo, onToggle, onDelete }) => {
  const formatDate = (dateString) => {
    const date = new Date(dateString);
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const handleToggle = () => {
    onToggle(todo.id, { completed: !todo.completed });
  };

  const handleDelete = () => {
    if (window.confirm('确定要删除这个任务吗？')) {
      onDelete(todo.id);
    }
  };

  return (
    <div className={`todo-item ${todo.completed ? 'completed' : ''}`}>
      <div className="todo-content">
        <div className="todo-header">
          <h3 className="todo-title">{todo.title}</h3>
          <div className="todo-actions">
            <button
              onClick={handleToggle}
              className={`action-btn complete-btn ${todo.completed ? 'completed' : ''}`}
              title={todo.completed ? '标记为未完成' : '标记为完成'}
            >
              <span className="btn-icon">{todo.completed ? '✅' : '⭕'}</span>
              <span className="btn-text">{todo.completed ? '已完成' : '完成'}</span>
            </button>
            <button
              onClick={handleDelete}
              className="action-btn delete-btn"
              title="删除任务"
            >
              <span className="btn-icon">🗑️</span>
              <span className="btn-text">删除</span>
            </button>
          </div>
        </div>
        
        {todo.description && (
          <p className="todo-description">{todo.description}</p>
        )}
        
        <div className="todo-meta">
          <span className="todo-date">
            📅 创建时间: {formatDate(todo.created_at)}
          </span>
          {todo.updated_at !== todo.created_at && (
            <span className="todo-date">
              🔄 更新时间: {formatDate(todo.updated_at)}
            </span>
          )}
        </div>
      </div>
    </div>
  );
};

export default TodoItem;
