import React, { useState } from 'react';
import './TodoForm.css';

const TodoForm = ({ onAddTodo }) => {
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!title.trim()) {
      alert('请输入任务标题');
      return;
    }

    try {
      await onAddTodo({
        title: title.trim(),
        description: description.trim()
      });
      
      // 清空表单
      setTitle('');
      setDescription('');
    } catch (error) {
      // eslint-disable-next-line no-console
      console.error('添加任务失败:', error);
      alert('添加任务失败，请重试');
    }
  };

  return (
    <div className="todo-form-container">
      <h2 className="form-title">➕ 添加新任务</h2>
      <form onSubmit={handleSubmit} className="todo-form">
        <div className="form-group">
          <label htmlFor="title" className="form-label">
            📝 任务标题
          </label>
          <input
            type="text"
            id="title"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="输入任务标题..."
            className="form-input"
            maxLength={255}
          />
        </div>
        
        <div className="form-group">
          <label htmlFor="description" className="form-label">
            📄 任务描述
          </label>
          <textarea
            id="description"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="输入任务描述（可选）..."
            className="form-textarea"
            rows={3}
          />
        </div>
        
        <button type="submit" className="submit-btn">
          <span className="btn-icon">✨</span>
          添加任务
        </button>
      </form>
    </div>
  );
};

export default TodoForm;
