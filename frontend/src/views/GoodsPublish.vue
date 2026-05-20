<template>
  <div class="goods-publish">
    <div class="form-card">
      <h2 class="form-title">发布二手商品</h2>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        class="publish-form"
      >
        <el-form-item label="商品标题" prop="title">
          <el-input
            v-model="form.title"
            placeholder="请输入商品标题"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width:100%">
            <el-option label="书籍" value="BOOK" />
            <el-option label="电子产品" value="ELECTRONICS" />
            <el-option label="生活用品" value="LIFESTYLE" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>

        <el-form-item label="成色" prop="condition">
          <el-select v-model="form.condition" placeholder="请选择成色" style="width:100%">
            <el-option label="全新" value="NEW" />
            <el-option label="九成新" value="LIKE_NEW" />
            <el-option label="八成新" value="GOOD" />
            <el-option label="七成新" value="FAIR" />
            <el-option label="六成新及以下" value="POOR" />
          </el-select>
        </el-form-item>

        <el-form-item label="价格" prop="price">
          <el-input-number
            v-model="form.price"
            :min="0"
            :precision="2"
            :step="1"
            style="width:200px"
          />
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="6"
            placeholder="请描述商品的详细信息..."
          />
        </el-form-item>

        <el-form-item label="图片">
          <el-upload
            ref="uploadRef"
            list-type="picture-card"
            multiple
            accept="image/*"
            :auto-upload="false"
            :file-list="fileList"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持 jpg/png 格式，建议比例 1:1</div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">
            发布商品
          </el-button>
          <el-button size="large" @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { publishGoods, uploadImagesAPI } from '@/api/goods'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const uploadRef = ref(null)
const submitting = ref(false)
const fileList = ref([])
const newFiles = ref([])

const form = reactive({
  title: '',
  category: '',
  condition: '',
  price: undefined,
  description: ''
})

const rules = {
  title: [
    { required: true, message: '请输入商品标题', trigger: 'blur' },
    { max: 200, message: '标题不能超过200字', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  condition: [
    { required: true, message: '请选择成色', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入商品描述', trigger: 'blur' }
  ]
}

function handleFileChange(uploadFile) {
  newFiles.value.push(uploadFile.raw)
}

function handleFileRemove(uploadFile) {
  const idx = newFiles.value.indexOf(uploadFile.raw)
  if (idx > -1) newFiles.value.splice(idx, 1)
}

async function uploadImages() {
  if (newFiles.value.length === 0) return []
  const res = await uploadImagesAPI(newFiles.value)
  if (res.code === 200 && res.data) {
    return Array.isArray(res.data) ? res.data : (res.data.urls || [])
  }
  ElMessage.error('图片上传失败')
  throw new Error('upload failed')
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    let imageUrls = []
    if (newFiles.value.length > 0) {
      imageUrls = await uploadImages()
    }

    const payload = {
      title: form.title,
      category: form.category,
      description: form.description,
      condition: form.condition,
      price: form.price,
      images: JSON.stringify(imageUrls)
    }

    const res = await publishGoods(payload)
    if (res.code === 200) {
      ElMessage.success('发布成功，审核通过后展示')
      router.push('/goods/my')
    }
  } catch {
    // error already handled by interceptor
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
  }
})
</script>

<style scoped>
.goods-publish {
  max-width: 700px;
  margin: 0 auto;
  padding: 20px 0;
}
.form-card {
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  border: 1px solid #ebeef5;
}
.form-title {
  font-size: 22px;
  font-weight: 600;
  margin: 0 0 24px;
  text-align: center;
}
.publish-form {
  max-width: 560px;
  margin: 0 auto;
}
.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}
</style>
