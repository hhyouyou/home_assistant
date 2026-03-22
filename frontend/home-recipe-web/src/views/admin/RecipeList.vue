<template>
  <div class="recipe-list">
    <div class="page-header">
      <h2>菜谱管理</h2>
      <el-button type="primary" @click="$router.push('/admin/recipes/new')">
        <el-icon><Plus /></el-icon>
        添加菜谱
      </el-button>
    </div>

    <!-- Filters -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="filters">
        <el-form-item label="分类">
          <el-select v-model="filters.category" placeholder="全部分类" clearable style="width: 150px">
            <el-option v-for="cat in categories" :key="cat" :label="cat" :value="cat" />
          </el-select>
        </el-form-item>
        <el-form-item label="搜索">
          <el-input v-model="filters.keyword" placeholder="搜索菜名" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchRecipes">搜索</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Recipe Table -->
    <el-card>
      <el-table :data="recipes" v-loading="loading" stripe>
        <el-table-column label="图片" width="100">
          <template #default="{ row }">
            <el-image
              :src="row.imageUrl || '/default-recipe.png'"
              fit="cover"
              style="width: 60px; height: 60px; border-radius: 4px"
            />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="菜名" min-width="120" />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">
            ¥{{ row.price || '0' }}
          </template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度" width="100">
          <template #default="{ row }">
            <el-rate v-model="row.difficulty" disabled :max="5" />
          </template>
        </el-table-column>
        <el-table-column prop="isAvailable" label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.isAvailable"
              @change="handleToggleAvailability(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="80" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" @click="editRecipe(row.id)">编辑</el-button>
            <el-popconfirm title="确定删除?" @confirm="deleteRecipe(row.id)">
              <template #reference>
                <el-button text type="danger">删除</el-button>
              </template>
            </el-popconfirm>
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
          @size-change="fetchRecipes"
          @current-change="fetchRecipes"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getRecipes, deleteRecipe as deleteRecipeApi, toggleRecipeAvailability, getCategories } from '@/api/recipe'

const router = useRouter()

const loading = ref(false)
const recipes = ref([])
const categories = ref([])

const filters = reactive({
  category: '',
  keyword: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const fetchRecipes = async () => {
  loading.value = true
  try {
    const res = await getRecipes({
      page: pagination.page,
      size: pagination.size,
      category: filters.category || undefined,
      keyword: filters.keyword || undefined,
      availableOnly: false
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

const editRecipe = (id) => {
  router.push(`/admin/recipes/${id}/edit`)
}

const deleteRecipe = async (id) => {
  await deleteRecipeApi(id)
  ElMessage.success('删除成功')
  fetchRecipes()
}

const handleToggleAvailability = async (row) => {
  await toggleRecipeAvailability(row.id)
  ElMessage.success(row.isAvailable ? '已上架' : '已下架')
}

onMounted(() => {
  fetchRecipes()
  fetchCategories()
})
</script>

<style lang="scss" scoped>
.recipe-list {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 {
      margin: 0;
    }
  }

  .filter-card {
    margin-bottom: 20px;
  }

  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>
