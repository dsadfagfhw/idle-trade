<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getGoods } from '@/api/goods'
import { addFavorite, checkFavorite, removeFavorite } from '@/api/favorite'
import { createOrder } from '@/api/order'
import { getUserProfile } from '@/api/user'
import { useUserStore } from '@/stores/user'
import type { Goods, UserProfile } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const goods = ref<Goods | null>(null)
const favorited = ref(false)
const seller = ref<UserProfile | null>(null)

const imageList = computed(() => (goods.value?.images ? goods.value.images.split(',').filter(Boolean) : []))

async function toggleFavorite() {
  if (!userStore.token) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  const id = Number(route.params.id)
  if (favorited.value) {
    await removeFavorite(id)
    favorited.value = false
    ElMessage.success('已取消收藏')
  } else {
    await addFavorite(id)
    favorited.value = true
    ElMessage.success('收藏成功')
  }
}

async function buy() {
  if (!userStore.token) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  await createOrder({ goodsId: goods.value!.id })
  ElMessage.success('下单成功，去付款吧')
  router.push('/orders')
}

function contact() {
  if (!userStore.token) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (userStore.user?.id === goods.value?.userId) {
    ElMessage.warning('这是你自己发布的商品')
    return
  }
  router.push(`/chat/${goods.value!.userId}/${goods.value!.id}`)
}

onMounted(async () => {
  goods.value = await getGoods(Number(route.params.id))
  seller.value = await getUserProfile(goods.value.userId)
  if (userStore.token) {
    favorited.value = await checkFavorite(Number(route.params.id))
  }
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
          <div class="seller" @click="router.push(`/user/${goods.userId}`)">
            <span>卖家：{{ seller?.nickname || seller?.username || '用户' }}</span>
            <span>›</span>
          </div>
          <div class="actions">
            <el-button type="primary" size="large" @click="contact">联系卖家</el-button>
            <el-button type="danger" size="large" @click="buy">立即购买</el-button>
            <el-button :type="favorited ? 'warning' : 'default'" size="large" @click="toggleFavorite">
              {{ favorited ? '★ 已收藏' : '☆ 收藏' }}
            </el-button>
          </div>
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
.actions {
  margin-top: 16px;
}
.seller {
  margin-top: 16px;
  padding: 10px 14px;
  background: #f5f7fa;
  border-radius: 6px;
  cursor: pointer;
  color: #409eff;
  font-weight: 500;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.desc {
  margin-top: 24px;
}
.desc p {
  margin-top: 8px;
  color: #555;
  line-height: 1.7;
}

/* 移动端：图库与信息纵向堆叠 */
@media (max-width: 768px) {
  .top {
    flex-direction: column;
  }
  .gallery {
    width: 100%;
  }
  .pic {
    height: 220px;
  }
  .actions {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
  .actions .el-button {
    margin-left: 0;
  }
}
</style>
