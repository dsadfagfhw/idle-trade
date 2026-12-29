<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listCategories } from '@/api/category'
import { createGoods } from '@/api/goods'
import { uploadFile } from '@/api/file'
import type { Category } from '@/types'

const router = useRouter()
const categories = ref<Category[]>([])
const images = ref<string[]>([])
const uploading = ref(false)
const submitting = ref(false)

const form = reactive({
  categoryId: undefined as number | undefined,
  title: '',
  description: '',
  price: undefined as number | undefined,
  originalPrice: undefined as number | undefined,
  condition: 'GOOD',
  location: '',
})

const conditionOptions = [
  { label: '全新', value: 'NEW' },
  { label: '几乎全新', value: 'LIKE_NEW' },
  { label: '成色良好', value: 'GOOD' },
  { label: '正常使用痕迹', value: 'FAIR' },
  { label: '有明显瑕疵', value: 'POOR' },
]

async function handleUpload(options: any) {
  uploading.value = true
  try {
    const res = await uploadFile(options.file)
    images.value.push(res.url)
    options.onSuccess?.(res)
    ElMessage.success('上传成功')
  } catch (e) {
    options.onError?.(e)
    ElMessage.error('上传失败')
  } finally {
    uploading.value = false
  }
}

function removeImage(index: number) {
  images.value.splice(index, 1)
}

async function submit() {
  if (!form.categoryId || !form.title || !form.price) {
    ElMessage.warning('请填写分类、标题和价格')
    return
  }
  submitting.value = true
  try {
    await createGoods({
      categoryId: form.categoryId,
      title: form.title,
      description: form.description || undefined,
      price: form.price,
      originalPrice: form.originalPrice || undefined,
      condition: form.condition,
      images: images.value,
      location: form.location || undefined,
    })
    ElMessage.success('发布成功')
    router.push('/my')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  categories.value = await listCategories()
})
</script>

<template>
  <el-card class="publish">
    <h2>发布闲置</h2>
    <el-form label-width="80px">
      <el-form-item label="标题">
        <el-input v-model="form.title" placeholder="例如：九成新 iPhone 13 128G" maxlength="100" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 200px">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="form.description" type="textarea" :rows="4" maxlength="2000" placeholder="描述物品、使用情况、瑕疵等" />
      </el-form-item>
      <el-form-item label="价格">
        <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="1" />
      </el-form-item>
      <el-form-item label="原价">
        <el-input-number v-model="form.originalPrice" :min="0" :precision="2" :step="1" />
      </el-form-item>
      <el-form-item label="成色">
        <el-select v-model="form.condition" style="width: 200px">
          <el-option v-for="o in conditionOptions" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="地点">
        <el-input v-model="form.location" placeholder="例如：北京市海淀区" maxlength="100" />
      </el-form-item>
      <el-form-item label="图片">
        <el-upload :http-request="handleUpload" :show-file-list="false" accept="image/*" :disabled="uploading">
          <el-button :loading="uploading">上传图片</el-button>
        </el-upload>
        <div class="previews">
          <div v-for="(img, i) in images" :key="i" class="preview">
            <img :src="img" alt="" />
            <el-button size="small" type="danger" circle @click="removeImage(i)">×</el-button>
          </div>
        </div>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="submit">发布</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<style scoped>
.publish {
  max-width: 720px;
  margin: 0 auto;
}
.previews {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 8px;
}
.preview {
  position: relative;
}
.preview img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
}
.preview :deep(.el-button) {
  position: absolute;
  top: -8px;
  right: -8px;
}
</style>
