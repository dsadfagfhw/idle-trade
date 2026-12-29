<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getGoods } from '@/api/goods'
import type { Goods } from '@/types'

const route = useRoute()
const router = useRouter()
const goods = ref<Goods | null>(null)

const imageList = computed(() => (goods.value?.images ? goods.value.images.split(',').filter(Boolean) : []))

onMounted(async () => {
  goods.value = await getGoods(Number(route.params.id))
})
</script>

<template>
  <div v-if="goods" class="detail">
    <el-button text @click="router.back()">← 返回</el-button>
    <el-card class="card">
      <div class="top">
        <div class="gallery">
          <template v-if="imageList.length > 0">
            <img v-for="(img, i) in imageList" :key="i" :src="img" class="pic" alt="" />
          </template>
          <el-empty v-else description="暂无图片" />
        </div>
        <div class="info">
          <h2>{{ goods.title }}</h2>
          <div class="price">¥{{ goods.price }}</div>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="成色">{{ goods.condition || '未标注' }}</el-descriptions-item>
            <el-descriptions-item label="原价">{{ goods.originalPrice ? '¥' + goods.originalPrice : '—' }}</el-descriptions-item>
            <el-descriptions-item label="地点">{{ goods.location || '未标注' }}</el-descriptions-item>
            <el-descriptions-item label="浏览">{{ goods.viewCount }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
      <div class="desc">
        <h3>描述</h3>
        <p>{{ goods.description || '卖家很懒，什么都没写~' }}</p>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.card {
  margin-top: 12px;
}
.top {
  display: flex;
  gap: 24px;
}
.gallery {
  width: 400px;
}
.pic {
  width: 100%;
  height: 300px;
  object-fit: cover;
  border-radius: 6px;
  margin-bottom: 8px;
  background: #eee;
}
.info {
  flex: 1;
}
.price {
  color: #f56c6c;
  font-size: 28px;
  font-weight: 700;
  margin: 12px 0;
}
.desc {
  margin-top: 24px;
}
.desc p {
  margin-top: 8px;
  color: #555;
  line-height: 1.7;
}
</style>
