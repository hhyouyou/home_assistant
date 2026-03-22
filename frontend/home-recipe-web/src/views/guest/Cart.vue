<template>
  <div class="cart-page">
    <h2 class="page-title">我的点单</h2>

    <!-- Empty State -->
    <el-empty v-if="cartStore.items.length === 0" description="还没有选择菜品">
      <el-button type="primary" @click="$router.push('/')">去点单</el-button>
    </el-empty>

    <!-- Cart Content -->
    <template v-else>
      <el-card class="cart-card">
        <!-- Cart Items -->
        <div class="cart-items">
          <div v-for="item in cartStore.items" :key="item.recipeId" class="cart-item">
            <el-image
              :src="item.imageUrl || '/default-recipe.png'"
              fit="cover"
              class="item-image"
            />
            <div class="item-info">
              <h4>{{ item.name }}</h4>
              <p class="item-price">¥{{ item.price }}</p>
            </div>
            <div class="item-actions">
              <el-button size="small" :disabled="item.quantity <= 1" @click="updateQuantity(item.recipeId, item.quantity - 1)">-</el-button>
              <span class="quantity">{{ item.quantity }}</span>
              <el-button size="small" @click="updateQuantity(item.recipeId, item.quantity + 1)">+</el-button>
              <el-button type="danger" size="small" text @click="removeItem(item.recipeId)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
        </div>

        <!-- Total -->
        <div class="cart-total">
          <span>共 {{ cartStore.totalItems }} 件</span>
          <span class="total-amount">合计: ¥{{ cartStore.totalAmount.toFixed(2) }}</span>
        </div>
      </el-card>

      <!-- Guest Info -->
      <el-card class="guest-info-card">
        <h3>访客信息</h3>
        <el-form :model="guestInfo" label-width="80px">
          <el-form-item label="姓名">
            <el-input v-model="guestInfo.guestName" placeholder="您的称呼" />
          </el-form-item>
          <el-form-item label="桌号">
            <el-input v-model="guestInfo.tableNumber" placeholder="就餐桌号" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="guestInfo.remark" type="textarea" :rows="2" placeholder="其他要求" />
          </el-form-item>
        </el-form>
      </el-card>

      <!-- Submit -->
      <div class="submit-wrapper">
        <el-button type="primary" size="large" :loading="submitting" @click="submitOrder">
          提交点单 (¥{{ cartStore.totalAmount.toFixed(2) }})
        </el-button>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useCartStore } from '@/stores/cart'
import { createOrder } from '@/api/order'

const router = useRouter()
const cartStore = useCartStore()

const submitting = ref(false)

const guestInfo = reactive({
  guestName: '',
  tableNumber: '',
  remark: ''
})

const updateQuantity = (recipeId, quantity) => {
  cartStore.updateQuantity(recipeId, quantity)
}

const removeItem = (recipeId) => {
  cartStore.removeItem(recipeId)
}

const submitOrder = async () => {
  if (cartStore.items.length === 0) {
    ElMessage.warning('请先选择菜品')
    return
  }

  if (!guestInfo.guestName) {
    ElMessage.warning('请填写您的称呼')
    return
  }

  submitting.value = true
  try {
    const orderData = {
      ...guestInfo,
      items: cartStore.items.map(item => ({
        recipeId: item.recipeId,
        quantity: item.quantity
      }))
    }

    const res = await createOrder(orderData)

    ElMessageBox.alert(
      `您的订单号: ${res.data.orderNo}`,
      '点单成功',
      {
        confirmButtonText: '确定',
        type: 'success'
      }
    )

    cartStore.clear()
    guestInfo.guestName = ''
    guestInfo.tableNumber = ''
    guestInfo.remark = ''

    router.push('/')
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
.cart-page {
  max-width: 600px;
  margin: 0 auto;

  .page-title {
    margin-bottom: 20px;
    color: #303133;
  }

  .cart-card {
    margin-bottom: 20px;

    .cart-items {
      .cart-item {
        display: flex;
        align-items: center;
        gap: 16px;
        padding: 16px 0;
        border-bottom: 1px solid #ebeef5;

        &:last-child {
          border-bottom: none;
        }

        .item-image {
          width: 80px;
          height: 80px;
          border-radius: 8px;
          flex-shrink: 0;
        }

        .item-info {
          flex: 1;

          h4 {
            margin: 0 0 8px;
            color: #303133;
          }

          .item-price {
            margin: 0;
            color: #f56c6c;
            font-weight: 600;
          }
        }

        .item-actions {
          display: flex;
          align-items: center;
          gap: 8px;

          .quantity {
            width: 30px;
            text-align: center;
            font-weight: 600;
          }
        }
      }
    }

    .cart-total {
      display: flex;
      justify-content: space-between;
      padding-top: 16px;
      margin-top: 8px;
      border-top: 1px solid #ebeef5;
      color: #606266;

      .total-amount {
        font-size: 18px;
        font-weight: 600;
        color: #f56c6c;
      }
    }
  }

  .guest-info-card {
    margin-bottom: 20px;

    h3 {
      margin: 0 0 16px;
      color: #303133;
    }
  }

  .submit-wrapper {
    text-align: center;

    .el-button {
      width: 100%;
      max-width: 300px;
    }
  }
}
</style>
