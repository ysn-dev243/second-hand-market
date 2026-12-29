<template>
  <div class="page">
    <el-breadcrumb separator="/" class="crumb">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item>{{ item.title || '商品详情' }}</el-breadcrumb-item>
    </el-breadcrumb>

    <el-card v-loading="loading" class="detail-card">
      <div class="detail">
        <div class="left">
          <img v-if="item.coverImage" :src="item.coverImage" class="big-cover" alt="商品图" />
          <div v-else class="big-placeholder">暂无图片</div>
        </div>

        <div class="right">
          <h2 class="title">{{ item.title }}</h2>
          <div class="price-row">
            <span class="price big">¥{{ item.price }}</span>
            <span v-if="item.originalPrice" class="text-sub origin">入手价 ¥{{ item.originalPrice }}</span>
            <el-tag :type="statusOf.type" effect="light">{{ statusOf.label }}</el-tag>
          </div>

          <el-descriptions :column="2" border size="small" class="desc-table">
            <el-descriptions-item label="分类">{{ item.categoryName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="成色">{{ conditionMap[item.conditionLevel] || '-' }}</el-descriptions-item>
            <el-descriptions-item label="交易地点">{{ item.campus || '面议' }}</el-descriptions-item>
            <el-descriptions-item label="联系方式">{{ item.contact || '下单后与卖家沟通' }}</el-descriptions-item>
            <el-descriptions-item label="卖家">
              {{ item.sellerNickname }}
              <span v-if="item.sellerCollege" class="text-sub">（{{ item.sellerCollege }}）</span>
            </el-descriptions-item>
            <el-descriptions-item label="浏览量">{{ item.viewCount }}</el-descriptions-item>
            <el-descriptions-item label="发布时间" :span="2">{{ formatTime(item.createdAt) }}</el-descriptions-item>
          </el-descriptions>

          <div class="desc-block">
            <div class="desc-label">商品描述</div>
            <div class="desc-text">{{ item.description || '卖家没有填写描述' }}</div>
          </div>

          <div class="actions">
            <template v-if="item.mine">
              <el-button type="primary" @click="router.push(`/item/${item.id}/edit`)">编辑商品</el-button>
              <el-button v-if="item.status === 'ON_SALE'" @click="onOffShelf">下架</el-button>
              <el-button v-if="item.status === 'OFF_SHELF'" type="success" plain @click="onOnShelf">重新上架</el-button>
              <el-button type="danger" plain @click="onDelete">删除</el-button>
              <span class="text-sub">这是你发布的商品，不能购买自己的商品</span>
            </template>
            <template v-else>
              <el-button type="primary" size="large" :disabled="item.status !== 'ON_SALE'" @click="openOrderDialog">
                立即下单
              </el-button>
              <span v-if="item.status !== 'ON_SALE'" class="text-sub">该商品当前为「{{ statusOf.label }}」，无法下单</span>
              <span v-else class="text-sub">下单后商品将变为「已预订」，等待卖家确认交易</span>
            </template>
          </div>
        </div>
      </div>
    </el-card>

    <el-card class="rules-card">
      <template #header>交易规则</template>
      <ul class="rules">
        <li>同一件商品同一时间只能被一个人下单，先下单先得。</li>
        <li>下单后商品进入「已预订」，卖家确认完成即变为「已售出」。</li>
        <li>买卖双方都可以在卖家确认前取消订单，取消后商品自动恢复「在售」。</li>
        <li>不能购买自己发布的商品；平台不涉及线上支付，请当面验货后交易。</li>
      </ul>
    </el-card>

    <el-dialog v-model="orderDialog" title="确认下单" width="420px">
      <el-form label-position="top">
        <el-form-item label="商品">{{ item.title }}</el-form-item>
        <el-form-item label="金额">
          <span class="price">¥{{ item.price }}</span>
        </el-form-item>
        <el-form-item label="给卖家留言（选填）">
          <el-input v-model="remark" type="textarea" :rows="3" maxlength="255" show-word-limit placeholder="如：今晚 7 点在 3 号楼门口交易方便吗" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="orderDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitOrder">确认下单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createOrder, deleteItem, getItemDetail, offShelfItem, onShelfItem } from '../api'
import { useUserStore } from '../store/user'
import { conditionMap, formatTime, itemStatusMap } from '../utils/dict'

const route = useRoute()
const router = useRouter()
const { isLogin } = useUserStore()

const item = ref({})
const loading = ref(false)
const orderDialog = ref(false)
const submitting = ref(false)
const remark = ref('')

const statusOf = computed(() => itemStatusMap[item.value.status] || { label: '未知', type: 'info' })

const load = async () => {
  loading.value = true
  try {
    item.value = await getItemDetail(route.params.id)
  } finally {
    loading.value = false
  }
}

const openOrderDialog = () => {
  if (!isLogin.value) {
    ElMessage.warning('请先登录后再下单')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  remark.value = ''
  orderDialog.value = true
}

const submitOrder = async () => {
  submitting.value = true
  try {
    await createOrder({ itemId: item.value.id, remark: remark.value })
    orderDialog.value = false
    ElMessage.success('下单成功，等待卖家确认')
    await load()
    router.push('/my/orders')
  } finally {
    submitting.value = false
  }
}

const onOffShelf = async () => {
  await offShelfItem(item.value.id)
  ElMessage.success('已下架')
  load()
}

const onOnShelf = async () => {
  await onShelfItem(item.value.id)
  ElMessage.success('已重新上架')
  load()
}

const onDelete = async () => {
  await ElMessageBox.confirm('删除后商品将不再展示，确定删除吗？', '提示', { type: 'warning' })
  await deleteItem(item.value.id)
  ElMessage.success('已删除')
  router.push('/my/items')
}

onMounted(load)
</script>

<style scoped>
.crumb {
  margin-bottom: 14px;
}

.detail-card {
  border-radius: 14px;
}

.detail {
  display: flex;
  gap: 28px;
  flex-wrap: wrap;
}

.left {
  width: 380px;
}

.big-cover,
.big-placeholder {
  width: 100%;
  height: 300px;
  border-radius: 12px;
  object-fit: cover;
}

.big-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9aa7bd;
  background: linear-gradient(135deg, #e8eefc, #f2f5fb);
}

.right {
  flex: 1;
  min-width: 320px;
}

.title {
  margin: 0 0 12px;
  font-size: 20px;
  line-height: 1.4;
}

.price-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.price.big {
  font-size: 26px;
}

.origin {
  text-decoration: line-through;
}

.desc-table {
  margin-bottom: 16px;
}

.desc-block {
  background: #fafbfe;
  border-radius: 10px;
  padding: 12px 16px;
  margin-bottom: 18px;
}

.desc-label {
  font-size: 13px;
  color: var(--text-sub);
  margin-bottom: 6px;
}

.desc-text {
  font-size: 14px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-all;
}

.actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.rules-card {
  margin-top: 18px;
  border-radius: 14px;
}

.rules {
  margin: 0;
  padding-left: 18px;
  line-height: 2;
  font-size: 13px;
  color: var(--text-sub);
}
</style>
