<template>
  <div class="order-list">
    <div class="page-header">
      <h2>订单管理</h2>
    </div>

    <!-- Status Tabs -->
    <el-card class="tabs-card">
      <el-radio-group v-model="currentStatus" @change="fetchOrders">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="PENDING">待处理</el-radio-button>
        <el-radio-button label="PREPARING">制作中</el-radio-button>
        <el-radio-button label="READY">已完成</el-radio-button>
        <el-radio-button label="COMPLETED">已送达</el-radio-button>
        <el-radio-button label="CANCELLED">已取消</el-radio-button>
      </el-radio-group>
    </el-card>

    <!-- Order Table -->
    <el-card>
      <el-table :data="orders" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="guestName" label="访客" width="100" />
        <el-table-column prop="tableNumber" label="桌号" width="80" />
        <el-table-column label="菜品" min-width="200">
          <template #default="{ row }">
            <div class="order-items">
              <span v-for="item in row.items" :key="item.id" class="item-tag">
                {{ item.recipeName }} x{{ item.quantity }}
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="金额" width="100">
          <template #default="{ row }">
            ¥{{ row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" @click="showDetail(row)">详情</el-button>
            <el-dropdown v-if="row.status !== 'COMPLETED' && row.status !== 'CANCELLED'" @command="(cmd) => handleStatusChange(row, cmd)">
              <el-button text type="primary">
                状态<el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-if="row.status === 'PENDING'" command="PREPARING">开始制作</el-dropdown-item>
                  <el-dropdown-item v-if="row.status === 'PREPARING'" command="READY">制作完成</el-dropdown-item>
                  <el-dropdown-item v-if="row.status === 'READY'" command="COMPLETED">已送达</el-dropdown-item>
                  <el-dropdown-item command="CANCELLED" divided>取消订单</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchOrders"
          @current-change="fetchOrders"
        />
      </div>
    </el-card>

    <!-- Detail Dialog -->
    <el-dialog v-model="detailVisible" title="订单详情" width="500px">
      <el-descriptions :column="1" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="访客">{{ currentOrder.guestName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="桌号">{{ currentOrder.tableNumber || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ currentOrder.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusText(currentOrder.status) }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>

      <div class="order-items-detail" v-if="currentOrder">
        <h4>订单明细</h4>
        <el-table :data="currentOrder.items" size="small">
          <el-table-column prop="recipeName" label="菜品" />
          <el-table-column prop="price" label="单价" width="80">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="60" />
          <el-table-column prop="subtotal" label="小计" width="80">
            <template #default="{ row }">¥{{ row.subtotal }}</template>
          </el-table-column>
        </el-table>
        <div class="total-amount">
          合计: <span>¥{{ currentOrder.totalAmount }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getOrders, updateOrderStatus } from '@/api/order'

const loading = ref(false)
const orders = ref([])
const currentStatus = ref('')

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const detailVisible = ref(false)
const currentOrder = ref(null)

const statusMap = {
  PENDING: { text: '待处理', type: 'warning' },
  PREPARING: { text: '制作中', type: 'primary' },
  READY: { text: '已完成', type: 'success' },
  COMPLETED: { text: '已送达', type: 'info' },
  CANCELLED: { text: '已取消', type: 'danger' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await getOrders({
      page: pagination.page,
      size: pagination.size,
      status: currentStatus.value || undefined
    })
    orders.value = res.data.records
    pagination.total = res.data.total
  } finally {
    loading.value = false
  }
}

const showDetail = (order) => {
  currentOrder.value = order
  detailVisible.value = true
}

const handleStatusChange = async (order, status) => {
  await updateOrderStatus(order.id, status)
  ElMessage.success('状态已更新')
  fetchOrders()
}

onMounted(fetchOrders)
</script>

<style lang="scss" scoped>
.order-list {
  .page-header {
    margin-bottom: 20px;

    h2 {
      margin: 0;
    }
  }

  .tabs-card {
    margin-bottom: 20px;
  }

  .order-items {
    .item-tag {
      display: inline-block;
      background: #f4f4f5;
      padding: 2px 8px;
      border-radius: 4px;
      margin: 2px;
      font-size: 12px;
    }
  }

  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }

  .order-items-detail {
    margin-top: 20px;

    h4 {
      margin-bottom: 10px;
    }

    .total-amount {
      text-align: right;
      margin-top: 10px;
      font-size: 16px;

      span {
        font-weight: 600;
        color: #f56c6c;
      }
    }
  }
}
</style>
