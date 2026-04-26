<template>
  <div class="task-list">
    <el-card shadow="never">
      <div slot="header">
        <span style="font-weight: bold; font-size: 16px;">定时任务管理</span>
      </div>
      
      <div style="padding: 20px;">
        <el-alert title="定时任务说明" type="info" show-icon style="margin-bottom: 30px;">
          <p>• <strong>售后超时任务</strong>：扫描用户超时未寄回的售后单，自动关闭（每分钟执行一次）</p>
          <p>• <strong>退款重试任务</strong>：扫描退款失败记录，自动重试（每两分钟执行一次，最多重试5次）</p>
        </el-alert>

        <el-row :gutter="30">
          <el-col :span="12">
            <el-card shadow="hover" style="background: linear-gradient(135deg, #fff9e6, #fffbeb); border: 1px solid #e6a23c;">
              <div style="text-align: center; padding: 20px;">
                <i class="el-icon-time" style="font-size: 48px; color: #e6a23c; margin-bottom: 15px;"></i>
                <h3 style="font-size: 18px; font-weight: bold; margin-bottom: 10px;">售后超时任务</h3>
                <p style="color: #909399; margin-bottom: 20px;">自动关闭超时未寄回的售后单</p>
                
                <el-divider></el-divider>
                
                <div style="margin-bottom: 20px;">
                  <el-tag type="warning">执行频率：每分钟</el-tag>
                </div>

                <el-button 
                  type="warning" 
                  size="large" 
                  :loading="timeoutTaskRunning"
                  @click="executeTimeoutTask">
                  <i class="el-icon-video-play"></i> 手动执行
                </el-button>
              </div>
            </el-card>
          </el-col>

          <el-col :span="12">
            <el-card shadow="hover" style="background: linear-gradient(135deg, #fef0f0, #fef2f2); border: 1px solid #f56c6c;">
              <div style="text-align: center; padding: 20px;">
                <i class="el-icon-refresh" style="font-size: 48px; color: #f56c6c; margin-bottom: 15px;"></i>
                <h3 style="font-size: 18px; font-weight: bold; margin-bottom: 10px;">退款重试任务</h3>
                <p style="color: #909399; margin-bottom: 20px;">自动重试失败的退款记录</p>
                
                <el-divider></el-divider>
                
                <div style="margin-bottom: 20px;">
                  <el-tag type="danger">执行频率：每两分钟</el-tag>
                  <el-tag type="info" style="margin-left: 10px;">最多重试5次</el-tag>
                </div>

                <el-button 
                  type="danger" 
                  size="large" 
                  :loading="refundTaskRunning"
                  @click="executeRefundTask">
                  <i class="el-icon-video-play"></i> 手动执行
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-divider content-position="left">任务执行日志</el-divider>

        <el-card shadow="never" style="background: #f5f7fa;">
          <div style="max-height: 300px; overflow-y: auto;">
            <el-timeline>
              <el-timeline-item
                v-for="(log, index) in taskLogs"
                :key="index"
                :timestamp="log.timestamp"
                placement="top"
                :type="log.type">
                <el-card>
                  <h4>{{ log.title }}</h4>
                  <p style="color: #606266; margin-top: 10px;">{{ log.message }}</p>
                </el-card>
              </el-timeline-item>
              <el-timeline-item v-if="taskLogs.length === 0" placement="top" type="info">
                <el-card>
                  <h4>暂无执行记录</h4>
                  <p style="color: #606266; margin-top: 10px;">点击上方按钮执行任务</p>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>
        </el-card>
      </div>
    </el-card>
  </div>
</template>

<script>
import { executeTimeoutScan, executeRefundRetry } from '@/api/task'

export default {
  name: 'TaskList',
  data() {
    return {
      timeoutTaskRunning: false,
      refundTaskRunning: false,
      taskLogs: []
    }
  },
  methods: {
    getCurrentTime() {
      const now = new Date()
      return now.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    },
    addLog(type, title, message) {
      this.taskLogs.unshift({
        timestamp: this.getCurrentTime(),
        type: type,
        title: title,
        message: message
      })
      if (this.taskLogs.length > 20) {
        this.taskLogs.pop()
      }
    },
    async executeTimeoutTask() {
      this.timeoutTaskRunning = true
      try {
        this.addLog('warning', '开始执行售后超时任务', '正在扫描超时未寄回的售后单...')
        await executeTimeoutScan()
        this.addLog('success', '售后超时任务执行完成', '已完成超时售后单的检查和关闭')
        this.$message.success('售后超时任务执行完成')
      } catch (e) {
        this.addLog('danger', '售后超时任务执行失败', e.message || '执行失败')
        console.error('Failed to execute timeout task:', e)
      } finally {
        this.timeoutTaskRunning = false
      }
    },
    async executeRefundTask() {
      this.refundTaskRunning = true
      try {
        this.addLog('danger', '开始执行退款重试任务', '正在扫描退款失败记录并尝试重试...')
        await executeRefundRetry()
        this.addLog('success', '退款重试任务执行完成', '已完成退款失败记录的重试处理')
        this.$message.success('退款重试任务执行完成')
      } catch (e) {
        this.addLog('danger', '退款重试任务执行失败', e.message || '执行失败')
        console.error('Failed to execute refund task:', e)
      } finally {
        this.refundTaskRunning = false
      }
    }
  }
}
</script>

<style scoped>
.task-list {
  min-height: 100%;
}

.el-card {
  transition: all 0.3s;
}

.el-card:hover {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
</style>
