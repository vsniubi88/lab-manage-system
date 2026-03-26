<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="user-card">
          <template #header>
            <div class="card-header">
              <span>个人信息</span>
            </div>
          </template>
          <div class="user-info">
            <div class="avatar-container">
              <el-avatar :size="100" icon="UserFilled" />
            </div>
            <div class="info-list">
              <div class="info-item">
                <span class="label">用户名：</span>
                <span class="value">{{ userStore.userInfo.username }}</span>
              </div>
              <div class="info-item">
                <span class="label">真实姓名：</span>
                <span class="value">{{ userStore.userInfo.realName }}</span>
              </div>
              <div class="info-item">
                <span class="label">角色：</span>
                <el-tag type="success">{{ userStore.userInfo.role }}</el-tag>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card>
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本资料" name="info">
              <el-form :model="userForm" label-width="100px" style="max-width: 500px; margin-top: 20px;">
                <el-form-item label="真实姓名">
                  <el-input v-model="userForm.realName" />
                </el-form-item>
                <el-form-item label="电话">
                  <el-input v-model="userForm.phone" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="userForm.email" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleSaveInfo">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            <el-tab-pane label="修改密码" name="password">
              <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="100px" style="max-width: 500px; margin-top: 20px;">
                <el-form-item label="旧密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdatePwd">重置密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()
const activeTab = ref(route.query.tab || 'info')
const pwdFormRef = ref(null)

const userForm = reactive({
  realName: userStore.userInfo.realName,
  phone: userStore.userInfo.phone || '',
  email: userStore.userInfo.email || ''
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validatePass = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入密码不一致!'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validatePass, trigger: 'blur' }
  ]
}

const handleSaveInfo = async () => {
  ElMessage.success('信息保存成功')
  // 这里应该是 API 调用并更新 userStore
}

const handleUpdatePwd = async () => {
  await pwdFormRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success('密码重置成功')
      pwdForm.oldPassword = ''
      pwdForm.newPassword = ''
      pwdForm.confirmPassword = ''
    }
  })
}

onMounted(() => {
  if (route.query.tab) {
    activeTab.value = route.query.tab
  }
})
</script>

<style scoped>
.user-card {
  text-align: center;
}
.avatar-container {
  margin-bottom: 20px;
}
.info-list {
  text-align: left;
}
.info-item {
  margin-bottom: 15px;
  font-size: 14px;
}
.label {
  color: #999;
  width: 80px;
  display: inline-block;
}
.value {
  color: #333;
  font-weight: bold;
}
</style>
