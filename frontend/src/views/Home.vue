<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listCategories } from '@/api/category'
import { pageGoods } from '@/api/goods'
import type { Category, Goods } from '@/types'

const router = useRouter()
const categories = ref<Category[]>([])
const goods = ref<Goods[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const keyword = ref('')
const categoryId = ref<number | undefined>(undefined)

async function load() {
  const data = await pageGoods({
    pageNum: pageNum.value,
    pageSize: pageSize.value,
    keyword: keyword.value || undefined,
    categoryId: categoryId.value || undefined,
  })
  goods.value = data.records
  total.value = data.total
}

function search() {
  pageNum.value = 1
  load()
}

function selectCategory(id?: number) {
  categoryId.value = id
  pageNum.value = 1
  load()
}

function toDetail(id: number) {
  router.push(`/goods/${id}`)
}

function firstImage(g: Goods) {
  return (g.images || '').split(',')[0]
}

onMounted(async () => {
  categories.value = await listCategories()
  await load()
})
</script>

<template>
  <div class="home">
    <div class="hero">
      <h1>让闲置重新发光 ✨</h1>
      <p>AI 帮你估价，买卖更省心</p>
      <div class="search-box">
        <el-input
          v-model="keyword"
          size="large"
          placeholder="搜索你想要的闲置好物…"
          clearable
          @keyup.enter="search"
        >
          <template #append>
            <el-button type="primary" @click="search">搜索</el-button>
          </template>
        </el-input>
      </div>
    </div>

    <div class="cats">
      <div
        class="chip"
        :class="{ active: categoryId === undefined }"
        @click="selectCategory(undefined)"
      >
        全部
      </div>
      <div
        v-for="c in categories"
        :key="c.id"
        class="chip"
        :class="{ active: categoryId === c.id }"
        @click="selectCategory(c.id)"
      >
        {{ c.name }}
      </div>
    </div>

    <el-empty v-if="goods.length === 0" description="暂无商品，来发布第一件吧" />
    <div v-else class="grid">
      <el-card v-for="g in goods" :key="g.id" class="card" shadow="hover" :body-style="{ padding: '0' }" @click="toDetail(g.id)">
        <div class="img-wrap">
          <img :src="firstImage(g)" class="cover" alt="" />
        </div>
        <div class="body">
          <div class="title">{{ g.title }}</div>
          <div class="price">¥{{ g.price }}</div>
          <div class="meta">
            <span>{{ g.location || '全国' }}</span>
            <span>{{ g.viewCount }} 人看过</span>
          </div>
        </div>
      </el-card>
    </div>

    <div class="pager">
      <el-pagination
        v-model:current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next, total"
        @current-change="load"
      />
    </div>
  </div>
</template>

<style scoped>
.home {
  max-width: 1200px;
  margin: 0 auto;
}
.hero {
  text-align: center;
  padding: 40px 20px 32px;
  background: linear-gradient(135deg, #fff3ec, #ffe8dd);
  border-radius: 12px;
  margin-bottom: 20px;
}
.hero h1 {
  font-size: 28px;
  color: #ff6b35;
  margin: 0;
}
.hero p {
  color: #999;
  margin: 8px 0 20px;
}
.search-box {
  max-width: 560px;
  margin: 0 auto;
}
.cats {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}
.chip {
  padding: 6px 16px;
  border-radius: 20px;
  background: #fff;
  color: #555;
  cursor: pointer;
  font-size: 14px;
  border: 1px solid transparent;
  transition: all 0.2s;
}
.chip:hover {
  color: #ff6b35;
}
.chip.active {
  background: #ff6b35;
  color: #fff;
  font-weight: 600;
}
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
}
.card {
  cursor: pointer;
  border-radius: 10px;
  overflow: hidden;
  transition: transform 0.2s;
}
.card:hover {
  transform: translateY(-4px);
}
.img-wrap {
  overflow: hidden;
  aspect-ratio: 4 / 3;
  background: #f0f1f3;
}
.cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}
.card:hover .cover {
  transform: scale(1.05);
}
.body {
  padding: 12px;
}
.title {
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.price {
  color: #ff6b35;
  font-size: 20px;
  font-weight: 800;
  margin-top: 6px;
}
.meta {
  display: flex;
  justify-content: space-between;
  color: #999;
  font-size: 12px;
  margin-top: 8px;
}
.pager {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
