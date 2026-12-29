<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listCategories } from '@/api/category'
import { createGoods } from '@/api/goods'
import { uploadFile } from '@/api/file'
import { aiEstimate } from '@/api/ai'
import type { AiEstimateResult } from '@/api/ai'
import type { Category } from '@/types'

const router = useRouter()
const categories = ref<Category[]>([])
const images = ref<string[]>([])
const uploading = ref(false)
const submitting = ref(false)

const aiLoading = ref(false)
const aiDialogVisible = ref(false)
const aiResult = ref<AiEstimateResult | null>(null)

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

async function doAiEstimate() {
  if (!form.title.trim()) {
    ElMessage.warning('请先填写标题，AI 才能估价')
    return
  }
  const categoryName = categories.value.find((c) => c.id === form.categoryId)?.name
  const conditionLabel = conditionOptions.find((o) => o.value === form.condition)?.label
  aiLoading.value = true
  try {
    aiResult.value = await aiEstimate({
      title: form.title,
      description: form.description || '',
      category: categoryName,
      condition: conditionLabel,
      original_price: form.originalPrice,
    })
    aiDialogVisible.value = true
  } finally {
    aiLoading.value = false
  }
}

function adoptPrice() {
  const p = aiResult.value?.estimate?.suggested_price
  if (p) {
    form.price = p
    aiDialogVisible.value = false
    ElMessage.success('已采用 AI 建议价')
  }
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
        <div class="price-row">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="1" />
          <el-button type="success" plain :loading="aiLoading" @click="doAiEstimate">✨ AI 智能估价</el-button>
        </div>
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

  <el-dialog v-model="aiDialogVisible" title="✨ AI 智能估价" width="520px">
    <div v-if="aiResult">
      <el-alert v-if="aiResult.status === 'error'" :title="aiResult.error || '估价失败'" type="error" :closable="false" show-icon />
      <el-alert v-else-if="aiResult.status === 'need_more_info'" :title="aiResult.question || '信息不足'" type="warning" :closable="false" show-icon />
      <template v-else-if="aiResult.estimate">
        <div class="ai-price">
          <span class="range">¥{{ aiResult.estimate.price_range_low }} ~ ¥{{ aiResult.estimate.price_range_high }}</span>
          <el-tag type="success" size="large">建议 ¥{{ aiResult.estimate.suggested_price }}</el-tag>
        </div>
        <p class="ai-meta">
          置信度：{{ aiResult.estimate.confidence }}
          <el-tag v-if="aiResult.estimate.condition_note" size="small" style="margin-left: 8px">{{ aiResult.estimate.condition_note }}</el-tag>
        </p>
        <div v-if="aiResult.estimate.reasoning?.length" class="ai-reasoning">
          <h4>估价依据</h4>
          <ul>
            <li v-for="(r, i) in aiResult.estimate.reasoning" :key="i">{{ r }}</li>
          </ul>
        </div>
      </template>
    </div>
    <template #footer>
      <el-button @click="aiDialogVisible = false">关闭</el-button>
      <el-button v-if="aiResult?.estimate" type="primary" @click="adoptPrice">采用建议价</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.publish {
  max-width: 720px;
  margin: 0 auto;
}
.price-row {
  display: flex;
  align-items: center;
  gap: 12px;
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
.ai-price {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 8px;
}
.ai-price .range {
  font-size: 24px;
  font-weight: 700;
  color: #f56c6c;
}
.ai-meta {
  color: #666;
}
.ai-reasoning h4 {
  margin: 12px 0 4px;
}
.ai-reasoning ul {
  margin: 0;
  padding-left: 18px;
  color: #555;
  line-height: 1.7;
}
</style>
