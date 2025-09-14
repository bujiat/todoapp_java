import React, { useState, useEffect, useCallback } from 'react';
import TodoForm from './components/TodoForm';
import TodoList from './components/TodoList';
import FilterBar from './components/FilterBar';
import { todoAPI } from './services/api';
import './App.css';

function App() {
  const [todos, setTodos] = useState([]);
  const [filter, setFilter] = useState('all');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  // 获取待办事项列表
  const fetchTodos = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      
      // 将前端的filter转换为后端API参数
      let completed = null;
      if (filter === 'completed') {
        completed = true;
      } else if (filter === 'pending') {
        completed = false;
      }
      // filter === 'all' 时，completed 保持为 null
      
      const response = await todoAPI.getTodos(completed);
      setTodos(response.data || []);
    } catch (err) {
      setError('获取任务列表失败，请检查网络连接');
      // eslint-disable-next-line no-console
      console.error('获取任务失败:', err);
    } finally {
      setLoading(false);
    }
  }, [filter]);

  // 添加新任务
  const handleAddTodo = async (todoData) => {
    try {
      const response = await todoAPI.createTodo(todoData);
      setTodos(prevTodos => [response.data, ...prevTodos]);
    } catch (err) {
      throw new Error('添加任务失败');
    }
  };

  // 切换任务完成状态
  const handleToggleTodo = async (id, updateData) => {
    try {
      const response = await todoAPI.updateTodo(id, updateData);
      setTodos(prevTodos =>
        prevTodos.map(todo =>
          todo.id === id ? response.data : todo
        )
      );
    } catch (err) {
      // eslint-disable-next-line no-console
      console.error('更新任务失败:', err);
      alert('更新任务失败，请重试');
    }
  };

  // 删除任务
  const handleDeleteTodo = async (id) => {
    try {
      await todoAPI.deleteTodo(id);
      setTodos(prevTodos => prevTodos.filter(todo => todo.id !== id));
    } catch (err) {
      // eslint-disable-next-line no-console
      console.error('删除任务失败:', err);
      alert('删除任务失败，请重试');
    }
  };

  // 清除已完成任务
  const handleClearCompleted = async () => {
    try {
      await todoAPI.deleteCompletedTodos();
      setTodos(prevTodos => prevTodos.filter(todo => !todo.completed));
    } catch (err) {
      // eslint-disable-next-line no-console
      console.error('清除已完成任务失败:', err);
      alert('清除已完成任务失败，请重试');
    }
  };

  // 清除所有任务
  const handleClearAll = async () => {
    try {
      await todoAPI.deleteAllTodos();
      setTodos([]);
    } catch (err) {
      // eslint-disable-next-line no-console
      console.error('清除所有任务失败:', err);
      alert('清除所有任务失败，请重试');
    }
  };

  // 筛选条件改变时重新获取数据
  useEffect(() => {
    fetchTodos();
  }, [fetchTodos]);

  // 计算统计数据
  const completedCount = todos.filter(todo => todo.completed).length;
  const totalCount = todos.length;

  return (
    <div className="app">
      <header className="app-header">
        <div className="header-content">
          <h1 className="app-title">
            <span className="title-icon">📋</span>
            任务管理助手
            <span className="title-icon">✨</span>
          </h1>
          <p className="app-subtitle">高效管理您的日常任务</p>
        </div>
      </header>

      <main className="app-main">
        <div className="container">
          <TodoForm onAddTodo={handleAddTodo} />
          
          <FilterBar
            currentFilter={filter}
            onFilterChange={setFilter}
            onClearCompleted={handleClearCompleted}
            onClearAll={handleClearAll}
            completedCount={completedCount}
            totalCount={totalCount}
          />
          
          <TodoList
            todos={todos}
            onToggle={handleToggleTodo}
            onDelete={handleDeleteTodo}
            loading={loading}
            error={error}
          />
        </div>
      </main>

      <footer className="app-footer">
        <div className="footer-content">
          <p className="footer-text">
            💙 用爱制作的任务管理助手 | 基于 React + FastAPI
          </p>
        </div>
      </footer>
    </div>
  );
}

export default App;
