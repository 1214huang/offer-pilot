<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register } from '../api/auth'

const router = useRouter()
// 当前模式：login 登录 / register 注册
const mode = ref('login')
const loading = ref(false)
const formRef = ref()

// 登录和注册共用这份表单
const form = reactive({
  username: '',
  password: '',
  skillsText: ''
})

// Element Plus 表单校验规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 32, message: '用户名长度 3-32 位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 64, message: '密码长度 6-64 位', trigger: 'blur' }
  ]
}

// 切换登录/注册，并清掉上一次的校验提示
function switchMode(next) {
  mode.value = next
  formRef.value?.clearValidate()
}

// 演示账号一键填入，方便面试官直接体验
function fillDemo() {
  mode.value = 'login'
  form.username = 'demo'
  form.password = 'demo123456'
  formRef.value?.clearValidate()
}

// 登录成功后把 token 和用户信息存本地，后续请求会自动带上
function saveLogin(data) {
  localStorage.setItem('token', data.token)
  localStorage.setItem('username', data.username)
  localStorage.setItem('userId', data.userId)
}

// 提交：先做表单校验，再根据当前模式调登录或注册
async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const data = mode.value === 'login'
      ? await login({ username: form.username, password: form.password })
      : await register({
          username: form.username,
          password: form.password,
          skills: form.skillsText
            .split(/[,，、]/)
            .map((item) => item.trim())
            .filter(Boolean)
        })

    saveLogin(data)
    ElMessage.success(mode.value === 'login' ? '登录成功' : '注册成功，已自动登录')
    router.push('/match')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <!-- 左侧品牌介绍 -->
    <section class="brand-panel">
      <div class="brand-mark">OP</div>
      <span class="brand-kicker">Internship workspace</span>
      <h1>OfferPilot</h1>
      <p class="brand-sub">把每一次投递，变成有准备的下一步。</p>

      <ul class="feature-list">
        <li>粘贴 JD，立刻看到技能差距</li>
        <li>记录投递，面试进度一目了然</li>
        <li>用数据决定下一步补什么</li>
      </ul>

      <div class="brand-foot">Java · Spring Boot · Vue3</div>
    </section>

    <!-- 右侧登录/注册表单 -->
    <section class="form-panel">
      <div class="form-card">
        <h2>{{ mode === 'login' ? '欢迎回来' : '创建账号' }}</h2>
        <p class="hint">
          {{ mode === 'login' ? '登录后继续管理你的实习投递。' : '先填一下你的技能，匹配时会更准确。' }}
        </p>

        <div class="mode-switch">
          <button :class="{ active: mode === 'login' }" type="button" @click="switchMode('login')">登录</button>
          <button :class="{ active: mode === 'register' }" type="button" @click="switchMode('register')">注册</button>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="submit">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" size="large" placeholder="例如 alice" />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              show-password
              size="large"
              placeholder="至少 6 位"
              @keyup.enter="submit"
            />
          </el-form-item>

          <el-form-item v-if="mode === 'register'" label="我会的技能">
            <el-input
              v-model="form.skillsText"
              size="large"
              placeholder="用逗号分隔，例如 Java, Spring Boot, MySQL"
            />
          </el-form-item>

          <el-button class="submit" type="primary" size="large" :loading="loading" @click="submit">
            {{ mode === 'login' ? '登录' : '注册并登录' }}
          </el-button>
        </el-form>

        <div v-if="mode === 'login'" class="demo-tip">
          <span>体验账号：demo / demo123456</span>
          <button type="button" @click="fillDemo">一键填入</button>
        </div>

        <p class="switch-hint">
          {{ mode === 'login' ? '还没有账号？' : '已经有账号？' }}
          <button type="button" @click="switchMode(mode === 'login' ? 'register' : 'login')">
            {{ mode === 'login' ? '创建一个' : '去登录' }}
          </button>
        </p>
      </div>
    </section>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
}

.brand-panel {
  position: relative;
  overflow: hidden;
  padding: 64px 56px;
  color: #fff;
  background: #09090b;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.brand-panel::before {
  content: "";
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.04) 1px, transparent 1px);
  background-size: 44px 44px;
  mask-image: radial-gradient(circle at 30% 20%, #000, transparent 74%);
}

.brand-panel::after {
  content: "";
  position: absolute;
  width: 540px;
  height: 540px;
  right: -190px;
  bottom: -230px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(59, 130, 246, 0.26), transparent 65%);
  filter: blur(12px);
}

.brand-panel > * {
  position: relative;
  z-index: 1;
}

.brand-mark {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: grid;
  place-items: center;
  background: #fafafa;
  color: #09090b;
  font-weight: 700;
  letter-spacing: -0.04em;
}

.brand-kicker {
  margin-top: 26px;
  color: #71717a;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.brand-panel h1 {
  margin: 10px 0 0;
  font-size: 48px;
  font-weight: 650;
  letter-spacing: -0.05em;
}

.brand-sub {
  margin: 12px 0 0;
  max-width: 390px;
  color: #a1a1aa;
  font-size: 15px;
  line-height: 1.7;
}

.feature-list {
  margin: 34px 0 0;
  padding: 0;
  list-style: none;
  display: grid;
  gap: 14px;
  color: #d4d4d8;
  font-size: 13.5px;
}

.feature-list li {
  display: flex;
  align-items: center;
}

.feature-list li::before {
  content: "";
  width: 6px;
  height: 6px;
  margin-right: 10px;
  border-radius: 2px;
  background: #3b82f6;
}

.brand-foot {
  position: absolute;
  left: 56px;
  bottom: 40px;
  color: #52525b;
  font-size: 11px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.form-panel {
  display: grid;
  place-items: center;
  padding: 36px;
  background: #fafafa;
}

.form-card {
  width: 100%;
  max-width: 410px;
  padding: 34px 32px;
  border: 1px solid var(--line);
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 1px 2px rgba(24, 24, 27, 0.04), 0 20px 44px rgba(24, 24, 27, 0.04);
}

.form-card h2 {
  margin: 0;
  font-size: 26px;
  font-weight: 650;
  letter-spacing: -0.035em;
}

.hint {
  margin: 8px 0 22px;
  color: var(--muted);
  font-size: 13px;
}

.mode-switch {
  display: inline-flex;
  padding: 3px;
  margin-bottom: 22px;
  border: 1px solid var(--line);
  border-radius: 9px;
  background: #f4f4f5;
}

.mode-switch button {
  border: 0;
  background: transparent;
  padding: 6px 18px;
  border-radius: 7px;
  color: var(--muted);
  cursor: pointer;
  font-size: 13px;
}

.mode-switch button.active {
  background: #fff;
  color: #18181b;
  box-shadow: 0 1px 2px rgba(24, 24, 27, 0.08);
}

.submit {
  width: 100%;
  margin-top: 8px;
}

.switch-hint {
  margin: 18px 0 0;
  color: var(--muted);
  font-size: 13px;
}

.demo-tip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 14px;
  padding: 10px 12px;
  border-radius: 9px;
  background: #fafafa;
  border: 1px solid var(--line);
  color: var(--muted);
  font-size: 12px;
}

.demo-tip button {
  border: 0;
  background: transparent;
  color: #18181b;
  cursor: pointer;
  padding: 0;
  font-weight: 500;
  white-space: nowrap;
}

.switch-hint button {
  border: 0;
  background: transparent;
  color: #18181b;
  cursor: pointer;
  padding: 0;
  font-weight: 500;
}

@media (max-width: 860px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .brand-panel {
    padding: 42px 28px;
  }

  .brand-panel h1 {
    font-size: 34px;
  }

  .brand-foot {
    display: none;
  }

  .form-panel {
    padding: 28px 20px 48px;
  }
}

@media (max-width: 480px) {
  .form-card {
    padding: 26px 20px;
  }
}
</style>
