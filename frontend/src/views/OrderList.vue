<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { cancelOrder, confirmOrder, pageMyOrders, pageSoldOrders, payOrder, shipOrder } from '@/api/order'
import type { Order } from '@/types'

const router = useRouter()
const activeTab = ref('buy')
const myOrders = ref<Order[]>([])
const soldOrders = ref<Order[]>([])
const myTotal = ref(0)
const soldTotal = ref(0)
const myPage = ref(1)
const soldPage = ref(1)
const pageSize = 10

const statusMap: Record<number, { text: string; type: 'warning' | 'primary' | 'success' | 'info' }> = {
  0: { text: '待付款', type: 'warning' },
  1: { text: '已付款', type: 'primary' },
  2: { text: '已发货', type: 'primary' },
  3: { text: '已完成', type: 'success' },
  4: { text: '已取消', type: 'info' },
}

async function loadMy() {
  const d = await pageMyOrders({ pageNum: myPage.value, pageSize })
  myOrders.value = d.records
  myTotal.value = d.total
}
async function loadSold() {
  const d = await pageSoldOrders({ pageNum: soldPage.value, pageSize })
  soldOrders.value = d.records
  soldTotal.value = d.total
}

async function pay(o: Order) {
  await payOrder(o.id)
  ElMessage.success('付款成功')
  loadMy()
}
async function ship(o: Order) {
  await shipOrder(o.id)
  ElMessage.success('已发货')
  loadSold()
}
async function confirm(o: Order) {
  await confirmOrder(o.id)
  ElMessage.success('已确认收货')
  loadMy()
}
async function cancel(o: Order) {
  await cancelOrder(o.id)
  ElMessage.success('已取消订单')
  loadMy()
}

onMounted(() => {
  loadMy()
  loadSold()
})
</script>

<template>
  <el-card>
    <h2>我的订单</h2>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="我买到的" name="buy">
        <el-table :data="myOrders" style="width: 100%">
          <el-table-column label="商品" min-width="220">
            <template #default="{ row }">
              <div class="goods-cell" @click="router.push(`/goods/${row.goodsId}`)">
                <img :src="(row.goodsImage || '').split(',')[0]" alt="" />
                <span>{{ row.goodsTitle }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="价格" width="110">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column label="订单号" prop="orderNo" width="200" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusMap[row.status]?.type">{{ statusMap[row.status]?.text }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220">
            <template #default="{ row }">
              <el-button v-if="row.status === 0" size="small" type="primary" @click="pay(row)">付款</el-button>
              <el-button v-if="row.status === 0" size="small" @click="cancel(row)">取消</el-button>
              <el-button v-if="row.status === 2" size="small" type="success" @click="confirm(row)">确认收货</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="myOrders.length === 0" description="还没有买过东西" />
        <div class="pager">
          <el-pagination v-model:current-page="myPage" :page-size="pageSize" :total="myTotal" layout="prev, pager, next, total" @current-change="loadMy" />
        </div>
      </el-tab-pane>

      <el-tab-pane label="我卖出的" name="sell">
        <el-table :data="soldOrders" style="width: 100%">
          <el-table-column label="商品" min-width="220">
            <template #default="{ row }">
              <div class="goods-cell" @click="router.push(`/goods/${row.goodsId}`)">
                <img :src="(row.goodsImage || '').split(',')[0]" alt="" />
                <span>{{ row.goodsTitle }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="价格" width="110">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column label="订单号" prop="orderNo" width="200" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusMap[row.status]?.type">{{ statusMap[row.status]?.text }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="140">
            <template #default="{ row }">
              <el-button v-if="row.status === 1" size="small" type="primary" @click="ship(row)">发货</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="soldOrders.length === 0" description="还没有卖出的订单" />
        <div class="pager">
          <el-pagination v-model:current-page="soldPage" :page-size="pageSize" :total="soldTotal" layout="prev, pager, next, total" @current-change="loadSold" />
        </div>
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<style scoped>
.goods-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}
.goods-cell img {
  width: 40px;
  height: 40px;
  object-fit: cover;
  border-radius: 4px;
}
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}
</style>
