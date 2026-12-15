<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getMe, updateSkills } from '../api/auth'

const route = useRoute()
const router = useRouter()
// 从 localStorage 取当前登录用户名，显示在左下角
const username = localStorage.getItem('username') || '同学'

// 左侧导航配置
const navs = [
  { path: '/match', label: '岗位匹配', index: '01' },
  { path: '/resume', label: '简历优化', index: '02' },
  { path: '/apply', label: '投递记录', index: '03' },
  { path: '/dashboard', label: '数据看板', index: '04' }
]

// 当前高亮菜单
const active = computed(() => route.path)

// 技能编辑弹窗
const skillDialog = ref(false)
const skillLoading = ref(false)
const skillSaving = ref(false)
const skillsText = ref('')

// 打开弹窗时实时拉一次用户资料，避免显示旧技能
async function openSkills() {
  skillDialog.value = true
  skillLoading.value = true
  try {
    const profile = await getMe()
    skillsText.value = profile.skills.join(', ')
  } finally {
    skillLoading.value = false
  }
}

// 保存技能：支持中英文逗号、顿号分隔
async function saveSkills() {
  const skills = skillsText.value
    .split(/[,，、]/)
    .map((item) => item.trim())
    .filter(Boolean)

  if (!skills.length) {
    ElMessage.warning('至少填写一个技能')
    return
  }

  skillSaving.value = true
  try {
    await updateSkills(skills)
    ElMessage.success('技能已更新，下次匹配会使用新技能')
    skillDialog.value = false
  } finally {
    skillSaving.value = false
  }
}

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
      <div class="nav-label">Workspace</div>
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
        <button class="skill-btn" type="button" @click="openSkills">我的技能</button>
        <button class="logout" type="button" @click="logout">退出登录</button>
      </div>
    </aside>

    <!-- 右侧内容区，具体页面由路由决定 -->
    <main class="main">
      <router-view v-slot="{ Component }">
        <transition name="page" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <el-dialog v-model="skillDialog" title="我的技能" width="90%" style="max-width: 420px">
      <div v-loading="skillLoading">
        <p style="margin: 0 0 12px; color: #64748b; font-size: 12px; line-height: 1.6">
          用逗号分隔，例如：Java, Spring Boot, MySQL, Redis。保存后，岗位匹配会使用新技能。
        </p>
        <el-input
          v-model="skillsText"
          type="textarea"
          :rows="4"
          resize="none"
          placeholder="Java, Spring Boot, MySQL"
        />
      </div>
      <template #footer>
        <el-button @click="skillDialog = false">取消</el-button>
        <el-button type="primary" :loading="skillSaving" @click="saveSkills">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.shell {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 244px minmax(0, 1fr);
}

.sidebar {
  position: sticky;
  top: 0;
  height: 100vh;
  padding: 24px 16px 18px;
  display: flex;
  flex-direction: column;
  color: #e4e4e7;
  background: #09090b;
  border-right: 1px solid rgba(255, 255, 255, 0.06);
}

.brand {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 0 8px 24px;
}

.logo {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  background: #fafafa;
  color: #09090b;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: -0.04em;
}

.brand-text {
  display: grid;
  gap: 2px;
}

.brand-text strong {
  color: #fafafa;
  font-size: 14px;
  letter-spacing: -0.02em;
}

.brand-text span {
  color: #71717a;
  font-size: 11px;
}

.nav-label {
  margin: 4px 10px 8px;
  color: #52525b;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.nav {
  display: grid;
  gap: 4px;
}

.nav-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 10px 11px;
  border-radius: 8px;
  color: #a1a1aa;
  font-size: 13.5px;
  transition: background var(--motion-fast) linear, color var(--motion-fast) linear;
}

.nav-item::after {
  content: '';
  position: absolute;
  left: 11px;
  right: 11px;
  bottom: 6px;
  height: 1px;
  background: #fafafa;
  transform: scaleX(0);
  transform-origin: left center;
  transition: transform var(--motion-base) linear;
}

.nav-item.active::after {
  transform: scaleX(1);
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.05);
  color: #fafafa;
}

.nav-item.active {
  background: rgba(255, 255, 255, 0.09);
  color: #fff;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.04);
}

.nav-index {
  min-width: 16px;
  font-size: 10px;
  color: #52525b;
  letter-spacing: 0.06em;
}

.nav-item.active .nav-index {
  color: #fafafa;
}

.sidebar-foot {
  margin-top: auto;
  padding: 14px 8px 0;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.user {
  display: flex;
  align-items: center;
  gap: 9px;
  margin-bottom: 13px;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: #27272a;
  color: #fafafa;
  font-size: 12px;
}

.user div {
  display: grid;
  gap: 1px;
}

.user strong {
  color: #fafafa;
  font-size: 12.5px;
}

.user span:not(.avatar) {
  color: #71717a;
  font-size: 10.5px;
}

.logout {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  background: transparent;
  color: #a1a1aa;
  cursor: pointer;
  font-size: 11.5px;
}

.skill-btn {
  width: 100%;
  margin-bottom: 8px;
  padding: 8px 12px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.06);
  color: #d4d4d8;
  cursor: pointer;
  font-size: 11.5px;
}

.skill-btn:hover {
  background: rgba(255, 255, 255, 0.1);
}

.logout:hover {
  background: rgba(255, 255, 255, 0.05);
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
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }

  .nav-item {
    justify-content: center;
    padding: 9px 6px;
    font-size: 12px;
  }

  .nav-index,
  .nav-label,
  .sidebar-foot {
    display: none;
  }
}
</style>
