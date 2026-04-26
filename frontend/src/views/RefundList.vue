<template>
  <div class="refund-list">
    <el-card shadow="never" style="margin-bottom: 20px;">
      <div slot="header">
        <span style="font-weight: bold; font-size: 16px;">退款管理</span>
        <el-button type="primary" size="mini" style="float: right;" @click="loadRefunds">
          <i class="el-icon-refresh"></i> 刷新
        </el-button>
      </div>
      
      <el-table :data="refunds" style="width: 100%" v-loading="loading" row-key="refundNo">
        <el-table-column prop="refundNo" label="退款单号" width="200"></el-table-column>
        <el-table-column prop="afterSaleNo" label="售后单号" width="200"></el-table-column>
        <el-table-column prop="orderNo" label="订单号" width="200"></el-table-column>
        <el-table-column prop="userId" label="用户ID" width="100"></el-table-column>
        <el-table-column prop="amount" label="退款金额" width="120">
          <template slot-scope="scope">
            <span style="color: #f56c6c; font-weight: bold;">¥{{ scope.row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="retryCount" label="重试次数" width="100">
          <template slot-scope="scope">
            <span v-if="scope.row.retryCount > 0">{{ scope.row.retryCount }} 次</span>
            <span v-else style="color: #909399;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="failReason" label="失败原因" width="200" show-overflow-tooltip>
          <template slot-scope="scope">
            <span v-if="scope.row.failReason">{{ scope.row.failReason }}</span>
            <span v-else style="color: #909399;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="completedTime" label="完成时间" width="180">
          <template slot-scope="scope">
            <span>{{ scope.row.completedTime ? formatDateTime(scope.row.completedTime) : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template slot-scope="scope">
            <span>{{ formatDateTime(scope.row.createTime) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card shadow="never">
      <div slot="header">
        <span style="font-weight: bold; font-size: 16px;">退款失败重试</span>
      </div>
      <div style="padding: 20px;">
        <el-alert title="以下退款记录重试失败，可点击按钮进行重试（最多重试5次）" type="warning" show-icon style="margin-bottom: 20px;"></el-alert>
        
        <el-table :data="failedRefunds" style="width: 100%" v-loading="failedLoading" row-key="refundNo" max-height="300">
          <el-table-column prop="refundNo" label="退款单号" width="200"></el-table-column>
          <el-table-column prop="afterSaleNo" label="售后单号" width="200"></el-table-column>
          <el-table-column prop="amount" label="退款金额" width="120">
            <template slot-scope="scope">
              <span style="color: #f56c6c;">¥{{ scope.row.amount }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="retryCount" label="重试次数" width="100">
            <template slot-scope="scope">
              <el-tag :type="scope.row.retryCount >= 3 ? 'danger' : 'warning'">
                {{ scope.row.retryCount }} / 5
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="failReason" label="失败原因" width="300" show-overflow-tooltip></el-table-column>
        </el-table>

        <div style="margin-top: 20px;">
          <el-button type="danger" @click="retryAllFailed" :loading="retrying" :disabled="failedRefunds.length === 0">
            <i class="el-icon-refresh"></i> 重试所有失败退款
          </el-button>
          <span style="margin-left: 20px; color: #909399;">
            失败记录数：<span style="color: #f56c6c; font-weight: bold;">{{ failedRefunds.length }}</span>
          </span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { getRefundList, getFailedRefunds, retryFailedRefunds } from '@/api/refund'

export default {
  name: 'RefundList',
  data() {
    return {
      loading: false,
      failedLoading: false,
      retrying: false,
      refunds: [],
      failedRefunds: []
    }
  },
  created() {
    this.loadRefunds()
    this.loadFailedRefunds()
  },
  methods: {
    async loadRefunds() {
      this.loading = true
      try {
        const res = await getRefundList()
        this.refunds = res.data || []
      } catch (e) {
        console.error('Failed to load refunds:', e)
      } finally {
        this.loading = false
      }
    },
    async loadFailedRefunds() {
      this.failedLoading = true
      try {
        const res = await getFailedRefunds()
        this.failedRefunds = res.data || []
      } catch (e) {
        console.error('Failed to load failed refunds:', e)
      } finally {
        this.failedLoading = false
      }
    },
    getStatusType(status) {
      const map = {
        'PENDING': 'warning',
        'PROCESSING': 'primary',
        'SUCCESS': 'success',
        'FAILED': 'danger'
      }
      return map[status] || 'info'
    },
    getStatusText(status) {
      const map = {
        'PENDING': '待退款',
        'PROCESSING': '退款中',
        'SUCCESS': '退款成功',
        'FAILED': '退款失败'
      }
      return map[status] || status
    },
    formatDateTime(dateStr) {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    async retryAllFailed() {
      if (this.failedRefunds.length === 0) {
        this.$message.warning('没有需要重试的退款记录')
        return
      }

      try {
        await this.$confirm(`确定要重试 ${this.failedRefunds.length} 条失败的退款记录吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        this.retrying = true
        await retryFailedRefunds()
        this.$message.success('退款重试完成')
        this.loadRefunds()
        this.loadFailedRefunds()
      } catch (e) {
        if (e !== 'cancel') {
          console.error('Failed to retry refunds:', e)
        }
      } finally {
        this.retrying = false
      }
    }
  }
}
</script>

<style scoped>
.refund-list {
  min-height: 100%;
}
</style>
