<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="aside">
      <div class="logo">
        <el-icon v-if="isCollapse"><HomeFilled /></el-icon>
        <span v-else>实验室管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="el-menu-vertical"
        :collapse="isCollapse"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/">
          <el-icon><DataBoard /></el-icon>
          <template #title>首页概览</template>
        </el-menu-item>

        <!-- 管理员/负责人权限菜单 -->
        <template v-if="userStore.isAdmin">
          <el-menu-item index="/devices">
            <el-icon><Management /></el-icon>
            <template #title>设备管理</template>
          </el-menu-item>
          
          <el-menu-item index="/apply-review">
            <el-icon><Stamp /></el-icon>
            <template #title>借还审核</template>
          </el-menu-item>

          <el-menu-item index="/repair">
            <el-icon><Tools /></el-icon>
            <template #title>设备报修</template>
          </el-menu-item>
        </template>

        <!-- 负责人专属菜单 -->
        <template v-if="userStore.isSupervisor">
          <el-menu-item index="/users">
            <el-icon><User /></el-icon>
            <template #title>用户管理</template>
          </el-menu-item>
          
          <el-menu-item index="/device-types">
            <el-icon><Collection /></el-icon>
            <template #title>设备类型</template>
          </el-menu-item>

          <el-menu-item index="/labs">
            <el-icon><School /></el-icon>
            <template #title>实验室管理</template>
          </el-menu-item>

          <el-menu-item index="/statistics">
            <el-icon><TrendCharts /></el-icon>
            <template #title>数据统计</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Expand v-if="isCollapse" />
            <Fold v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title">{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-button 
            type="text" 
            class="theme-toggle-btn"
            @click="userStore.toggleTheme()"
            title="切换主题"
          >
            <el-icon v-if="!userStore.isDark"><Moon /></el-icon>
            <el-icon v-else><Sunny /></el-icon>
          </el-button>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              {{ userStore.userInfo.username || '管理员' }}
              <el-tag size="small" type="success" style="margin-left: 8px;">{{ userStore.userInfo.role }}</el-tag>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" :key="route.fullPath" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { 
  DataBoard, Management, Stamp, Tools, User, Collection, School, TrendCharts,
  HomeFilled, Expand, Fold, ArrowDown, Moon, Sunny 
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const activeMenu = computed(() => route.path)

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'password') {
    router.push('/profile?tab=password')
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.aside {
  background-color: #304156;
  transition: width 0.3s;
  overflow: hidden;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  background-color: #2b2f3a;
}
.el-menu-vertical {
  border-right: none;
}
.header {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}
.header-left {
  display: flex;
  align-items: center;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  margin-right: 20px;
}
.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
}
.theme-toggle-btn {
  margin-right: 20px;
  font-size: 18px;
}
.main {
  background-color: #f0f2f5;
  padding: 20px;
}

/* transition */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}
.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>
