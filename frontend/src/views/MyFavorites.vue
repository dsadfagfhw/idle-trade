<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { pageMyFavorites, removeFavorite } from '@/api/favorite'
import type { Goods } from '@/types'

const router = useRouter()
const goods = ref<Goods[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

async function load() {
  const data = await pageMyFavorites({ pageNum: pageNum.value, pageSize: pageSize.value })
  goods.value = data.records
  total.value = data.total
}

async function cancel(g: Goods) {
  await removeFavorite(g.id)
  ElMessage.success('已取消收藏')
  load()
}

onMounted(load)
</script>

<template>
  <el-card>
    <h2>我的收藏</h2>
    <el-table :data="goods" style="width: 100%">
      <el-table-column label="图片" width="100">
        <template #default="{ row }">
          <img :src="(row.images || '').split(',')[0]" style="width: 60px; height: 60px; object-fit: cover; border-radius: 4px" alt="" />
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" />
      <el-table-column label="价格" width="120">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="location" label="地点" width="120" />
      <el-table-column prop="viewCount" label="浏览" width="100" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="router.push(`/goods/${row.id}`)">查看</el-button>
          <el-button size="small" type="danger" plain @click="cancel(row)">取消收藏</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="goods.length === 0" description="还没有收藏任何商品，去首页逛逛吧~" />
    <div class="pager">
      <el-pagination
        v-model:current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next, total"
        @current-change="load"
      />
    </div>
  </el-card>
</template>

<style scoped>
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}
</style>
