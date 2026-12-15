<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getJdHistory, matchJd } from '../api/jd'

const router = useRouter()

// 示例岗位，方便第一次直接点按钮体验
const sampleJd = `负责后端服务开发，要求熟悉 Java、Spring Boot、MySQL、Redis，了解 Kafka、Docker、微服务，有高并发经验；前端了解 JavaScript 即可。`

// 左侧表单：岗位标题 + 岗位描述
const form = reactive({
  title: 'Java 后端开发实习生',
  rawText: ''
})

// result 是当前匹配结果，history 是历史记录
const loading = ref(false)
const historyLoading = ref(false)
const result = ref(null)
const history = ref([])

// 把当前匹配记录带到投递页，岗位先自动填好
function goApply() {
  if (!result.value) return
  router.push({
    path: '/apply',
    query: {
      jdId: String(result.value.recordId),
      position: form.title.trim()
    }
  })
}

// 点“填入示例岗位”时把示例文本放进输入框
function fillSample() {
  form.rawText = sampleJd
}

// 开始匹配：校验输入 → 调后端 → 刷新历史
async function runMatch() {
  if (!form.title.trim()) {
    ElMessage.warning('先填写岗位标题')
    return
  }
  if (!form.rawText.trim()) {
    ElMessage.warning('先把岗位描述粘贴进来')
    return
  }

  loading.value = true
  try {
    result.value = await matchJd({
      title: form.title.trim(),
      rawText: form.rawText.trim()
    })
    ElMessage.success('匹配完成')
    await loadHistory()
  } finally {
    loading.value = false
  }
}

// 页面打开和每次匹配后，都重新拉一次历史
async function loadHistory() {
  historyLoading.value = true
  try {
    history.value = await getJdHistory()
  } finally {
    historyLoading.value = false
  }
}

// 根据分数换颜色：80 以上绿，60 以上橙，否则红
function scoreColor(score) {
  if (score >= 80) return '#16a34a'
  if (score >= 60) return '#d97706'
  return '#dc2626'
}

// 把后端返回的时间格式化成“月-日 时:分”
function formatTime(value) {
  if (!value) return ''
  return new Date(value).toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 页面加载时先拉历史记录
onMounted(loadHistory)
</script>

<template>
  <div class="page">
    <div class="page-header">
      <div>
        <span class="page-kicker">Workspace / 岗位匹配</span>
        <h1 class="page-title">岗位匹配</h1>
        <p class="page-sub">粘贴岗位描述，看看你已经会什么、还差什么。</p>
      </div>
      <el-button plain @click="fillSample">填入示例岗位</el-button>
    </div>

    <div class="match-layout">
      <!-- 左侧：粘贴岗位描述的输入区 -->
      <section class="card editor-card">
        <div class="section-head">
          <h2>岗位信息</h2>
          <span>描述越完整，匹配越准</span>
        </div>

        <el-form label-position="top">
          <el-form-item label="岗位标题">
            <el-input v-model="form.title" size="large" placeholder="例如：Java 后端开发实习生" />
          </el-form-item>

          <el-form-item label="岗位描述">
            <el-input
              v-model="form.rawText"
              type="textarea"
              :rows="13"
              resize="none"
              placeholder="把招聘网站上的岗位描述整段粘贴到这里..."
            />
          </el-form-item>
        </el-form>

        <div class="editor-foot">
          <span class="muted">当前会从岗位描述中识别 Java、Spring Boot、MySQL、Redis 等技能</span>
          <el-button type="primary" size="large" :loading="loading" @click="runMatch">
            开始匹配
          </el-button>
        </div>
      </section>

      <!-- 右侧：匹配结果区 -->
      <section class="card result-card">
        <div class="section-head">
          <h2>匹配结果</h2>
          <span v-if="result">记录 #{{ result.recordId }}</span>
        </div>

        <transition name="result" mode="out-in">
          <div v-if="!result" key="empty" class="empty-state">
            <div class="empty-ring">0</div>
            <strong>还没有匹配结果</strong>
            <p>把左边的岗位描述粘进来，然后点“开始匹配”。</p>
          </div>

          <div v-else key="result" class="result-content">
          <div class="result-hero">
            <div class="score-ring" :style="{ '--score': result.score, '--ring': scoreColor(result.score) }">
              <div class="score-inner">
                <strong>{{ result.score }}</strong>
                <span>匹配分</span>
              </div>
            </div>
            <div class="hero-copy">
              <span class="result-pill" :class="result.score >= 80 ? 'good' : result.score >= 60 ? 'mid' : 'low'">
                {{ result.score >= 80 ? '建议投递' : result.score >= 60 ? '补齐后投' : '先补短板' }}
              </span>
              <span class="eyebrow">技能匹配度</span>
              <strong>{{ result.hit.length }} / {{ result.jdSkills.length }} 项命中</strong>
              <p>
                {{ result.score >= 80 ? '匹配度很高，可以直接投。' : result.score >= 60 ? '基础不错，补几个短板再投。' : '差距有点大，先按缺失技能补一周。' }}
              </p>
            </div>
          </div>

          <div class="result-actions">
            <el-button type="primary" @click="goApply">用这个岗位去投递</el-button>
          </div>

          <div class="mini-stats">
            <div>
              <span>岗位要求</span>
              <strong>{{ result.jdSkills.length }}</strong>
            </div>
            <div>
              <span>已掌握</span>
              <strong class="green">{{ result.hit.length }}</strong>
            </div>
            <div>
              <span>待补齐</span>
              <strong class="orange">{{ result.missing.length }}</strong>
            </div>
          </div>

          <div class="skill-section">
            <div class="skill-title">
              <span class="dot green-dot"></span>
              已掌握
            </div>
            <div v-if="result.hit.length" class="tag-row">
              <el-tag v-for="skill in result.hit" :key="skill" type="success" effect="light">{{ skill }}</el-tag>
            </div>
            <p v-else class="muted small">这次没有命中技能，先把技能库补全。</p>
          </div>

          <div class="skill-section">
            <div class="skill-title">
              <span class="dot orange-dot"></span>
              待补齐
            </div>
            <div v-if="result.missing.length" class="tag-row">
              <el-tag v-for="skill in result.missing" :key="skill" type="warning" effect="light">{{ skill }}</el-tag>
            </div>
            <p v-else class="muted small">岗位要求的技能你都有了。</p>
          </div>

          <div class="skill-section">
            <div class="skill-title">
              <span class="dot gray-dot"></span>
              岗位要求里的技能
            </div>
            <div class="tag-row">
              <el-tag v-for="skill in result.jdSkills" :key="skill" effect="plain">{{ skill }}</el-tag>
            </div>
          </div>
          </div>
        </transition>
      </section>
    </div>

    <!-- 底部：最近匹配历史 -->
    <section class="card history-card">
      <div class="section-head">
        <h2>最近匹配</h2>
        <span>每次匹配都会自动保存</span>
      </div>

      <div v-if="historyLoading" class="empty">加载中...</div>
      <div v-else-if="!history.length" class="empty">还没有历史记录，先匹配一个岗位。</div>
      <transition-group name="row" tag="div" class="history-list">
        <div v-for="item in history" :key="item.id" class="history-item">
          <div class="history-main">
            <strong>{{ item.title }}</strong>
            <span>{{ formatTime(item.createdAt) }}</span>
          </div>
          <div class="history-score" :style="{ color: scoreColor(item.score) }">{{ item.score }}%</div>
          <div class="history-skills">
            <el-tag v-for="skill in item.hit.slice(0, 3)" :key="skill" size="small" type="success" effect="light">
              {{ skill }}
            </el-tag>
            <el-tag v-if="item.missing.length" size="small" type="warning" effect="light">
              缺 {{ item.missing.length }} 项
            </el-tag>
          </div>
        </div>
      </transition-group>
    </section>
  </div>
</template>

<style scoped>
.match-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, 0.95fr);
  gap: 18px;
}

.section-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.section-head h2 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: -0.02em;
}

.section-head span {
  color: var(--muted);
  font-size: 12px;
}

.editor-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 4px;
}

.editor-foot .muted {
  font-size: 12px;
  line-height: 1.5;
}

.result-card {
  min-height: 540px;
}

.empty-state {
  min-height: 430px;
  display: grid;
  place-items: center;
  align-content: center;
  gap: 8px;
  text-align: center;
  color: var(--muted);
}

.empty-ring {
  width: 92px;
  height: 92px;
  margin-bottom: 8px;
  border: 8px solid #e2e8f0;
  border-radius: 50%;
  display: grid;
  place-items: center;
  color: #cbd5e1;
  font-size: 26px;
  font-weight: 700;
}

.empty-state strong {
  color: var(--ink);
  font-size: 15px;
}

.empty-state p {
  margin: 0;
  font-size: 12px;
}

.result-hero {
  display: flex;
  align-items: center;
  gap: 22px;
  padding: 6px 0 20px;
  border-bottom: 1px solid var(--line);
}

.score-ring {
  width: 124px;
  height: 124px;
  flex: 0 0 auto;
  border-radius: 50%;
  display: grid;
  place-items: center;
  position: relative;
  background: conic-gradient(var(--ring) calc(var(--score) * 1%), #e4e4e7 0);
}

.score-ring::before {
  content: "";
  position: absolute;
  inset: 9px;
  border-radius: 50%;
  background: #fff;
  box-shadow: inset 0 0 0 1px var(--line);
}

.score-inner {
  position: relative;
  display: grid;
  place-items: center;
}

.score-inner strong {
  font-size: 32px;
  line-height: 1;
  letter-spacing: -0.055em;
}

.score-inner span {
  margin-top: 4px;
  color: var(--muted);
  font-size: 10px;
}

.hero-copy {
  display: grid;
  justify-items: start;
  gap: 6px;
}

.result-pill {
  display: inline-flex;
  align-items: center;
  padding: 3px 8px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: #f4f4f5;
  color: #52525b;
  font-size: 11px;
  font-weight: 500;
}

.result-pill.good {
  border-color: #a7f3d0;
  background: #ecfdf5;
  color: #047857;
}

.result-pill.mid {
  border-color: #fde68a;
  background: #fffbeb;
  color: #b45309;
}

.result-pill.low {
  border-color: #fecaca;
  background: #fef2f2;
  color: #b91c1c;
}

.eyebrow {
  color: #a1a1aa;
  font-size: 11px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.hero-copy strong {
  font-size: 20px;
  font-weight: 600;
  letter-spacing: -0.02em;
}

.hero-copy p {
  margin: 0;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.5;
}

.mini-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  padding: 18px 0;
}

.result-actions {
  display: flex;
  justify-content: flex-end;
  padding: 2px 0 14px;
  border-bottom: 1px solid var(--line);
}

.mini-stats div {
  display: grid;
  gap: 4px;
  padding: 12px;
  border-radius: 10px;
  background: #fafafa;
  border: 1px solid var(--line);
}

.mini-stats span {
  color: var(--muted);
  font-size: 11px;
}

.mini-stats strong {
  font-size: 20px;
}

.green {
  color: #059669;
}

.orange {
  color: #d97706;
}

.tag-row :deep(.el-tag) {
  border: 0;
  background: #f4f4f5;
  color: #3f3f46;
}

.tag-row :deep(.el-tag--success) {
  background: #ecfdf5;
  color: #047857;
}

.tag-row :deep(.el-tag--warning) {
  background: #fffbeb;
  color: #b45309;
}

.tag-row :deep(.el-tag--info) {
  background: #f4f4f5;
  color: #52525b;
}

.skill-section {
  padding: 12px 0;
  border-top: 1px solid var(--line);
}

.skill-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  font-size: 13px;
  font-weight: 500;
}

.dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
}

.green-dot {
  background: #16a34a;
}

.orange-dot {
  background: #d97706;
}

.gray-dot {
  background: #94a3b8;
}

.small {
  margin: 0;
  font-size: 12px;
}

.history-card {
  margin-top: 18px;
}

.history-list {
  display: grid;
  gap: 2px;
}

.history-item {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 64px auto;
  align-items: center;
  gap: 16px;
  padding: 13px 10px;
  margin: 0 -10px;
  border-top: 1px solid var(--line);
  border-radius: 8px;
  transition: background 0.16s ease;
}

.history-item:hover {
  background: #fafafa;
}

.history-main {
  display: grid;
  gap: 3px;
}

.history-main strong {
  font-size: 13px;
}

.history-main span {
  color: var(--muted);
  font-size: 11px;
}

.history-score {
  font-size: 18px;
  font-weight: 700;
  text-align: right;
}

.history-skills {
  display: flex;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 6px;
}

@media (max-width: 980px) {
  .match-layout {
    grid-template-columns: 1fr;
  }

  .result-card {
    min-height: auto;
  }

  .empty-state {
    min-height: 260px;
  }

  .history-item {
    grid-template-columns: 1fr 56px;
  }

  .history-skills {
    display: none;
  }
}

@media (max-width: 640px) {
  .editor-foot {
    align-items: stretch;
    flex-direction: column;
  }

  .result-hero {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
