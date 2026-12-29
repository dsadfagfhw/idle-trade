<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteGoods, pageMyGoods } from '@/api/goods'
import type { Goods } from '@/types'

const router = useRouter()
const goods = ref<Goods[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

async function load() {
  const data = await pageMyGoods({ pageNum: pageNum.value, pageSize: pageSize.value })
  goods.value = data.records
  total.value = data.total
}

async function remove(g: Goods) {
  try {
    await ElMessageBox.confirm(`确定删除「${g.title}」吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await deleteGoods(g.id)
  ElMessage.success('删除成功')
  load()
}

const statusText = (s: number) => (s === 1 ? '在售' : s === 2 ? '已售' : '已下架')

onMounted(load)
</script>

<template>
  <el-card>
    <h2>我的发布</h2>
    <el-table :data="goods" style="width: 100%">
      <el-table-column label="图片" width="100">
        <template #default="{ row }">
          <img :src="(row.images || '').split(',')[0]" style="width: 60px; height: 60px; object-fit: cover" alt="" />
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" />
      <el-table-column label="价格" width="120">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">{{ statusText(row.status) }}</template>
      </el-table-column>
      <el-table-column prop="viewCount" label="浏览" width="100" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="router.push(`/goods/${row.id}`)">查看</el-button>
          <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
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
