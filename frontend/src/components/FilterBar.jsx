import React from 'react';
import './FilterBar.css';

const FilterBar = ({ 
  currentFilter, 
  onFilterChange, 
  onClearCompleted, 
  onClearAll,
  completedCount,
  totalCount 
}) => {
  const filters = [
    { key: 'all', label: '全部', icon: '📋' },
    { key: 'pending', label: '未完成', icon: '⭕' },
    { key: 'completed', label: '已完成', icon: '✅' }
  ];

  return (
    <div className="filter-bar">
      <div className="filter-section">
        <h3 className="filter-title">🔍 筛选任务</h3>
        <div className="filter-buttons">
          {filters.map((filter) => (
            <button
              key={filter.key}
              onClick={() => onFilterChange(filter.key)}
              className={`filter-btn ${currentFilter === filter.key ? 'active' : ''}`}
            >
              <span className="filter-icon">{filter.icon}</span>
              {filter.label}
            </button>
          ))}
        </div>
      </div>

      <div className="stats-section">
        <div className="stats-info">
          <span className="stats-text">
            总计: <strong>{totalCount}</strong> 个任务
          </span>
          {completedCount > 0 && (
            <span className="stats-text completed">
              已完成: <strong>{completedCount}</strong> 个
            </span>
          )}
        </div>
      </div>

      <div className="actions-section">
        <h3 className="actions-title">🛠️ 批量操作</h3>
        <div className="action-buttons">
          {completedCount > 0 && (
            <button
              onClick={onClearCompleted}
              className="action-btn clear-completed"
              title="清除所有已完成的任务"
            >
              <span className="btn-icon">🧹</span>
              清除已完成
            </button>
          )}
          
          {totalCount > 0 && (
            <button
              onClick={() => {
                if (window.confirm('确定要清除所有任务吗？此操作不可撤销！')) {
                  onClearAll();
                }
              }}
              className="action-btn clear-all"
              title="清除所有任务"
            >
              <span className="btn-icon">🗑️</span>
              清除全部
            </button>
          )}
        </div>
      </div>
    </div>
  );
};

export default FilterBar;
