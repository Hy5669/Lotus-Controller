<template>
  <div class="ai-summary-card">
    <div class="card-header">
      <div class="header-left">
        <i class="icon ai-icon"></i>
        <span class="title">{{ title }}</span>
      </div>
      <div class="header-right">
        <el-dropdown trigger="click" @command="handleTimeRangeChange">
          <span class="time-range">{{ currentTimeRangeLabel }}</span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="7d">7天</el-dropdown-item>
            <el-dropdown-item command="30d">30天</el-dropdown-item>
            <el-dropdown-item command="90d">90天</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
        <button class="refresh-btn" @click="refreshSummary" :disabled="loading">
          <i class="icon refresh-icon" :class="{ spinning: loading }"></i>
        </button>
      </div>
    </div>
    
    <div class="card-body">
      <div v-if="loading" class="loading-container">
        <el-loading-spinner class="loading-spinner"></el-loading-spinner>
        <span class="loading-text">正在分析数据...</span>
      </div>
      
      <div v-else-if="error" class="error-container">
        <i class="icon error-icon"></i>
        <span class="error-text">{{ error }}</span>
        <button class="retry-btn" @click="refreshSummary">重新加载</button>
      </div>
      
      <div v-else-if="!summary" class="empty-container">
        <i class="icon empty-icon"></i>
        <span class="empty-text">暂无数据摘要</span>
      </div>
      
      <div v-else class="summary-content">
        <p class="summary-text">{{ summary }}</p>
        <div class="summary-footer">
          <span class="update-time">更新时间：{{ updateTime }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, watch } from 'vue'
import { getAiSummary } from '@/api/ai/summary'

export default {
  name: 'AiSummaryCard',
  props: {
    /**
     * 数据类型：user/order/shop
     */
    dataType: {
      type: String,
      required: true,
      validator: (value) => ['user', 'order', 'shop'].includes(value)
    },
    /**
     * 卡片标题
     */
    title: {
      type: String,
      default: 'AI数据摘要'
    },
    /**
     * 默认时间范围：7d/30d/90d
     */
    defaultTimeRange: {
      type: String,
      default: '7d',
      validator: (value) => ['7d', '30d', '90d'].includes(value)
    }
  },
  emits: ['summary-loaded'],
  setup(props, { emit }) {
    const loading = ref(false)
    const summary = ref('')
    const error = ref('')
    const updateTime = ref('')
    const currentTimeRange = ref(props.defaultTimeRange)
    
    const timeRangeLabels = {
      '7d': '最近7天',
      '30d': '最近30天',
      '90d': '最近90天'
    }
    
    const currentTimeRangeLabel = computed(() => {
      return timeRangeLabels[currentTimeRange.value] || '最近7天'
    })
    
    const fetchSummary = async () => {
      loading.value = true
      error.value = ''
      summary.value = ''
      
      try {
        const response = await getAiSummary(props.dataType, currentTimeRange.value)
        if (response.code === 200) {
          summary.value = response.data
          updateTime.value = new Date().toLocaleString('zh-CN')
          emit('summary-loaded', { dataType: props.dataType, summary: response.data })
        } else {
          error.value = response.msg || '获取摘要失败'
        }
      } catch (err) {
        console.error('获取AI摘要失败:', err)
        error.value = '获取摘要异常，请稍后重试'
      } finally {
        loading.value = false
      }
    }
    
    const refreshSummary = () => {
      fetchSummary()
    }
    
    const handleTimeRangeChange = (command) => {
      currentTimeRange.value = command
      fetchSummary()
    }
    
    onMounted(() => {
      fetchSummary()
    })
    
    watch(() => props.dataType, () => {
      fetchSummary()
    })
    
    return {
      loading,
      summary,
      error,
      updateTime,
      currentTimeRange,
      currentTimeRangeLabel,
      refreshSummary,
      handleTimeRangeChange
    }
  }
}
</script>

<style scoped>
.ai-summary-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 20px;
  color: #fff;
  box-shadow: 0 8px 32px rgba(102, 126, 234, 0.3);
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.ai-icon {
  width: 24px;
  height: 24px;
  background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%23ffffff' stroke-width='2'%3E%3Cpath d='M12 2L2 7l10 5 10-5-10-5z'/%3E%3Cpath d='M2 17l10 5 10-5'/%3E%3Cpath d='M2 12l10 5 10-5'/%3E%3C/svg%3E") no-repeat center;
  background-size: contain;
}

.title {
  font-size: 16px;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.time-range {
  font-size: 14px;
  padding: 4px 12px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  cursor: pointer;
  transition: background 0.3s;
}

.time-range:hover {
  background: rgba(255, 255, 255, 0.3);
}

.refresh-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.3s;
}

.refresh-btn:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.3);
}

.refresh-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.refresh-icon {
  width: 16px;
  height: 16px;
  background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%23ffffff' stroke-width='2'%3E%3Cpath d='M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8'/%3E%3Cpath d='M3 3v5h5'/%3E%3C/svg%3E") no-repeat center;
  background-size: contain;
}

.refresh-icon.spinning {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.card-body {
  min-height: 100px;
}

.loading-container,
.error-container,
.empty-container,
.summary-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
}

.loading-spinner {
  width: 32px;
  height: 32px;
  border: 3px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin-bottom: 12px;
}

.loading-text,
.error-text,
.empty-text {
  font-size: 14px;
  opacity: 0.9;
}

.error-icon {
  width: 40px;
  height: 40px;
  background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%23ff6b6b' stroke-width='2'%3E%3Ccircle cx='12' cy='12' r='10'/%3E%3Cline x1='12' y1='8' x2='12' y2='12'/%3E%3Cline x1='12' y1='16' x2='12.01' y2='16'/%3E%3C/svg%3E") no-repeat center;
  background-size: contain;
  margin-bottom: 12px;
}

.empty-icon {
  width: 40px;
  height: 40px;
  background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%23ffffff' stroke-width='2'%3E%3Ccircle cx='12' cy='12' r='10'/%3E%3Cpolyline points='12 6 12 12 16 14'/%3E%3C/svg%3E") no-repeat center;
  background-size: contain;
  margin-bottom: 12px;
}

.retry-btn {
  margin-top: 12px;
  padding: 6px 20px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 20px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.3s;
}

.retry-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.summary-text {
  font-size: 15px;
  line-height: 1.8;
  text-align: center;
  margin: 0;
  opacity: 0.95;
}

.summary-footer {
  margin-top: 16px;
  text-align: center;
}

.update-time {
  font-size: 12px;
  opacity: 0.7;
}
</style>
