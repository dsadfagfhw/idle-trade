<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getUserGoods, getUserProfile } from '@/api/user'
import type { Goods, UserProfile } from '@/types'

const route = useRoute()
const router = useRouter()
const profile = ref<UserProfile | null>(null)
const goods = ref<Goods[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)

async function loadGoods() {
  const id = Number(route.params.id)
  const data = await getUserGoods(id, { pageNum: pageNum.value, pageSize: pageSize.value })
  goods.value = data.records
  total.value = data.total
}

onMounted(async () => {
  profile.value = await getUserProfile(Number(route.params.id))
  await loadGoods()
})
</script>

<template>
  <div v-if="profile" class="profile">
    <el-card class="head">
      <el-avatar :size="64" :src="profile.avatar || undefined">
        {{ (profile.nickname || profile.username).slice(0, 1) }}
      </el-avatar>
      <div class="meta">
        <h2>{{ profile.nickname || profile.username }}</h2>
        <p>@{{ profile.username }} · 在售 {{ profile.goodsCount }} 件</p>
      </div>
    </el-card>

    <el-card class="goods-card">
      <h3>TA 的在售商品</h3>
      <el-row :gutter="16">
        <el-col v-for="g in goods" :key="g.id" :xs="12" :sm="8" :md="6" style="margin-bottom: 16px">
          <div class="item" @click="router.push(`/goods/${g.id}`)">
            <img :src="(g.images || '').split(',')[0]" alt="" />
            <div class="title">{{ g.title }}</div>
            <div class="price">¥{{ g.price }}</div>
          </div>
        </el-col>
      </el-row>
      <el-empty v-if="goods.length === 0" description="TA 还没有在售商品" />
      <div class="pager">
        <el-pagination
          v-model:current-page="pageNum"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next, total"
          @current-change="loadGoods"
        />
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.profile {
  max-width: 1000px;
  margin: 0 auto;
}
.head {
  display: flex;
  align-items: center;
  gap: 16px;
}
.meta h2 {
  margin: 0;
}
.meta p {
  margin: 6px 0 0;
  color: #888;
}
.goods-card {
  margin-top: 16px;
}
.item {
  cursor: pointer;
}
.item img {
  width: 100%;
  height: 150px;
  object-fit: cover;
  border-radius: 6px;
  background: #eee;
}
.item .title {
  margin-top: 8px;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.item .price {
  margin-top: 4px;
  color: #f56c6c;
  font-weight: 700;
}
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}
</style>
