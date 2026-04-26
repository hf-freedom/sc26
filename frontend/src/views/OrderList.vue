<template>
  <div class="order-list">
    <el-card shadow="never" style="margin-bottom: 20px;">
      <div slot="header">
        <span style="font-weight: bold; font-size: 16px;">订单列表</span>
        <el-button type="primary" size="mini" style="float: right; margin-left: 10px;" @click="openCreateOrderDialog">
          <i class="el-icon-plus"></i> 新建订单
        </el-button>
        <el-button type="default" size="mini" style="float: right;" @click="loadOrders">
          <i class="el-icon-refresh"></i> 刷新
        </el-button>
      </div>
      
      <el-table :data="orders" style="width: 100%" v-loading="loading" row-key="orderNo">
        <el-table-column type="expand">
          <template slot-scope="props">
            <el-table :data="props.row.items" style="width: 100%; margin-top: 10px;">
              <el-table-column prop="productName" label="商品名称" width="200"></el-table-column>
              <el-table-column prop="unitPrice" label="单价" width="120">
                <template slot-scope="scope">
                  ¥{{ scope.row.unitPrice }}
                </template>
              </el-table-column>
              <el-table-column prop="quantity" label="数量" width="80"></el-table-column>
              <el-table-column prop="paidAmount" label="实付金额" width="120">
                <template slot-scope="scope">
                  ¥{{ scope.row.paidAmount }}
                </template>
              </el-table-column>
              <el-table-column prop="refundedAmount" label="已退款" width="120">
                <template slot-scope="scope">
                  <span v-if="scope.row.refundedAmount > 0" style="color: #f56c6c;">
                    ¥{{ scope.row.refundedAmount }}
                  </span>
                  <span v-else style="color: #909399;">-</span>
                </template>
              </el-table-column>
              <el-table-column label="状态" width="120">
                <template slot-scope="scope">
                  <el-tag v-if="scope.row.hasAfterSale" type="danger">已售后</el-tag>
                  <el-tag v-else type="success">可售后</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template slot-scope="scope">
                  <el-button 
                    type="warning" 
                    size="mini" 
                    :disabled="scope.row.hasAfterSale || !canApplyAfterSale(props.row, scope.row)"
                    @click="openApplyDialog(props.row, scope.row)">
                    申请售后
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </template>
        </el-table-column>
        
        <el-table-column prop="orderNo" label="订单号" width="200"></el-table-column>
        <el-table-column prop="userName" label="用户" width="100"></el-table-column>
        <el-table-column prop="status" label="订单状态" width="120">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="订单金额" width="120">
          <template slot-scope="scope">
            ¥{{ scope.row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="paidAmount" label="实付金额" width="120">
          <template slot-scope="scope">
            <span style="color: #f56c6c; font-weight: bold;">¥{{ scope.row.paidAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="refundedAmount" label="已退款" width="120">
          <template slot-scope="scope">
            <span v-if="scope.row.refundedAmount > 0" style="color: #f56c6c;">
              ¥{{ scope.row.refundedAmount }}
            </span>
            <span v-else style="color: #909399;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="salesPersonName" label="销售员" width="100">
          <template slot-scope="scope">
            <span>{{ scope.row.salesPersonName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template slot-scope="scope">
            <el-button-group>
              <el-button 
                type="primary" 
                size="mini" 
                :disabled="scope.row.status !== 'PENDING_PAYMENT'"
                @click="payOrder(scope.row)">
                付款
              </el-button>
              <el-button 
                type="success" 
                size="mini" 
                :disabled="!canShip(scope.row)"
                @click="shipOrder(scope.row)">
                发货
              </el-button>
              <el-button 
                type="warning" 
                size="mini" 
                :disabled="scope.row.status !== 'SHIPPED'"
                @click="deliverOrder(scope.row)">
                收货
              </el-button>
              <el-button 
                type="info" 
                size="mini" 
                :disabled="scope.row.status !== 'DELIVERED'"
                @click="completeOrder(scope.row)">
                完成
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog title="新建订单" :visible.sync="createDialogVisible" width="700px">
      <el-form :model="createForm" label-width="100px" label-position="left">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户ID">
              <el-input v-model="createForm.userId" placeholder="请输入用户ID"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用户姓名">
              <el-input v-model="createForm.userName" placeholder="请输入用户姓名"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="销售员ID">
              <el-input v-model="createForm.salesPersonId" placeholder="可选，填则计算佣金"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="销售员姓名">
              <el-input v-model="createForm.salesPersonName" placeholder="可选"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="订单优惠">
          <el-input-number v-model="createForm.discountAmount" :min="0" :precision="2" style="width: 200px;"></el-input-number>
        </el-form-item>
      </el-form>

      <el-divider content-position="left">选择商品</el-divider>
      
      <div style="margin-bottom: 15px;">
        <el-button type="primary" size="mini" @click="addProductItem">
          <i class="el-icon-plus"></i> 添加商品
        </el-button>
      </div>

      <el-table :data="createForm.items" style="width: 100%">
        <el-table-column label="商品" width="250">
          <template slot-scope="scope">
            <el-select 
              v-model="scope.row.productId" 
              placeholder="选择商品" 
              style="width: 100%;"
              @change="onProductChange(scope.row, scope.row.productId)">
              <el-option
                v-for="p in products"
                :key="p.id"
                :label="p.name + ' (¥' + p.price + ')'"
                :value="p.id">
              </el-option>
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120">
          <template slot-scope="scope">
            <el-input-number 
              v-model="scope.row.unitPrice" 
              :min="0" 
              :precision="2"
              style="width: 100px;"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="120">
          <template slot-scope="scope">
            <el-input-number 
              v-model="scope.row.quantity" 
              :min="1"
              style="width: 100px;"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column label="优惠金额" width="120">
          <template slot-scope="scope">
            <el-input-number 
              v-model="scope.row.discountAmount" 
              :min="0" 
              :precision="2"
              style="width: 100px;"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120">
          <template slot-scope="scope">
            <span style="font-weight: bold; color: #409EFF;">
              ¥{{ calculateItemTotal(scope.row) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template slot-scope="scope">
            <el-button 
              type="danger" 
              size="mini"
              :disabled="createForm.items.length <= 1"
              @click="removeProductItem(scope.$index)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-row type="flex" justify="end" style="margin-top: 20px;">
        <div style="font-size: 16px;">
          订单总金额：<span style="color: #f56c6c; font-weight: bold; font-size: 18px;">¥{{ calculateOrderTotal }}</span>
        </div>
      </el-row>

      <span slot="footer" class="dialog-footer">
        <el-button @click="createDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitCreateOrder" :loading="creating">创建订单</el-button>
      </span>
    </el-dialog>

    <el-dialog title="申请售后" :visible.sync="applyDialogVisible" width="500px">
      <el-form :model="applyForm" label-width="100px">
        <el-form-item label="订单号">
          <el-input :value="applyForm.orderNo" disabled></el-input>
        </el-form-item>
        <el-form-item label="商品">
          <el-input :value="applyForm.productName" disabled></el-input>
        </el-form-item>
        <el-form-item label="实付金额">
          <el-input :value="'¥' + applyForm.paidAmount" disabled></el-input>
        </el-form-item>
        <el-form-item label="售后类型">
          <el-select v-model="applyForm.type" placeholder="请选择售后类型" style="width: 100%;">
            <el-option 
              v-for="item in afterSaleTypes" 
              :key="item.value" 
              :label="item.label" 
              :value="item.value"
              :disabled="item.value === 'RETURN_REFUND' && !canReturnRefund(currentOrder)">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="申请金额">
          <el-input-number 
            v-model="applyForm.applyAmount" 
            :min="0" 
            :max="applyForm.paidAmount"
            :precision="2"
            :step="1"
            style="width: 100%;">
          </el-input-number>
        </el-form-item>
        <el-form-item label="售后原因">
          <el-input 
            v-model="applyForm.reason" 
            type="textarea" 
            :rows="3"
            placeholder="请输入售后原因">
          </el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="applyDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitApply" :loading="submitting">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getOrderList, getOrderItems, payOrder, shipOrder, deliverOrder, completeOrder, createOrder } from '@/api/order'
import { applyAfterSale } from '@/api/aftersale'
import { getProductList } from '@/api/product'

export default {
  name: 'OrderList',
  data() {
    return {
      loading: false,
      orders: [],
      products: [],
      applyDialogVisible: false,
      createDialogVisible: false,
      submitting: false,
      creating: false,
      currentOrder: null,
      currentItem: null,
      applyForm: {
        orderNo: '',
        productName: '',
        paidAmount: 0,
        type: '',
        applyAmount: 0,
        reason: ''
      },
      createForm: {
        userId: 'U' + Math.floor(Math.random() * 1000),
        userName: '',
        salesPersonId: '',
        salesPersonName: '',
        discountAmount: 0,
        items: []
      },
      afterSaleTypes: [
        { label: '退货退款', value: 'RETURN_REFUND' },
        { label: '仅退款', value: 'REFUND_ONLY' }
      ]
    }
  },
  computed: {
    calculateOrderTotal() {
      let total = 0
      for (let item of this.createForm.items) {
        total += parseFloat(this.calculateItemTotal(item))
      }
      return total.toFixed(2)
    }
  },
  created() {
    this.loadOrders()
    this.loadProducts()
  },
  methods: {
    async loadProducts() {
      try {
        const res = await getProductList()
        this.products = res.data || []
      } catch (e) {
        console.error('Failed to load products:', e)
      }
    },
    async loadOrders() {
      this.loading = true
      try {
        const res = await getOrderList()
        this.orders = res.data || []
        
        for (let order of this.orders) {
          order.items = []
          try {
            const itemsRes = await getOrderItems(order.orderNo)
            order.items = itemsRes.data || []
          } catch (e) {
            console.error('Failed to load order items:', e)
          }
        }
      } catch (e) {
        console.error('Failed to load orders:', e)
      } finally {
        this.loading = false
      }
    },
    getStatusType(status) {
      const map = {
        'PENDING_PAYMENT': 'warning',
        'PAID': 'primary',
        'SHIPPED': 'info',
        'DELIVERED': 'success',
        'COMPLETED': 'success',
        'PARTIALLY_REFUNDED': 'warning',
        'FULLY_REFUNDED': 'danger',
        'CANCELLED': 'info'
      }
      return map[status] || 'info'
    },
    getStatusText(status) {
      const map = {
        'PENDING_PAYMENT': '待付款',
        'PAID': '已付款',
        'SHIPPED': '已发货',
        'DELIVERED': '已收货',
        'COMPLETED': '已完成',
        'PARTIALLY_REFUNDED': '部分退款',
        'FULLY_REFUNDED': '全额退款',
        'CANCELLED': '已取消'
      }
      return map[status] || status
    },
    canReturnRefund(order) {
      if (!order) return false
      return ['SHIPPED', 'DELIVERED', 'COMPLETED'].includes(order.status)
    },
    canApplyAfterSale(order, item) {
      if (item.hasAfterSale) return false
      if (['FULLY_REFUNDED', 'CANCELLED', 'PENDING_PAYMENT'].includes(order.status)) return false
      return true
    },
    hasAfterSaleItem(order) {
      if (!order || !order.items || order.items.length === 0) return false
      return order.items.some(item => item.hasAfterSale)
    },
    canShip(order) {
      if (!order) return false
      if (order.status !== 'PAID') return false
      if (this.hasAfterSaleItem(order)) return false
      return true
    },
    openApplyDialog(order, item) {
      this.currentOrder = order
      this.currentItem = item
      this.applyForm = {
        orderNo: order.orderNo,
        productName: item.productName,
        paidAmount: item.paidAmount,
        type: this.canReturnRefund(order) ? 'RETURN_REFUND' : 'REFUND_ONLY',
        applyAmount: item.paidAmount,
        reason: ''
      }
      this.applyDialogVisible = true
    },
    async submitApply() {
      if (!this.applyForm.type) {
        this.$message.warning('请选择售后类型')
        return
      }
      if (!this.applyForm.applyAmount || this.applyForm.applyAmount <= 0) {
        this.$message.warning('请输入申请金额')
        return
      }
      if (!this.applyForm.reason) {
        this.$message.warning('请输入售后原因')
        return
      }

      this.submitting = true
      try {
        const data = {
          orderNo: this.applyForm.orderNo,
          orderItemId: this.currentItem.id,
          type: this.applyForm.type,
          applyAmount: this.applyForm.applyAmount,
          reason: this.applyForm.reason
        }
        await applyAfterSale(data)
        this.$message.success('申请售后成功')
        this.applyDialogVisible = false
        this.loadOrders()
      } catch (e) {
        console.error('Failed to apply after-sale:', e)
      } finally {
        this.submitting = false
      }
    },
    openCreateOrderDialog() {
      this.createForm = {
        userId: 'U' + Math.floor(Math.random() * 1000),
        userName: '',
        salesPersonId: '',
        salesPersonName: '',
        discountAmount: 0,
        items: [
          {
            productId: null,
            unitPrice: 0,
            quantity: 1,
            discountAmount: 0
          }
        ]
      }
      this.createDialogVisible = true
    },
    addProductItem() {
      this.createForm.items.push({
        productId: null,
        unitPrice: 0,
        quantity: 1,
        discountAmount: 0
      })
    },
    removeProductItem(index) {
      this.createForm.items.splice(index, 1)
    },
    onProductChange(row, productId) {
      const product = this.products.find(p => p.id === productId)
      if (product) {
        row.unitPrice = product.price
      }
    },
    calculateItemTotal(item) {
      const total = (item.unitPrice || 0) * (item.quantity || 0) - (item.discountAmount || 0)
      return total.toFixed(2)
    },
    async submitCreateOrder() {
      if (!this.createForm.userId) {
        this.$message.warning('请输入用户ID')
        return
      }
      if (this.createForm.items.length === 0) {
        this.$message.warning('请至少添加一个商品')
        return
      }
      for (let item of this.createForm.items) {
        if (!item.productId) {
          this.$message.warning('请选择商品')
          return
        }
        if (!item.unitPrice || item.unitPrice <= 0) {
          this.$message.warning('商品单价必须大于0')
          return
        }
        if (!item.quantity || item.quantity <= 0) {
          this.$message.warning('商品数量必须大于0')
          return
        }
      }

      this.creating = true
      try {
        const data = {
          userId: this.createForm.userId,
          userName: this.createForm.userName,
          salesPersonId: this.createForm.salesPersonId || null,
          salesPersonName: this.createForm.salesPersonName || null,
          discountAmount: this.createForm.discountAmount,
          items: this.createForm.items.map(item => ({
            productId: item.productId,
            unitPrice: item.unitPrice,
            quantity: item.quantity,
            discountAmount: item.discountAmount
          }))
        }
        await createOrder(data)
        this.$message.success('订单创建成功')
        this.createDialogVisible = false
        this.loadOrders()
      } catch (e) {
        console.error('Failed to create order:', e)
      } finally {
        this.creating = false
      }
    },
    async payOrder(order) {
      try {
        await payOrder(order.orderNo)
        this.$message.success('付款成功')
        this.loadOrders()
      } catch (e) {
        console.error('Failed to pay order:', e)
      }
    },
    async shipOrder(order) {
      try {
        await shipOrder(order.orderNo)
        this.$message.success('发货成功')
        this.loadOrders()
      } catch (e) {
        console.error('Failed to ship order:', e)
      }
    },
    async deliverOrder(order) {
      try {
        await deliverOrder(order.orderNo)
        this.$message.success('收货成功')
        this.loadOrders()
      } catch (e) {
        console.error('Failed to deliver order:', e)
      }
    },
    async completeOrder(order) {
      try {
        await completeOrder(order.orderNo)
        this.$message.success('订单已完成')
        this.loadOrders()
      } catch (e) {
        console.error('Failed to complete order:', e)
      }
    }
  }
}
</script>

<style scoped>
.order-list {
  min-height: 100%;
}
</style>
