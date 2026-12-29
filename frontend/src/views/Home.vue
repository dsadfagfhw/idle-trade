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

function onCategoryChange() {
  pageNum.value = 1
  load()
}

function toDetail(id: number) {
  router.push(`/goods/${id}`)
}

onMounted(async () => {
  categories.value = await listCategories()
  await load()
})
</script>

<template>
  <div>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索闲置..." clearable style="width: 300px" @keyup.enter="search">
        <template #append>
          <el-button @click="search">搜索</el-button>
        </template>
      </el-input>
      <el-select v-model="categoryId" placeholder="全部分类" clearable style="width: 160px" @change="onCategoryChange">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
    </div>

    <el-empty v-if="goods.length === 0" description="暂无商品" />
    <div v-else class="grid">
      <el-card v-for="g in goods" :key="g.id" class="card" shadow="hover" @click="toDetail(g.id)">
        <img :src="(g.images || '').split(',')[0]" class="cover" alt="" />
        <div class="title">{{ g.title }}</div>
        <div class="price">¥{{ g.price }}</div>
        <div class="meta">{{ g.viewCount }} 次浏览</div>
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
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
}
.card {
  cursor: pointer;
}
.cover {
  width: 100%;
  height: 180px;
  object-fit: cover;
  border-radius: 4px;
  background: #eee;
}
.title {
  font-weight: 600;
  margin-top: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: 700;
  margin-top: 4px;
}
.meta {
  color: #999;
  font-size: 12px;
  margin-top: 4px;
}
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}
</style>
