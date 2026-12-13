<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
// 从 localStorage 取当前登录用户名，显示在左下角
const username = localStorage.getItem('username') || '同学'

// 左侧导航配置
const navs = [
  { path: '/match', label: 'JD 匹配', index: '01' },
  { path: '/apply', label: '投递记录', index: '02' },
  { path: '/dashboard', label: '数据看板', index: '03' }
]

// 当前高亮菜单
const active = computed(() => route.path)

// 退出：清 token，回到登录页
function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  localStorage.removeItem('userId')
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<template>
  <div class="shell">
    <aside class="sidebar">
      <!-- 品牌区 -->
      <div class="brand">
        <div class="logo">OP</div>
        <div class="brand-text">
          <strong>OfferPilot</strong>
          <span>实习投递助手</span>
        </div>
      </div>

      <!-- 三个功能页的导航 -->
      <nav class="nav">
        <router-link
          v-for="item in navs"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: active === item.path }"
        >
          <span class="nav-index">{{ item.index }}</span>
          <span>{{ item.label }}</span>
        </router-link>
      </nav>

      <!-- 当前用户和退出按钮 -->
      <div class="sidebar-foot">
        <div class="user">
          <span class="avatar">{{ username.slice(0, 1).toUpperCase() }}</span>
          <div>
            <strong>{{ username }}</strong>
            <span>已登录</span>
          </div>
        </div>
        <button class="logout" type="button" @click="logout">退出登录</button>
      </div>
    </aside>

    <!-- 右侧内容区，具体页面由路由决定 -->
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.shell {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 238px minmax(0, 1fr);
}

.sidebar {
  position: sticky;
  top: 0;
  height: 100vh;
  padding: 26px 18px 22px;
  display: flex;
  flex-direction: column;
  color: #e2e8f0;
  background: #0f172a;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 10px 26px;
}

.logo {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  display: grid;
  place-items: center;
  background: #2563eb;
  color: #fff;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: -0.04em;
}

.brand-text {
  display: grid;
  gap: 2px;
}

.brand-text strong {
  font-size: 15px;
  letter-spacing: -0.02em;
}

.brand-text span {
  color: #64748b;
  font-size: 11px;
}

.nav {
  display: grid;
  gap: 6px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 11px 12px;
  border-radius: 10px;
  color: #94a3b8;
  font-size: 14px;
  transition: background 0.16s ease, color 0.16s ease;
}

.nav-item:hover {
  background: rgba(148, 163, 184, 0.1);
  color: #e2e8f0;
}

.nav-item.active {
  background: #1d4ed8;
  color: #fff;
}

.nav-index {
  font-size: 10px;
  color: #64748b;
  letter-spacing: 0.08em;
}

.nav-item.active .nav-index {
  color: #bfdbfe;
}

.sidebar-foot {
  margin-top: auto;
  padding: 16px 10px 0;
  border-top: 1px solid rgba(148, 163, 184, 0.14);
}

.user {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
}

.avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: #1e293b;
  color: #bfdbfe;
  font-size: 13px;
}

.user div {
  display: grid;
  gap: 1px;
}

.user strong {
  font-size: 13px;
}

.user span:not(.avatar) {
  color: #64748b;
  font-size: 11px;
}

.logout {
  width: 100%;
  padding: 9px 12px;
  border: 1px solid rgba(148, 163, 184, 0.24);
  border-radius: 9px;
  background: transparent;
  color: #cbd5e1;
  cursor: pointer;
  font-size: 12px;
}

.logout:hover {
  background: rgba(148, 163, 184, 0.1);
}

.main {
  min-width: 0;
}

@media (max-width: 900px) {
  .shell {
    grid-template-columns: 1fr;
  }

  .sidebar {
    position: static;
    height: auto;
    padding: 16px;
  }

  .brand {
    padding-bottom: 16px;
  }

  .nav {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .nav-item {
    justify-content: center;
    padding: 9px 6px;
    font-size: 12px;
  }

  .nav-index,
  .sidebar-foot {
    display: none;
  }
}
</style>
