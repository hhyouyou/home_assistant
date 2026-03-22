<template>
  <div class="recipe-edit">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑菜谱' : '添加菜谱' }}</h2>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <el-card>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 800px">
        <!-- Image Upload -->
        <el-form-item label="菜品图片">
          <el-upload
            class="image-uploader"
            :show-file-list="false"
            :before-upload="beforeUpload"
            :http-request="handleUpload"
          >
            <el-image v-if="form.imageUrl" :src="form.imageUrl" fit="cover" class="preview-image" />
            <el-icon v-else class="upload-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <!-- Basic Info -->
        <el-form-item label="菜名" prop="name">
          <el-input v-model="form.name" placeholder="请输入菜名" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类" prop="category">
              <el-select v-model="form.category" placeholder="选择分类" allow-create filterable>
                <el-option label="荤菜" value="荤菜" />
                <el-option label="素菜" value="素菜" />
                <el-option label="汤类" value="汤类" />
                <el-option label="主食" value="主食" />
                <el-option label="甜点" value="甜点" />
                <el-option label="饮品" value="饮品" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" placeholder="价格" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="菜品简介" />
        </el-form-item>

        <el-form-item label="标签">
          <el-input v-model="form.tags" placeholder="多个标签用逗号分隔，如：辣,下饭" />
        </el-form-item>

        <!-- Ingredients -->
        <el-form-item label="食材">
          <div class="dynamic-list">
            <div v-for="(item, index) in form.ingredients" :key="index" class="list-item">
              <el-input v-model="item.name" placeholder="食材名称" style="width: 150px" />
              <el-input v-model="item.amount" placeholder="用量" style="width: 100px" />
              <el-button type="danger" text @click="form.ingredients.splice(index, 1)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
            <el-button type="primary" text @click="form.ingredients.push({ name: '', amount: '' })">
              <el-icon><Plus /></el-icon> 添加食材
            </el-button>
          </div>
        </el-form-item>

        <!-- Steps -->
        <el-form-item label="制作步骤">
          <div class="dynamic-list">
            <div v-for="(step, index) in form.steps" :key="index" class="list-item step-item">
              <span class="step-number">{{ index + 1 }}</span>
              <el-input v-model="step.content" type="textarea" :rows="2" placeholder="步骤描述" />
              <el-button type="danger" text @click="form.steps.splice(index, 1)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
            <el-button type="primary" text @click="form.steps.push({ order: form.steps.length + 1, content: '' })">
              <el-icon><Plus /></el-icon> 添加步骤
            </el-button>
          </div>
        </el-form-item>

        <!-- Other Info -->
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="难度">
              <el-rate v-model="form.difficulty" :max="5" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="准备时间">
              <el-input-number v-model="form.prepTime" :min="0" placeholder="分钟" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="烹饪时间">
              <el-input-number v-model="form.cookTime" :min="0" placeholder="分钟" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="份量">
          <el-input-number v-model="form.servings" :min="1" placeholder="几人份" />
        </el-form-item>

        <el-form-item label="是否上架">
          <el-switch v-model="form.isAvailable" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getRecipeById, createRecipe, updateRecipe } from '@/api/recipe'
import { uploadImage } from '@/api/upload'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)

const formRef = ref()
const saving = ref(false)

const form = reactive({
  name: '',
  description: '',
  imageUrl: '',
  category: '',
  tags: '',
  price: null,
  difficulty: 1,
  prepTime: null,
  cookTime: null,
  servings: 2,
  isAvailable: true,
  ingredients: [],
  steps: []
})

const rules = {
  name: [{ required: true, message: '请输入菜名', trigger: 'blur' }]
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB')
    return false
  }
  return true
}

const handleUpload = async ({ file }) => {
  try {
    const res = await uploadImage(file)
    form.imageUrl = res.data.url
    ElMessage.success('上传成功')
  } catch (e) {
    // Error handled in interceptor
  }
}

const fetchRecipe = async () => {
  if (!isEdit.value) return

  try {
    const res = await getRecipeById(route.params.id)
    const data = res.data

    // Parse JSON fields
    let ingredients = []
    let steps = []
    try {
      ingredients = data.ingredients ? JSON.parse(data.ingredients) : []
      steps = data.steps ? JSON.parse(data.steps) : []
    } catch (e) {
      // ignore
    }

    Object.assign(form, {
      ...data,
      ingredients,
      steps
    })
  } catch (e) {
    router.push('/admin/recipes')
  }
}

const handleSave = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const data = {
      ...form,
      ingredients: form.ingredients.filter(i => i.name),
      steps: form.steps.filter(s => s.content).map((s, i) => ({ ...s, order: i + 1 }))
    }

    if (isEdit.value) {
      await updateRecipe(route.params.id, data)
      ElMessage.success('更新成功')
    } else {
      await createRecipe(data)
      ElMessage.success('创建成功')
    }
    router.push('/admin/recipes')
  } finally {
    saving.value = false
  }
}

onMounted(fetchRecipe)
</script>

<style lang="scss" scoped>
.recipe-edit {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 {
      margin: 0;
    }
  }

  .image-uploader {
    width: 200px;
    height: 200px;
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    overflow: hidden;
    display: flex;
    align-items: center;
    justify-content: center;

    &:hover {
      border-color: #409eff;
    }

    .preview-image {
      width: 100%;
      height: 100%;
    }

    .upload-icon {
      font-size: 28px;
      color: #8c939d;
    }
  }

  .dynamic-list {
    width: 100%;

    .list-item {
      display: flex;
      align-items: center;
      gap: 10px;
      margin-bottom: 10px;

      &.step-item {
        align-items: flex-start;

        .step-number {
          width: 24px;
          height: 24px;
          background: #409eff;
          color: #fff;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 12px;
          flex-shrink: 0;
          margin-top: 6px;
        }
      }
    }
  }
}
</style>
