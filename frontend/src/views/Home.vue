<template>
  <div class="page">
    <section class="banner">
      <div class="banner-text">
        <h1>校园二手集市</h1>
        <p>教材、数码、生活用品，同校当面交易，毕业季闲置不浪费</p>
      </div>
      <div class="banner-stats">
        <div class="stat">
          <strong>{{ overview.onSaleCount ?? 0 }}</strong>
          <span>在售商品</span>
        </div>
        <div class="stat">
          <strong>{{ overview.completedOrderCount ?? 0 }}</strong>
          <span>成交订单</span>
        </div>
        <div class="stat">
          <strong>{{ overview.userCount ?? 0 }}</strong>
          <span>注册同学</span>
        </div>
      </div>
    </section>

    <section class="filters">
      <div class="filter-row">
        <el-radio-group v-model="query.categoryId" @change="onFilterChange">
          <el-radio-button :value="null">全部</el-radio-button>
          <el-radio-button v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</el-radio-button>
        </el-radio-group>
      </div>

      <div class="filter-row">
        <el-input
          v-model="query.keyword"
          placeholder="搜索商品标题或描述"
          clearable
          style="width: 280px"
          @keyup.enter="onFilterChange"
          @clear="onFilterChange"
        />
        <el-input-number v-model="query.minPrice" :min="0" :controls="false" placeholder="最低价" style="width: 100px" />
        <span class="text-sub">-</span>
        <el-input-number v-model="query.maxPrice" :min="0" :controls="false" placeholder="最高价" style="width: 100px" />
        <el-select v-model="query.sort" style="width: 140px" @change="onFilterChange">
          <el-option label="最新发布" value="latest" />
          <el-option label="价格从低到高" value="priceAsc" />
          <el-option label="价格从高到低" value="priceDesc" />
        </el-select>
        <el-button type="primary" @click="onFilterChange">搜索</el-button>
        <el-button @click="onReset">重置</el-button>
      </div>
    </section>

    <section v-loading="loading" class="grid-wrap">
      <div v-if="list.length === 0" class="empty-block">
        <p>暂无符合条件的商品</p>
        <el-button type="primary" plain @click="router.push('/publish')">去发布第一件闲置</el-button>
      </div>
      <div v-else class="grid">
        <el-card v-for="item in list" :key="item.id" class="card" shadow="hover" @click="goDetail(item.id)">
          <img v-if="item.coverImage" :src="item.coverImage" class="cover" alt="商品图" />
          <div v-else class="cover-placeholder">暂无图片</div>
          <div class="card-body">
            <div class="card-title">{{ item.title }}</div>
            <div class="card-meta">
              <span class="price">¥{{ item.price }}</span>
              <el-tag size="small" :type="statusOf(item.status).type" effect="light">
                {{ statusOf(item.status).label }}
              </el-tag>
            </div>
            <div class="card-sub">
              <span>{{ item.categoryName || '未分类' }} · {{ conditionMap[item.conditionLevel] || '-' }}</span>
            </div>
            <div class="card-sub">
              <span>{{ item.sellerNickname }}{{ item.sellerCollege ? ' · ' + item.sellerCollege : '' }}</span>
              <span>{{ formatTime(item.createdAt) }}</span>
            </div>
          </div>
        </el-card>
      </div>

      <div class="pager">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[8, 12, 24]"
          layout="total, sizes, prev, pager, next"
          background
          @current-change="load"
          @size-change="onFilterChange"
        />
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getCategories, getItemPage, getOverview } from '../api'
import { conditionMap, formatTime, itemStatusMap } from '../utils/dict'

const router = useRouter()
const categories = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)
const overview = ref({})

const query = reactive({
  pageNum: 1,
  pageSize: 12,
  keyword: '',
  categoryId: null,
  minPrice: null,
  maxPrice: null,
  sort: 'latest'
})

const statusOf = (status) => itemStatusMap[status] || { label: status, type: 'info' }

const load = async () => {
  loading.value = true
  try {
    const data = await getItemPage(query)
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const onFilterChange = () => {
  query.pageNum = 1
  load()
}

const onReset = () => {
  query.keyword = ''
  query.categoryId = null
  query.minPrice = null
  query.maxPrice = null
  query.sort = 'latest'
  onFilterChange()
}

const goDetail = (id) => router.push(`/item/${id}`)

onMounted(async () => {
  const [cats, stats] = await Promise.all([getCategories(), getOverview()])
  categories.value = cats
  overview.value = stats
  await load()
})
</script>

<style scoped>
.banner {
  background: linear-gradient(120deg, #2f6fed 0%, #5b8def 100%);
  border-radius: 14px;
  color: #fff;
  padding: 26px 30px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  flex-wrap: wrap;
}

.banner-text h1 {
  margin: 0 0 8px;
  font-size: 24px;
}

.banner-text p {
  margin: 0;
  font-size: 13px;
  opacity: 0.9;
}

.banner-stats {
  display: flex;
  gap: 32px;
}

.stat {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat strong {
  font-size: 26px;
}

.stat span {
  font-size: 12px;
  opacity: 0.85;
}

.filters {
  background: #fff;
  border-radius: 14px;
  padding: 16px 20px;
  margin: 18px 0;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.grid-wrap {
  min-height: 320px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 16px;
}

.card {
  cursor: pointer;
  border-radius: 12px;
  overflow: hidden;
}

.card-body {
  padding-top: 10px;
}

.card-title {
  font-size: 14px;
  font-weight: 600;
  line-height: 1.4;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.card-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 6px 0;
}

.card-meta .price {
  font-size: 17px;
}

.card-sub {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--text-sub);
  margin-top: 4px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
