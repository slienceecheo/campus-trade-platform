<template>
  <div class="profile-page">
    <el-card class="profile-card" shadow="hover">
      <div class="user-info" v-if="userStore.userInfo">
        <el-avatar :size="80" :src="userStore.userInfo.avatar">
          {{ userStore.userInfo.username?.charAt(0).toUpperCase() }}
        </el-avatar>
        <div class="user-details">
          <h3>{{ userStore.userInfo.username }}</h3>
          <p>邮箱: {{ userStore.userInfo.email }}</p>
          <p>手机: {{ userStore.userInfo.phone || '未设置' }}</p>
          <p>信用分: {{ userStore.userInfo.creditScore }}</p>
          <el-tag
            v-if="userStore.isAdmin"
            type="danger"
            size="small"
          >
            管理员
          </el-tag>
          <el-tag v-else type="success" size="small">
            用户
          </el-tag>
        </div>
        <el-button type="primary" size="small" @click="openEditDialog">
          编辑资料
        </el-button>
      </div>
    </el-card>

    <el-card class="profile-card" shadow="hover">
      <template #header>
        <span>账号设置</span>
      </template>
      <div class="profile-links">
        <el-link type="primary" @click="$router.push('/profile/evaluations')">
          我的评价
        </el-link>
        <el-link type="primary" @click="$router.push('/goods/my')">
          我发布的商品
        </el-link>
      </div>
    </el-card>

    <el-card class="profile-card" shadow="hover">
      <template #header>
        <span>修改密码</span>
      </template>
      <el-form
        :model="passwordForm"
        label-width="120px"
        class="password-form"
      >
        <el-form-item label="旧密码" required>
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            show-password
            placeholder="请输入旧密码"
          />
        </el-form-item>
        <el-form-item label="新密码" required>
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            show-password
            placeholder="请输入新密码"
          />
        </el-form-item>
        <el-form-item label="确认新密码" required>
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            show-password
            placeholder="请再次输入新密码"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            :loading="pwdSubmitting"
            @click="changePassword"
          >
            保存
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-dialog v-model="showEditDialog" title="编辑资料" width="400px">
      <el-form :model="editForm" label-width="60px">
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" :loading="editSubmitting" @click="saveProfile">
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import { updateUserInfo, updatePassword } from '@/api/user'

const userStore = useUserStore()

const showEditDialog = ref(false)
const editSubmitting = ref(false)
const editForm = ref({ email: '', phone: '' })

const pwdSubmitting = ref(false)
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

function openEditDialog() {
  editForm.value = {
    email: userStore.userInfo?.email || '',
    phone: userStore.userInfo?.phone || ''
  }
  showEditDialog.value = true
}

async function saveProfile() {
  editSubmitting.value = true
  try {
    await updateUserInfo(editForm.value)
    ElMessage.success('资料更新成功')
    showEditDialog.value = false
    await userStore.fetchUserInfo()
  } catch {
    // handled by interceptor
  } finally {
    editSubmitting.value = false
  }
}

async function changePassword() {
  if (
    !passwordForm.value.oldPassword ||
    !passwordForm.value.newPassword ||
    !passwordForm.value.confirmPassword
  ) {
    ElMessage.warning('请填写完整密码信息')
    return
  }
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.warning('两次密码输入不一致')
    return
  }
  pwdSubmitting.value = true
  try {
    await updatePassword({
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordForm.value = {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    }
  } catch {
    // handled by interceptor
  } finally {
    pwdSubmitting.value = false
  }
}

onMounted(() => {
  if (!userStore.userInfo) {
    userStore.fetchUserInfo()
  }
})
</script>

<style scoped>
.profile-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px 0;
}
.profile-card {
  margin-bottom: 16px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
}
.user-details {
  flex: 1;
}
.user-details h3 {
  margin: 0 0 8px;
  font-size: 20px;
}
.user-details p {
  margin: 4px 0;
  color: #606266;
}
.profile-links {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.password-form {
  max-width: 400px;
}
</style>
