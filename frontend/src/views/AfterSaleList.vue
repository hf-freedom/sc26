<template>
  <div class="aftersale-list">
    <el-card shadow="never" style="margin-bottom: 20px;">
      <div slot="header">
        <span style="font-weight: bold; font-size: 16px;">售后管理</span>
        <el-button type="primary" size="mini" style="float: right;" @click="loadAfterSales">
          <i class="el-icon-refresh"></i> 刷新
        </el-button>
      </div>
      
      <el-table :data="afterSales" style="width: 100%" v-loading="loading" row-key="afterSaleNo">
        <el-table-column prop="afterSaleNo" label="售后单号" width="200"></el-table-column>
        <el-table-column prop="orderNo" label="订单号" width="200"></el-table-column>
        <el-table-column prop="productName" label="商品" width="150"></el-table-column>
        <el-table-column prop="type" label="售后类型" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.type === 'RETURN_REFUND' ? 'warning' : 'info'">
              {{ scope.row.type === 'RETURN_REFUND' ? '退货退款' : '仅退款' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyAmount" label="申请金额" width="100">
          <template slot-scope="scope">
            ¥{{ scope.row.applyAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="approvedAmount" label="审核金额" width="100">
          <template slot-scope="scope">
            <span v-if="scope.row.approvedAmount">¥{{ scope.row.approvedAmount }}</span>
            <span v-else style="color: #909399;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="原因" width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="deadline" label="超时时间" width="180">
          <template slot-scope="scope">
            <span>{{ scope.row.deadline ? formatDateTime(scope.row.deadline) : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="350" fixed="right">
          <template slot-scope="scope">
            <template v-if="scope.row.status === 'PENDING_REVIEW'">
              <el-button type="success" size="mini" @click="openApproveDialog(scope.row)">审核通过</el-button>
              <el-button type="danger" size="mini" @click="openRejectDialog(scope.row)">审核拒绝</el-button>
            </template>
            <template v-else-if="scope.row.status === 'WAITING_RETURN'">
              <el-button type="warning" size="mini" @click="openReturnDialog(scope.row)">用户寄回</el-button>
            </template>
            <template v-else-if="scope.row.status === 'WAITING_RECEIVE'">
              <el-button type="primary" size="mini" @click="openReceiveDialog(scope.row)">商家收货</el-button>
            </template>
            <template v-else-if="scope.row.status === 'RECEIVED'">
              <el-button type="success" size="mini" @click="processRefund(scope.row)">退款</el-button>
            </template>
            <template v-else-if="scope.row.status === 'APPROVED' && scope.row.type === 'REFUND_ONLY'">
              <el-button type="success" size="mini" @click="processRefund(scope.row)">退款</el-button>
            </template>
            <template v-else>
              <span style="color: #909399;">无操作</span>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog title="审核通过" :visible.sync="approveDialogVisible" width="400px">
      <el-form :model="approveForm" label-width="100px">
        <el-form-item label="售后单号">
          <el-input :value="approveForm.afterSaleNo" disabled></el-input>
        </el-form-item>
        <el-form-item label="申请金额">
          <el-input :value="'¥' + approveForm.applyAmount" disabled></el-input>
        </el-form-item>
        <el-form-item label="审核金额">
          <el-input-number 
            v-model="approveForm.approvedAmount" 
            :min="0" 
            :max="approveForm.applyAmount"
            :precision="2"
            :step="1"
            style="width: 100%;">
          </el-input-number>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="approveDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitApprove" :loading="submitting">确 定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="审核拒绝" :visible.sync="rejectDialogVisible" width="400px">
      <el-form :model="rejectForm" label-width="100px">
        <el-form-item label="售后单号">
          <el-input :value="rejectForm.afterSaleNo" disabled></el-input>
        </el-form-item>
        <el-form-item label="拒绝原因">
          <el-input 
            v-model="rejectForm.rejectReason" 
            type="textarea" 
            :rows="3"
            placeholder="请输入拒绝原因">
          </el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="rejectDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitReject" :loading="submitting">确 定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="用户寄回" :visible.sync="returnDialogVisible" width="400px">
      <el-form :model="returnForm" label-width="100px">
        <el-form-item label="售后单号">
          <el-input :value="returnForm.afterSaleNo" disabled></el-input>
        </el-form-item>
        <el-form-item label="物流公司">
          <el-input v-model="returnForm.logisticsCompany" placeholder="请输入物流公司"></el-input>
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input v-model="returnForm.logisticsNo" placeholder="请输入物流单号"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="returnDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitReturn" :loading="submitting">确 定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="商家收货" :visible.sync="receiveDialogVisible" width="400px">
      <el-form :model="receiveForm" label-width="100px">
        <el-form-item label="售后单号">
          <el-input :value="receiveForm.afterSaleNo" disabled></el-input>
        </el-form-item>
        <el-form-item label="商品状态">
          <el-select v-model="receiveForm.productStatus" placeholder="请选择商品状态" style="width: 100%;">
            <el-option label="完好" value="GOOD"></el-option>
            <el-option label="损坏" value="DAMAGED"></el-option>
            <el-option label="需维修" value="NEED_REPAIR"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="receiveDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitReceive" :loading="submitting">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getAfterSaleList, approveAfterSale, rejectAfterSale, userReturn, merchantReceive } from '@/api/aftersale'
import { processRefund } from '@/api/refund'

export default {
  name: 'AfterSaleList',
  data() {
    return {
      loading: false,
      afterSales: [],
      approveDialogVisible: false,
      rejectDialogVisible: false,
      returnDialogVisible: false,
      receiveDialogVisible: false,
      submitting: false,
      approveForm: {
        afterSaleNo: '',
        applyAmount: 0,
        approvedAmount: 0
      },
      rejectForm: {
        afterSaleNo: '',
        rejectReason: ''
      },
      returnForm: {
        afterSaleNo: '',
        logisticsCompany: '',
        logisticsNo: ''
      },
      receiveForm: {
        afterSaleNo: '',
        productStatus: 'GOOD'
      }
    }
  },
  created() {
    this.loadAfterSales()
  },
  methods: {
    async loadAfterSales() {
      this.loading = true
      try {
        const res = await getAfterSaleList()
        this.afterSales = res.data || []
      } catch (e) {
        console.error('Failed to load after-sales:', e)
      } finally {
        this.loading = false
      }
    },
    getStatusType(status) {
      const map = {
        'PENDING_REVIEW': 'warning',
        'APPROVED': 'success',
        'WAITING_RETURN': 'info',
        'WAITING_RECEIVE': 'primary',
        'RECEIVED': 'success',
        'REFUNDING': 'warning',
        'COMPLETED': 'success',
        'CANCELLED': 'info',
        'REJECTED': 'danger',
        'TIMEOUT_CLOSED': 'info'
      }
      return map[status] || 'info'
    },
    getStatusText(status) {
      const map = {
        'PENDING_REVIEW': '待审核',
        'APPROVED': '审核通过',
        'WAITING_RETURN': '待寄回',
        'WAITING_RECEIVE': '待收货',
        'RECEIVED': '已收货',
        'REFUNDING': '退款中',
        'COMPLETED': '已完成',
        'CANCELLED': '已取消',
        'REJECTED': '已拒绝',
        'TIMEOUT_CLOSED': '超时关闭'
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
    openApproveDialog(row) {
      this.approveForm = {
        afterSaleNo: row.afterSaleNo,
        applyAmount: row.applyAmount,
        approvedAmount: row.applyAmount
      }
      this.approveDialogVisible = true
    },
    async submitApprove() {
      this.submitting = true
      try {
        await approveAfterSale(this.approveForm.afterSaleNo, this.approveForm.approvedAmount)
        this.$message.success('审核通过成功')
        this.approveDialogVisible = false
        this.loadAfterSales()
      } catch (e) {
        console.error('Failed to approve:', e)
      } finally {
        this.submitting = false
      }
    },
    openRejectDialog(row) {
      this.rejectForm = {
        afterSaleNo: row.afterSaleNo,
        rejectReason: ''
      }
      this.rejectDialogVisible = true
    },
    async submitReject() {
      if (!this.rejectForm.rejectReason) {
        this.$message.warning('请输入拒绝原因')
        return
      }
      this.submitting = true
      try {
        await rejectAfterSale(this.rejectForm.afterSaleNo, this.rejectForm.rejectReason)
        this.$message.success('审核拒绝成功')
        this.rejectDialogVisible = false
        this.loadAfterSales()
      } catch (e) {
        console.error('Failed to reject:', e)
      } finally {
        this.submitting = false
      }
    },
    openReturnDialog(row) {
      this.returnForm = {
        afterSaleNo: row.afterSaleNo,
        logisticsCompany: '',
        logisticsNo: ''
      }
      this.returnDialogVisible = true
    },
    async submitReturn() {
      if (!this.returnForm.logisticsCompany || !this.returnForm.logisticsNo) {
        this.$message.warning('请填写物流公司和物流单号')
        return
      }
      this.submitting = true
      try {
        await userReturn(this.returnForm.afterSaleNo, this.returnForm.logisticsCompany, this.returnForm.logisticsNo)
        this.$message.success('寄回成功')
        this.returnDialogVisible = false
        this.loadAfterSales()
      } catch (e) {
        console.error('Failed to return:', e)
      } finally {
        this.submitting = false
      }
    },
    openReceiveDialog(row) {
      this.receiveForm = {
        afterSaleNo: row.afterSaleNo,
        productStatus: 'GOOD'
      }
      this.receiveDialogVisible = true
    },
    async submitReceive() {
      this.submitting = true
      try {
        await merchantReceive(this.receiveForm.afterSaleNo, this.receiveForm.productStatus)
        this.$message.success('收货成功')
        this.receiveDialogVisible = false
        this.loadAfterSales()
      } catch (e) {
        console.error('Failed to receive:', e)
      } finally {
        this.submitting = false
      }
    },
    async processRefund(row) {
      try {
        await this.$confirm('确定要执行退款操作吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const res = await processRefund(row.afterSaleNo)
        if (res.data && res.data.status === 'SUCCESS') {
          this.$message.success('退款成功')
        } else {
          this.$message.warning('退款处理中，请稍后查看结果')
        }
        this.loadAfterSales()
      } catch (e) {
        if (e !== 'cancel') {
          console.error('Failed to process refund:', e)
        }
      }
    }
  }
}
</script>

<style scoped>
.aftersale-list {
  min-height: 100%;
}
</style>
