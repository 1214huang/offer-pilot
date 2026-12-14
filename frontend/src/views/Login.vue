<script setup>
import { nextTick, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register } from '../api/auth'

const router = useRouter()

// 当前模式：login 登录 / register 注册
const mode = ref('login')
const loading = ref(false)
const formRef = ref()
const submitRef = ref()

// 登录成功动画状态
const curveVisible = ref(false)
const curvePath = ref('')
const curveSvg = ref()
const successVisible = ref(false)
const successUser = ref('')
const viewport = reactive({ width: 1440, height: 900 })
const curveEnd = reactive({ x: 0, y: 0 })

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

// 从登录按钮中心出发，画一条向上弯折的曲线
function buildCurve() {
  const button = submitRef.value?.$el
  if (!button) return

  const rect = button.getBoundingClientRect()
  const startX = rect.left + rect.width / 2
  const startY = rect.top + rect.height / 2
  const width = window.innerWidth
  const endX = Math.min(width - 86, Math.max(width / 2 + 110, startX + 120))
  const endY = 68

  viewport.width = width
  viewport.height = window.innerHeight
  curveEnd.x = endX
  curveEnd.y = endY
  curvePath.value = [
    `M ${startX} ${startY}`,
    `C ${startX + 82} ${startY - 92}, ${startX + 8} ${startY - 190}, ${startX + 118} ${startY - 238}`,
    `S ${endX - 94} ${endY + 104}, ${endX} ${endY}`
  ].join(' ')
}

// 登录成功：曲线向上生长 → 成功页从底部升起 → 进入工作台
async function playSuccess(username) {
  successUser.value = username
  buildCurve()
  curveVisible.value = true
  await nextTick()

  const path = curveSvg.value?.querySelector('path')
  if (path) {
    const length = path.getTotalLength()
    path.style.strokeDasharray = `${length}`
    path.style.strokeDashoffset = `${length}`
    // 强制一次重排，让 transition 生效
    void path.getBoundingClientRect()
    path.style.transition = 'stroke-dashoffset 760ms cubic-bezier(.65, 0, .35, 1)'
    path.style.strokeDashoffset = '0'
  }

  // 等曲线基本画完，再让成功页从底部升起
  await new Promise((resolve) => setTimeout(resolve, 900))
  successVisible.value = true
  await new Promise((resolve) => setTimeout(resolve, 2000))
}

// 提交：先做表单校验，再根据当前模式调登录或注册
async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  const isLogin = mode.value === 'login'
  loading.value = true
  try {
    const data = isLogin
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
    if (isLogin) {
      await playSuccess(data.username)
    } else {
      ElMessage.success('注册成功，已自动登录')
    }
    router.push('/match')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page" :class="{ 'is-success': successVisible }">
    <header class="login-brand">
      <div class="brand-mark">OP</div>
      <div class="brand-name">
        <strong>OfferPilot</strong>
        <span>实习投递助手</span>
      </div>
    </header>
    <span class="login-meta">v1.0 · Demo</span>

    <main class="login-center">
      <div class="login-intro">
        <span class="kicker">Internship workspace</span>
        <h1>把每一次投递，<br />变成有准备的下一步。</h1>
        <p>匹配 JD、记录进度、看清差距。</p>
      </div>

      <section class="login-card">
        <div class="card-head">
          <span class="card-index">{{ mode === 'login' ? '01 / 03' : '02 / 03' }}</span>
          <h2>{{ mode === 'login' ? '欢迎回来' : '创建账号' }}</h2>
          <p>{{ mode === 'login' ? '登录后继续管理你的实习投递。' : '先填一下你的技能，匹配时会更准确。' }}</p>
        </div>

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

          <el-button ref="submitRef" class="submit" type="primary" size="large" :loading="loading" @click="submit">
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
      </section>
    </main>

    <!-- 登录成功后从按钮向上生长的曲线 -->
    <svg
      v-if="curveVisible"
      ref="curveSvg"
      class="success-curve"
      :viewBox="`0 0 ${viewport.width} ${viewport.height}`"
      aria-hidden="true"
    >
      <defs>
        <linearGradient id="curveGradient" x1="0" y1="1" x2="1" y2="0">
          <stop offset="0%" stop-color="#fafafa" />
          <stop offset="100%" stop-color="#60a5fa" />
        </linearGradient>
      </defs>
      <path :d="curvePath" />
      <circle :cx="curveEnd.x" :cy="curveEnd.y" r="3" class="curve-dot" />
    </svg>

    <!-- 成功页：从底部升起 + 模糊过渡 -->
    <transition name="success-rise">
      <div v-if="successVisible" class="success-screen">
        <div class="success-inner">
          <div class="success-mark">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="m5 12 4 4L19 6" />
            </svg>
          </div>
          <span class="success-kicker">Welcome aboard</span>
          <h2>登录成功</h2>
          <p>{{ successUser }}，正在进入你的工作台...</p>
          <div class="success-bar"><span></span></div>
        </div>
      </div>
    </transition>
  </div>
</template>

<style scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  color: #fafafa;
  background:
    radial-gradient(820px 520px at 82% 4%, rgba(59, 130, 246, 0.18), transparent 64%),
    radial-gradient(620px 380px at 8% 100%, rgba(16, 185, 129, 0.08), transparent 65%),
    #09090b;
}

.login-page::before {
  content: "";
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.035) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.035) 1px, transparent 1px);
  background-size: 56px 56px;
  mask-image: radial-gradient(circle at 50% 20%, #000, transparent 70%);
  pointer-events: none;
}

.login-page::after {
  content: "OFFER";
  position: absolute;
  top: 14vh;
  right: -3vw;
  color: transparent;
  font-size: 22vw;
  font-weight: 800;
  letter-spacing: -0.08em;
  line-height: 0.8;
  -webkit-text-stroke: 1px rgba(255, 255, 255, 0.035);
  pointer-events: none;
  user-select: none;
}

.login-brand {
  position: absolute;
  top: 34px;
  left: 40px;
  z-index: 3;
  display: flex;
  align-items: center;
  gap: 10px;
  transition: transform 0.8s cubic-bezier(0.16, 1, 0.3, 1), opacity 0.6s ease, filter 0.8s ease;
}

.brand-mark {
  width: 38px;
  height: 38px;
  border-radius: 11px;
  display: grid;
  place-items: center;
  background: #fafafa;
  color: #09090b;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: -0.04em;
}

.brand-name {
  display: grid;
  gap: 1px;
}

.brand-name strong {
  font-size: 13px;
  letter-spacing: -0.02em;
}

.brand-name span {
  color: #71717a;
  font-size: 10px;
}

.login-meta {
  position: absolute;
  top: 44px;
  right: 42px;
  z-index: 3;
  color: #52525b;
  font-size: 10px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  transition: transform 0.8s cubic-bezier(0.16, 1, 0.3, 1), opacity 0.6s ease, filter 0.8s ease;
}

.login-center {
  position: relative;
  z-index: 2;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 28px;
  padding: 104px 24px 52px;
  transition: transform 0.95s cubic-bezier(0.16, 1, 0.3, 1), opacity 0.7s ease, filter 0.8s ease;
  will-change: transform, opacity, filter;
}

/* 成功页升起时，登录内容整体向上退场 */
.login-page.is-success .login-center {
  transform: translateY(-18vh) scale(0.965);
  opacity: 0;
  filter: blur(12px);
}

.login-page.is-success .login-brand,
.login-page.is-success .login-meta {
  transform: translateY(-60px);
  opacity: 0;
  filter: blur(6px);
}

.login-intro {
  width: 100%;
  max-width: 440px;
  text-align: left;
}

.kicker {
  color: #71717a;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.15em;
  text-transform: uppercase;
}

.login-intro h1 {
  margin: 12px 0 0;
  font-size: clamp(30px, 3.4vw, 42px);
  font-weight: 600;
  line-height: 1.16;
  letter-spacing: -0.05em;
  background: linear-gradient(180deg, #fafafa 15%, #a1a1aa 100%);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.login-intro p {
  margin: 12px 0 0;
  color: #71717a;
  font-size: 13px;
}

.login-card {
  position: relative;
  width: 100%;
  max-width: 440px;
  padding: 34px 32px;
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 26px;
  background: rgba(24, 24, 27, 0.74);
  backdrop-filter: blur(18px);
  box-shadow: 0 30px 90px rgba(0, 0, 0, 0.45);
}

.login-card::before {
  content: "";
  position: absolute;
  top: 0;
  left: 18%;
  right: 18%;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.55), transparent);
}

.card-head {
  display: grid;
  gap: 6px;
  margin-bottom: 20px;
}

.card-index {
  color: #52525b;
  font-size: 10px;
  letter-spacing: 0.12em;
}

.card-head h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  letter-spacing: -0.035em;
}

.card-head p {
  margin: 0;
  color: #71717a;
  font-size: 12px;
}

.mode-switch {
  display: inline-flex;
  padding: 3px;
  margin-bottom: 20px;
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.035);
}

.mode-switch button {
  border: 0;
  background: transparent;
  padding: 6px 18px;
  border-radius: 999px;
  color: #71717a;
  cursor: pointer;
  font-size: 12px;
}

.mode-switch button.active {
  background: #fafafa;
  color: #09090b;
  font-weight: 500;
}

.login-card :deep(.el-form-item) {
  margin-bottom: 16px;
}

.login-card :deep(.el-form-item__label) {
  padding-bottom: 6px;
  color: #a1a1aa;
  font-size: 12px;
}

.login-card :deep(.el-form-item__error) {
  padding-top: 4px;
  color: #f87171;
  font-size: 11px;
}

.login-card :deep(.el-input__wrapper) {
  min-height: 46px;
  padding: 1px 18px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.045);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.12);
}

.login-card :deep(.el-input__wrapper.is-focus) {
  box-shadow:
    inset 0 0 0 1px rgba(255, 255, 255, 0.5),
    0 0 0 4px rgba(255, 255, 255, 0.06);
}

.login-card :deep(.el-input__inner) {
  color: #fafafa;
}

.login-card :deep(.el-input__inner::placeholder) {
  color: #52525b;
}

.login-card :deep(.el-input__password) {
  color: #71717a;
}

.submit {
  width: 100%;
  height: 48px;
  margin-top: 6px;
  border-radius: 999px;
  background: #fafafa;
  border-color: #fafafa;
  color: #09090b;
  font-weight: 600;
}

.submit:hover {
  background: #e4e4e7;
  border-color: #e4e4e7;
  color: #09090b;
}

.demo-tip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 16px;
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.035);
  border: 1px dashed rgba(255, 255, 255, 0.12);
  color: #71717a;
  font-size: 11px;
}

.demo-tip button {
  border: 0;
  background: transparent;
  color: #fafafa;
  cursor: pointer;
  padding: 0;
  font-weight: 500;
  white-space: nowrap;
}

.switch-hint {
  margin: 18px 0 0;
  color: #71717a;
  font-size: 12px;
}

.switch-hint button {
  border: 0;
  background: transparent;
  color: #fafafa;
  cursor: pointer;
  padding: 0;
  font-weight: 500;
}

.success-curve {
  position: fixed;
  inset: 0;
  z-index: 60;
  width: 100%;
  height: 100%;
  overflow: visible;
  pointer-events: none;
}

.success-curve path {
  fill: none;
  stroke: url(#curveGradient);
  stroke-width: 1.6;
  stroke-linecap: round;
  filter: drop-shadow(0 0 8px rgba(250, 250, 250, 0.5));
}

.curve-dot {
  fill: #fafafa;
  filter: drop-shadow(0 0 8px rgba(250, 250, 250, 0.9));
  animation: dotPulse 1.2s ease-in-out infinite;
}

.success-screen {
  position: fixed;
  inset: 0;
  z-index: 80;
  display: grid;
  place-items: center;
  padding: 24px;
  background: rgba(9, 9, 11, 0.76);
  backdrop-filter: blur(20px);
  transform-origin: 50% 100%;
  will-change: transform, opacity, filter;
}

.success-inner {
  display: grid;
  justify-items: center;
  text-align: center;
}

.success-mark {
  width: 66px;
  height: 66px;
  margin-bottom: 18px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(255, 255, 255, 0.06);
  box-shadow: 0 0 46px rgba(255, 255, 255, 0.16);
}

.success-mark svg {
  width: 28px;
  height: 28px;
}

.success-kicker {
  color: #71717a;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.15em;
  text-transform: uppercase;
}

.success-inner h2 {
  margin: 10px 0 0;
  font-size: 32px;
  font-weight: 600;
  letter-spacing: -0.04em;
}

.success-inner p {
  margin: 10px 0 0;
  color: #a1a1aa;
  font-size: 13px;
}

.success-bar {
  width: 220px;
  height: 3px;
  margin-top: 24px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  overflow: hidden;
}

.success-bar span {
  display: block;
  width: 42%;
  height: 100%;
  border-radius: inherit;
  background: #fafafa;
  animation: successLoad 1.2s ease-in-out infinite;
}

.success-rise-enter-active {
  animation: successRise 0.95s cubic-bezier(0.16, 1, 0.3, 1) both;
}

@keyframes successRise {
  0% {
    transform: translateY(100%) scale(0.92);
    opacity: 0;
    filter: blur(18px);
  }
  55% {
    transform: translateY(0) scale(1.035);
    opacity: 1;
    filter: blur(0);
  }
  100% {
    transform: translateY(0) scale(1);
    opacity: 1;
    filter: blur(0);
  }
}

.success-rise-leave-active {
  transition: opacity 0.24s ease;
}

.success-rise-leave-to {
  opacity: 0;
}

@keyframes dotPulse {
  0%,
  100% {
    opacity: 0.55;
    r: 3;
  }
  50% {
    opacity: 1;
    r: 4.5;
  }
}

@keyframes successLoad {
  0% {
    transform: translateX(-100%);
  }
  100% {
    transform: translateX(340%);
  }
}

@media (max-width: 640px) {
  .login-brand {
    top: 24px;
    left: 22px;
  }

  .login-meta {
    top: 32px;
    right: 22px;
  }

  .login-center {
    padding: 94px 20px 40px;
    gap: 22px;
  }

  .login-card {
    padding: 28px 22px;
    border-radius: 22px;
  }

  .login-page::after {
    top: 10vh;
    font-size: 42vw;
  }
}

@media (prefers-reduced-motion: reduce) {
  .login-center,
  .login-brand,
  .login-meta {
    transition: none;
  }

  .success-curve path {
    transition: none !important;
  }

  .success-rise-enter-active {
    animation-duration: 0.01ms;
  }

  .curve-dot,
  .success-bar span {
    animation: none;
  }
}
</style>
