<template>
  <div class="page">
    <el-card class="form-card">
      <template #header>
        <span class="form-title">{{ isEdit ? '编辑商品' : '发布闲置' }}</span>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px" v-loading="loading">
        <el-form-item label="商品标题" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="例如：《数据结构》教材 八成新" />
        </el-form-item>

        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 240px">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>

        <el-form-item label="售价" prop="price">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="1" style="width: 180px" />
          <span class="unit">元</span>
        </el-form-item>

        <el-form-item label="入手原价">
          <el-input-number v-model="form.originalPrice" :min="0" :precision="2" :step="1" style="width: 180px" />
          <span class="unit">元（选填，仅作参考）</span>
        </el-form-item>

        <el-form-item label="成色" prop="conditionLevel">
          <el-radio-group v-model="form.conditionLevel">
            <el-radio v-for="c in conditionOptions" :key="c.value" :value="c.value">{{ c.label }}</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="商品图片">
          <el-upload :show-file-list="false" :http-request="handleUpload" accept="image/*">
            <img v-if="form.coverImage" :src="form.coverImage" class="preview" alt="商品图" />
            <div v-else class="upload-holder">点击上传图片</div>
          </el-upload>
          <div class="upload-tip">支持 jpg / png / gif / webp，单张不超过 5MB，选填</div>
        </el-form-item>

        <el-form-item label="交易地点">
          <el-input v-model="form.campus" maxlength="50" placeholder="例如：东校区 3 号楼楼下" style="width: 320px" />
        </el-form-item>

        <el-form-item label="联系方式" prop="contact">
          <el-input v-model="form.contact" maxlength="100" placeholder="微信 / QQ / 手机号" style="width: 320px" />
        </el-form-item>

        <el-form-item label="商品描述">
          <el-input v-model="form.description" type="textarea" :rows="5" maxlength="1000" show-word-limit
                    placeholder="写明使用情况、瑕疵、是否包含配件等，减少沟通成本" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="onSubmit">{{ isEdit ? '保存修改' : '立即发布' }}</el-button>
          <el-button @click="router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createItem, getCategories, getItemDetail, updateItem, uploadImage } from '../api'
import { conditionOptions } from '../utils/dict'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const categories = ref([])
const loading = ref(false)
const submitting = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  title: '',
  categoryId: null,
  price: 10,
  originalPrice: null,
  conditionLevel: 'GOOD',
  coverImage: '',
  campus: '',
  contact: '',
  description: ''
})

const rules = {
  title: [{ required: true, message: '请输入商品标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  conditionLevel: [{ required: true, message: '请选择成色', trigger: 'change' }]
}

const handleUpload = async (options) => {
  try {
    form.coverImage = await uploadImage(options.file)
    ElMessage.success('图片上传成功')
  } catch (e) {
    ElMessage.error('图片上传失败')
  }
}

const onSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateItem(route.params.id, form)
      ElMessage.success('修改成功')
    } else {
      await createItem(form)
      ElMessage.success('发布成功')
    }
    router.push('/my/items')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  categories.value = await getCategories()
  if (!isEdit.value) return
  loading.value = true
  try {
    const detail = await getItemDetail(route.params.id)
    if (!detail.mine) {
      ElMessage.error('只能编辑自己发布的商品')
      router.replace('/')
      return
    }
    Object.assign(form, {
      title: detail.title,
      categoryId: detail.categoryId,
      price: Number(detail.price),
      originalPrice: detail.originalPrice ? Number(detail.originalPrice) : null,
      conditionLevel: detail.conditionLevel,
      coverImage: detail.coverImage || '',
      campus: detail.campus || '',
      contact: detail.contact || '',
      description: detail.description || ''
    })
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.form-card {
  border-radius: 14px;
  max-width: 820px;
  margin: 0 auto;
}

.form-title {
  font-size: 16px;
  font-weight: 600;
}

.unit {
  margin-left: 8px;
  color: var(--text-sub);
  font-size: 13px;
}

.preview {
  width: 150px;
  height: 110px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid var(--border);
}

.upload-holder {
  width: 150px;
  height: 110px;
  border: 1px dashed #c6d2e6;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-sub);
  font-size: 13px;
  background: #fafbfe;
}

.upload-tip {
  width: 100%;
  font-size: 12px;
  color: var(--text-sub);
  margin-top: 4px;
}
</style>
