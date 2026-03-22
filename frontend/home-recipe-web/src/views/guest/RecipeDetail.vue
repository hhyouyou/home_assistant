<template>
  <div class="recipe-detail" v-loading="loading">
    <template v-if="recipe">
      <!-- Back Button -->
      <div class="back-nav">
        <el-button text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon>
          返回菜单
        </el-button>
      </div>

      <el-card class="detail-card">
        <div class="detail-content">
          <!-- Image -->
          <div class="recipe-image">
            <el-image :src="recipe.imageUrl || '/default-recipe.png'" fit="cover" />
            <div v-if="recipe.price" class="price-badge">¥{{ recipe.price }}</div>
          </div>

          <!-- Info -->
          <div class="recipe-info">
            <h1 class="recipe-title">{{ recipe.name }}</h1>

            <div class="meta-tags">
              <el-tag v-if="recipe.category">{{ recipe.category }}</el-tag>
              <span v-if="recipe.difficulty" class="difficulty">
                难度: <el-rate v-model="recipe.difficulty" disabled :max="5" size="small" />
              </span>
            </div>

            <div class="time-info">
              <div v-if="recipe.prepTime">
                <el-icon><Timer /></el-icon>
                准备: {{ recipe.prepTime }}分钟
              </div>
              <div v-if="recipe.cookTime">
                <el-icon><Clock /></el-icon>
                烹饪: {{ recipe.cookTime }}分钟
              </div>
              <div v-if="recipe.servings">
                <el-icon><User /></el-icon>
                份量: {{ recipe.servings }}人份
              </div>
            </div>

            <p v-if="recipe.description" class="description">{{ recipe.description }}</p>

            <!-- Tags -->
            <div v-if="recipe.tags" class="tags">
              <el-tag v-for="tag in recipe.tags.split(',')" :key="tag" type="info" size="small">
                {{ tag.trim() }}
              </el-tag>
            </div>

            <!-- Actions -->
            <div class="actions">
              <div class="quantity-selector">
                <el-button :disabled="quantity <= 1" @click="quantity--">-</el-button>
                <span class="quantity">{{ quantity }}</span>
                <el-button @click="quantity++">+</el-button>
              </div>
              <el-button type="primary" size="large" @click="handleAddToCart">
                <el-icon><ShoppingCart /></el-icon>
                加入点单
              </el-button>
            </div>
          </div>
        </div>

        <!-- Ingredients & Steps -->
        <el-divider />

        <el-row :gutter="40">
          <el-col :md="10" :sm="24">
            <div class="section">
              <h3><el-icon><List /></el-icon> 食材清单</h3>
              <ul v-if="ingredients.length" class="ingredient-list">
                <li v-for="(item, index) in ingredients" :key="index">
                  <span class="name">{{ item.name }}</span>
                  <span class="amount">{{ item.amount }}</span>
                </li>
              </ul>
              <el-empty v-else description="暂无食材信息" :image-size="60" />
            </div>
          </el-col>

          <el-col :md="14" :sm="24">
            <div class="section">
              <h3><el-icon><Document /></el-icon> 制作步骤</h3>
              <ol v-if="steps.length" class="step-list">
                <li v-for="(step, index) in steps" :key="index">
                  <div class="step-content">{{ step.content }}</div>
                </li>
              </ol>
              <el-empty v-else description="暂无步骤信息" :image-size="60" />
            </div>
          </el-col>
        </el-row>
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getRecipeById } from '@/api/recipe'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()

const loading = ref(false)
const recipe = ref(null)
const quantity = ref(1)

const ingredients = computed(() => {
  if (!recipe.value?.ingredients) return []
  try {
    return JSON.parse(recipe.value.ingredients)
  } catch {
    return []
  }
})

const steps = computed(() => {
  if (!recipe.value?.steps) return []
  try {
    return JSON.parse(recipe.value.steps)
  } catch {
    return []
  }
})

const fetchRecipe = async () => {
  loading.value = true
  try {
    const res = await getRecipeById(route.params.id)
    recipe.value = res.data
  } catch (e) {
    router.push('/')
  } finally {
    loading.value = false
  }
}

const handleAddToCart = () => {
  for (let i = 0; i < quantity.value; i++) {
    cartStore.addItem(recipe.value)
  }
  ElMessage.success(`已添加 ${quantity.value} 份「${recipe.value.name}」到点单`)
  quantity.value = 1
}

onMounted(fetchRecipe)
</script>

<style lang="scss" scoped>
.recipe-detail {
  max-width: 1000px;
  margin: 0 auto;

  .back-nav {
    margin-bottom: 16px;
  }

  .detail-card {
    .detail-content {
      display: flex;
      gap: 40px;

      @media (max-width: 768px) {
        flex-direction: column;
      }
    }

    .recipe-image {
      flex-shrink: 0;
      width: 400px;
      height: 300px;
      border-radius: 8px;
      overflow: hidden;
      position: relative;

      @media (max-width: 768px) {
        width: 100%;
        height: 250px;
      }

      .el-image {
        width: 100%;
        height: 100%;
      }

      .price-badge {
        position: absolute;
        bottom: 16px;
        right: 16px;
        background: #f56c6c;
        color: #fff;
        padding: 8px 20px;
        border-radius: 20px;
        font-size: 20px;
        font-weight: 600;
      }
    }

    .recipe-info {
      flex: 1;

      .recipe-title {
        margin: 0 0 16px;
        font-size: 28px;
        color: #303133;
      }

      .meta-tags {
        display: flex;
        align-items: center;
        gap: 16px;
        margin-bottom: 16px;

        .difficulty {
          display: flex;
          align-items: center;
          gap: 8px;
          color: #606266;
        }
      }

      .time-info {
        display: flex;
        gap: 20px;
        margin-bottom: 16px;
        color: #909399;

        > div {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }

      .description {
        color: #606266;
        line-height: 1.6;
        margin-bottom: 16px;
      }

      .tags {
        display: flex;
        gap: 8px;
        margin-bottom: 24px;
      }

      .actions {
        display: flex;
        gap: 16px;
        align-items: center;

        .quantity-selector {
          display: flex;
          align-items: center;
          gap: 8px;

          .quantity {
            width: 40px;
            text-align: center;
            font-size: 18px;
            font-weight: 600;
          }
        }
      }
    }
  }

  .section {
    h3 {
      display: flex;
      align-items: center;
      gap: 8px;
      color: #303133;
      margin-bottom: 16px;
    }
  }

  .ingredient-list {
    list-style: none;
    padding: 0;
    margin: 0;

    li {
      display: flex;
      justify-content: space-between;
      padding: 10px 0;
      border-bottom: 1px dashed #ebeef5;

      .name {
        color: #303133;
      }

      .amount {
        color: #909399;
      }
    }
  }

  .step-list {
    padding-left: 0;
    list-style: none;
    counter-reset: step;

    li {
      position: relative;
      padding-left: 40px;
      margin-bottom: 20px;
      counter-increment: step;

      &::before {
        content: counter(step);
        position: absolute;
        left: 0;
        top: 0;
        width: 28px;
        height: 28px;
        background: #409eff;
        color: #fff;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 14px;
        font-weight: 600;
      }

      .step-content {
        padding-top: 4px;
        color: #606266;
        line-height: 1.6;
      }
    }
  }
}
</style>
