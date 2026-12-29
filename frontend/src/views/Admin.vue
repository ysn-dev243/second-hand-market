<template>
  <div class="page">
    <h2 class="page-title">管理后台</h2>

    <div class="stat-row">
      <el-card class="stat-card" shadow="never">
        <div class="stat-num">{{ overview.itemTotal ?? 0 }}</div>
        <div class="text-sub">商品总数</div>
      </el-card>
      <el-card class="stat-card" shadow="never">
        <div class="stat-num">{{ overview.onSaleCount ?? 0 }}</div>
        <div class="text-sub">在售中</div>
      </el-card>
      <el-card class="stat-card" shadow="never">
        <div class="stat-num">{{ overview.soldCount ?? 0 }}</div>
        <div class="text-sub">已售出</div>
      </el-card>
      <el-card class="stat-card" shadow="never">
        <div class="stat-num warning">{{ overview.pendingOrderCount ?? 0 }}</div>
        <div class="text-sub">待确认订单</div>
      </el-card>
      <el-card class="stat-card" shadow="never">
        <div class="stat-num">¥{{ overview.tradeAmount ?? 0 }}</div>
        <div class="text-sub">成交总额</div>
      </el-card>
      <el-card class="stat-card" shadow="never">
        <div class="stat-num">{{ overview.userCount ?? 0 }}</div>
        <div class="text-sub">注册用户</div>
      </el-card>
    </div>

    <el-card class="chart-card" shadow="never">
      <template #header>各分类商品数量</template>
      <div v-for="c in categoryStats" :key="c.categoryId" class="bar-row">
        <span class="bar-label">{{ c.categoryName }}</span>
        <el-progress :percentage="percent(c.onSaleCount)" :stroke-width="14" :show-text="false" class="bar" />
        <span class="bar-value">在售 {{ c.onSaleCount }} / 已售 {{ c.soldCount }}</span>
      </div>
      <div v-if="categoryStats.length === 0" class="empty-block">暂无分类数据</div>
    </el-card>

    <el-card class="table-card">
      <el-tabs v-model="activeTab" @tab-change="onTabChange">
        <el-tab-pane label="用户管理" name="users" />
        <el-tab-pane label="商品管理" name="items" />
        <el-tab-pane label="订单管理" name="orders" />
      </el-tabs>

      <template v-if="activeTab === 'users'">
        <div class="filter-row">
          <el-input v-model="userQuery.keyword" placeholder="账号 / 昵称" clearable style="width: 220px"
                    @keyup.enter="loadUsers" @clear="loadUsers" />
          <el-select v-model="userQuery.role" placeholder="全部角色" clearable style="width: 140px" @change="loadUsers">
            <el-option label="普通用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
          <el-button type="primary" @click="loadUsers">查询</el-button>
        </div>
        <el-table v-loading="loading" :data="users">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="username" label="账号" width="140" />
          <el-table-column prop="nickname" label="昵称" width="130" />
          <el-table-column prop="studentNo" label="学号" width="130" />
          <el-table-column prop="college" label="院系" min-width="150" />
          <el-table-column label="角色" width="100">
            <template #default="{ row }">
              <el-tag :type="row.role === 'ADMIN' ? 'warning' : 'info'" size="small" effect="plain">
                {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="120">
            <template #default="{ row }">
              <el-switch :model-value="row.status === 1" :disabled="row.role === 'ADMIN'"
                         active-text="正常" inactive-text="禁用" @change="(v) => onChangeStatus(row, v)" />
            </template>
          </el-table-column>
          <el-table-column label="注册时间" width="160">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
        </el-table>
        <div class="pager">
          <el-pagination v-model:current-page="userQuery.pageNum" :page-size="userQuery.pageSize" :total="userTotal"
                         layout="total, prev, pager, next" background @current-change="loadUsers" />
        </div>
      </template>

      <template v-else-if="activeTab === 'items'">
        <div class="filter-row">
          <el-input v-model="itemQuery.keyword" placeholder="商品标题" clearable style="width: 220px"
                    @keyup.enter="loadItems" @clear="loadItems" />
          <el-select v-model="itemQuery.status" placeholder="全部状态" clearable style="width: 140px" @change="loadItems">
            <el-option v-for="s in itemStatusOptions" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
          <el-button type="primary" @click="loadItems">查询</el-button>
        </div>
        <el-table v-loading="loading" :data="items">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column label="商品" min-width="260">
            <template #default="{ row }">
              <div class="item-cell">
                <img v-if="row.coverImage" :src="row.coverImage" class="thumb" alt="商品图" />
                <div v-else class="thumb thumb-empty">无图</div>
                <span>{{ row.title }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="categoryName" label="分类" width="110" />
          <el-table-column label="价格" width="100">
            <template #default="{ row }"><span class="price">¥{{ row.price }}</span></template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="(itemStatusMap[row.status] || {}).type || 'info'" size="small" effect="light">
                {{ (itemStatusMap[row.status] || {}).label || row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="sellerNickname" label="卖家" width="120" />
          <el-table-column label="发布时间" width="150">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="130" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="router.push(`/item/${row.id}`)">查看</el-button>
              <el-button v-if="row.status === 'ON_SALE'" link type="danger" @click="onForceOffShelf(row)">强制下架</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pager">
          <el-pagination v-model:current-page="itemQuery.pageNum" :page-size="itemQuery.pageSize" :total="itemTotal"
                         layout="total, prev, pager, next" background @current-change="loadItems" />
        </div>
      </template>

      <template v-else>
        <div class="filter-row">
          <el-input v-model="orderQuery.keyword" placeholder="订单号 / 商品标题" clearable style="width: 220px"
                    @keyup.enter="loadOrders" @clear="loadOrders" />
          <el-select v-model="orderQuery.status" placeholder="全部状态" clearable style="width: 140px" @change="loadOrders">
            <el-option v-for="(v, k) in orderStatusMap" :key="k" :label="v.label" :value="k" />
          </el-select>
          <el-button type="primary" @click="loadOrders">查询</el-button>
        </div>
        <el-table v-loading="loading" :data="orders">
          <el-table-column prop="orderNo" label="订单号" width="180" />
          <el-table-column prop="itemTitle" label="商品" min-width="200" show-overflow-tooltip />
          <el-table-column label="金额" width="100">
            <template #default="{ row }"><span class="price">¥{{ row.amount }}</span></template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="(orderStatusMap[row.status] || {}).type || 'info'" size="small" effect="light">
                {{ (orderStatusMap[row.status] || {}).label || row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="buyerNickname" label="买家" width="110" />
          <el-table-column prop="sellerNickname" label="卖家" width="110" />
          <el-table-column label="下单时间" width="150">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
        </el-table>
        <div class="pager">
          <el-pagination v-model:current-page="orderQuery.pageNum" :page-size="orderQuery.pageSize" :total="orderTotal"
                         layout="total, prev, pager, next" background @current-change="loadOrders" />
        </div>
      </template>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  adminOffShelf,
  getAdminItems,
  getAdminOrders,
  getAdminUsers,
  getCategoryStats,
  getOverview,
  updateUserStatus
} from '../api'
import { formatTime, itemStatusMap, itemStatusOptions, orderStatusMap } from '../utils/dict'

const router = useRouter()
const overview = ref({})
const categoryStats = ref([])
const activeTab = ref('users')
const loading = ref(false)

const users = ref([])
const userTotal = ref(0)
const userQuery = reactive({ pageNum: 1, pageSize: 10, keyword: '', role: '' })

const items = ref([])
const itemTotal = ref(0)
const itemQuery = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: '' })

const orders = ref([])
const orderTotal = ref(0)
const orderQuery = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: '' })

const maxOnSale = computed(() => Math.max(1, ...categoryStats.value.map((c) => Number(c.onSaleCount) || 0)))
const percent = (value) => Math.round(((Number(value) || 0) / maxOnSale.value) * 100)

const loadOverview = async () => {
  overview.value = await getOverview()
  categoryStats.value = await getCategoryStats()
}

const loadUsers = async () => {
  loading.value = true
  try {
    const data = await getAdminUsers(userQuery)
    users.value = data.records
    userTotal.value = data.total
  } finally {
    loading.value = false
  }
}

const loadItems = async () => {
  loading.value = true
  try {
    const data = await getAdminItems(itemQuery)
    items.value = data.records
    itemTotal.value = data.total
  } finally {
    loading.value = false
  }
}

const loadOrders = async () => {
  loading.value = true
  try {
    const data = await getAdminOrders(orderQuery)
    orders.value = data.records
    orderTotal.value = data.total
  } finally {
    loading.value = false
  }
}

const onTabChange = () => {
  if (activeTab.value === 'users') loadUsers()
  else if (activeTab.value === 'items') loadItems()
  else loadOrders()
}

const onChangeStatus = async (row, enable) => {
  const status = enable ? 1 : 0
  try {
    await updateUserStatus(row.id, status)
    row.status = status
    ElMessage.success(status === 1 ? '已启用该账号' : '已禁用该账号')
  } catch (e) {
    // 失败时后端已给出提示，这里不做本地状态变更
  }
}

const onForceOffShelf = async (row) => {
  await ElMessageBox.confirm(`确定强制下架「${row.title}」吗？`, '强制下架', { type: 'warning' })
  await adminOffShelf(row.id)
  ElMessage.success('已强制下架')
  loadItems()
  loadOverview()
}

onMounted(() => {
  loadOverview()
  loadUsers()
})
</script>

<style scoped>
.stat-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.stat-card {
  border-radius: 12px;
  text-align: center;
}

.stat-num {
  font-size: 22px;
  font-weight: 600;
  color: var(--brand);
  margin-bottom: 4px;
}

.stat-num.warning {
  color: #e6a23c;
}

.chart-card {
  border-radius: 14px;
  margin-bottom: 16px;
}

.bar-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.bar-label {
  width: 90px;
  font-size: 13px;
  color: var(--text-main);
}

.bar {
  flex: 1;
}

.bar-value {
  width: 150px;
  font-size: 12px;
  color: var(--text-sub);
  text-align: right;
}

.table-card {
  border-radius: 14px;
}

.filter-row {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 14px;
  flex-wrap: wrap;
}

.item-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.thumb {
  width: 44px;
  height: 44px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.thumb-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f2f5fb;
  color: #9aa7bd;
  font-size: 12px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
