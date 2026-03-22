<template>
  <div class="menu-page">
    <!-- Category Filter -->
    <div class="category-filter">
      <el-radio-group v-model="currentCategory" @change="fetchRecipes">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button v-for="cat in categories" :key="cat" :label="cat">{{ cat }}</el-radio-button>
      </el-radio-group>
    </div>

    <!-- Recipe Grid -->
    <div class="recipe-grid" v-loading="loading">
      <div
        v-for="recipe in recipes"
        :key="recipe.id"
        class="recipe-card"
        @click="goToDetail(recipe.id)"
      >
        <div class="card-image">
          <el-image :src="recipe.imageUrl || '/default-recipe.png'" fit="cover" />
          <div v-if="recipe.price" class="price-tag">¥{{ recipe.price }}</div>
        </div>
        <div class="card-content">
          <h3 class="recipe-name">{{ recipe.name }}</h3>
          <div class="recipe-meta">
            <span v-if="recipe.difficulty">
              <el-rate v-model="recipe.difficulty" disabled :max="5" size="small" />
            </span>
            <span v-if="recipe.prepTime || recipe.cookTime" class="time">
              <el-icon><Clock /></el-icon>
              {{ recipe.prepTime || 0 + recipe.cookTime || 0 }}分钟
            </span>
          </div>
          <p v-if="recipe.description" class="recipe-desc">{{ recipe.description }}</p>
        </div>
        <div class="card-actions">
          <el-button type="primary" size="small" @click.stop="addToCart(recipe)">
            <el-icon><ShoppingCart /></el-icon>
            点单
          </el-button>
        </div>
      </div>
    </div>

    <!-- Empty State -->
    <el-empty v-if="!loading && recipes.length === 0" description="暂无菜品" />

    <!-- Pagination -->
    <div class="pagination-wrapper" v-if="pagination.total > 0">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        layout="prev, pager, next"
        @current-change="fetchRecipes"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getRecipes, getCategories } from '@/api/recipe'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const cartStore = useCartStore()

const loading = ref(false)
const recipes = ref([])
const categories = ref([])
const currentCategory = ref('')

const pagination = reactive({
  page: 1,
  size: 12,
  total: 0
})

const fetchRecipes = async () => {
  loading.value = true
  try {
    const res = await getRecipes({
      page: pagination.page,
      size: pagination.size,
      category: currentCategory.value || undefined,
      availableOnly: true
    })
    recipes.value = res.data.records
    pagination.total = res.data.total
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data
  } catch (e) {
    // ignore
  }
}

const goToDetail = (id) => {
  router.push(`/recipe/${id}`)
}

const addToCart = (recipe) => {
  cartStore.addItem(recipe)
  ElMessage.success(`已添加「${recipe.name}」到点单`)
}

onMounted(() => {
  fetchRecipes()
  fetchCategories()
})
</script>

<style lang="scss" scoped>
.menu-page {
  .category-filter {
    margin-bottom: 20px;
    padding: 16px;
    background: #fff;
    border-radius: 8px;
  }

  .recipe-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 20px;
  }

  .recipe-card {
    background: #fff;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    cursor: pointer;
    transition: transform 0.2s, box-shadow 0.2s;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
    }

    .card-image {
      position: relative;
      height: 180px;

      .el-image {
        width: 100%;
        height: 100%;
      }

      .price-tag {
        position: absolute;
        top: 10px;
        right: 10px;
        background: #f56c6c;
        color: #fff;
        padding: 4px 12px;
        border-radius: 20px;
        font-weight: 600;
      }
    }

    .card-content {
      padding: 16px;

      .recipe-name {
        margin: 0 0 8px;
        font-size: 16px;
        color: #303133;
      }

      .recipe-meta {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 8px;
        color: #909399;
        font-size: 13px;

        .time {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }

      .recipe-desc {
        margin: 0;
        color: #909399;
        font-size: 13px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
    }

    .card-actions {
      padding: 0 16px 16px;
      display: flex;
      justify-content: flex-end;
    }
  }

  .pagination-wrapper {
    display: flex;
    justify-content: center;
    margin-top: 30px;
  }
}
</style>
