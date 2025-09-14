const API_BASE_URL = 'http://localhost:8000/api/v1';

// API错误处理
const handleApiError = (error) => {
  // eslint-disable-next-line no-console
  console.error('API Error:', error);
  throw new Error(`API请求失败: ${error.message}`);
};

// 通用请求函数
const apiRequest = async (url, options = {}) => {
  try {
    const response = await fetch(`${API_BASE_URL}${url}`, {
      headers: {
        'Content-Type': 'application/json',
        ...options.headers,
      },
      ...options,
    });

    if (!response.ok) {
      const errorData = await response.json().catch(() => ({}));
      throw new Error(errorData.message || `HTTP错误: ${response.status}`);
    }

    return await response.json();
  } catch (error) {
    handleApiError(error);
  }
};

export const todoAPI = {
  // 获取所有待办事项
  // GET /api/v1/todos?completed=true&limit=10&offset=0
  getTodos: async (completed = null, limit = 100, offset = 0) => {
    const params = new URLSearchParams();
    if (completed !== null) params.append('completed', completed);
    if (limit !== 100) params.append('limit', limit);
    if (offset !== 0) params.append('offset', offset);
    
    const queryString = params.toString();
    return apiRequest(`/todos${queryString ? `?${queryString}` : ''}`);
  },
  
  // 根据ID获取待办事项
  // GET /api/v1/todos/{id}
  getTodoById: async (id) => {
    return apiRequest(`/todos/${id}`);
  },
  
  // 创建待办事项
  // POST /api/v1/todos
  createTodo: async (todoData) => {
    return apiRequest('/todos', {
      method: 'POST',
      body: JSON.stringify(todoData)
    });
  },
  
  // 更新待办事项
  // PUT /api/v1/todos/{id}
  updateTodo: async (id, todoData) => {
    return apiRequest(`/todos/${id}`, {
      method: 'PUT',
      body: JSON.stringify(todoData)
    });
  },
  
  // 删除待办事项
  // DELETE /api/v1/todos/{id}
  deleteTodo: async (id) => {
    return apiRequest(`/todos/${id}`, {
      method: 'DELETE'
    });
  },
  
  // 切换待办事项完成状态
  // PATCH /api/v1/todos/{id}/toggle
  toggleTodo: async (id) => {
    return apiRequest(`/todos/${id}/toggle`, {
      method: 'PATCH'
    });
  },
  
  // 批量删除已完成项
  // DELETE /api/v1/todos/completed
  deleteCompletedTodos: async () => {
    return apiRequest('/todos/completed', {
      method: 'DELETE'
    });
  },
  
  // 清空所有待办事项
  // DELETE /api/v1/todos/all
  deleteAllTodos: async () => {
    return apiRequest('/todos/all', {
      method: 'DELETE'
    });
  },
  
  // 获取过期待办事项
  // GET /api/v1/todos/overdue
  getOverdueTodos: async () => {
    return apiRequest('/todos/overdue');
  }
};
