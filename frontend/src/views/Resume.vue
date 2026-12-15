<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  deleteResumeHistory,
  getResumeHistory,
  getResumeHistoryDetail,
  optimizeResume
} from '../api/resume'

const loading = ref(false)
const historyLoading = ref(false)
const result = ref(null)
const history = ref([])
const currentDelta = ref(null)

const form = reactive({
  targetTitle: '',
  resumeText: '',
  jobDescription: '',
  jobRequirements: ''
})

// 演示数据：有结构、有数字，诊断结果更容易看懂
const sampleResume = `张三
邮箱：zhangsan@example.com 电话：13800138000 GitHub：github.com/zhangsan
教育：某大学 计算机科学与技术 本科 2023-2027
技能：Java、Spring Boot、MySQL、Redis、Git、Linux、Docker
项目：校园二手交易平台
- 负责商品、订单、用户模块的后端接口开发，使用 Spring Boot + MySQL。
- 通过 Redis 缓存热点商品，接口平均响应从 180ms 降到 45ms。
- 用 Docker 部署到云服务器，支撑 200+ 学生使用。
实习：某公司 后端开发实习生
- 参与订单服务重构，拆分 3 个核心接口，减少重复代码 40%。`

const sampleJd = `负责后端服务开发，参与订单和商品模块，团队使用 Spring Boot + MySQL。`

const sampleRequirements = `硬性要求：熟悉 Java、Spring Boot、MySQL、Redis；了解 Kafka、Docker、微服务；有高并发经验。
加分项：有线上项目部署经验，写过接口文档。`

// 分数变化文案：历史列表和当前结果共用
const deltaText = computed(() => {
  if (currentDelta.value === null) return ''
  if (currentDelta.value > 0) return `比上一次 +${currentDelta.value} 分`
  if (currentDelta.value < 0) return `比上一次 ${currentDelta.value} 分`
  return '本次为首次诊断'
})

// 根据分数换颜色：80 以上绿，60 以上橙，否则红
function scoreColor(score) {
  if (score >= 80) return '#059669'
  if (score >= 60) return '#d97706'
  return '#dc2626'
}

// 点“填入示例”时把简历、岗位描述和招聘要求放进表单
function fillSample() {
  form.targetTitle = 'Java 后端开发实习生'
  form.resumeText = sampleResume
  form.jobDescription = sampleJd
  form.jobRequirements = sampleRequirements
}

// 诊断：校验必填项 → 调后端 → 展示结果
async function optimize() {
  if (!form.resumeText.trim()) {
    ElMessage.warning('先把简历内容粘贴进来')
    return
  }

  loading.value = true
  try {
    result.value = await optimizeResume({
      resumeText: form.resumeText.trim(),
      targetTitle: form.targetTitle.trim(),
      jobDescription: form.jobDescription.trim(),
      jobRequirements: form.jobRequirements.trim()
    })
    await loadHistory()
    if (history.value.length) {
      currentDelta.value = history.value[0].scoreDelta
    }
    ElMessage.success('诊断完成，已存入历史')
  } finally {
    loading.value = false
  }
}

// 复制总结 + 建议，方便直接粘到文档里改
async function copySuggestions() {
  if (!result.value) return
  const text = [
    `简历得分：${result.value.score}`,
    '',
    '优化建议：',
    ...result.value.suggestions.map((item, index) => `${index + 1}. ${item}`),
    '',
    '个人总结草稿：',
    result.value.optimizedSummary
  ].join('\n')

  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('已复制诊断结果')
  } catch {
    ElMessage.warning('浏览器不允许复制，请手动选中文本')
  }
}

// 拉取诊断历史
async function loadHistory() {
  historyLoading.value = true
  try {
    history.value = await getResumeHistory()
  } finally {
    historyLoading.value = false
  }
}

// 回看某次诊断，同时带上当时与上一次的分数变化
async function viewHistory(item) {
  historyLoading.value = true
  try {
    result.value = await getResumeHistoryDetail(item.id)
    currentDelta.value = item.scoreDelta
    ElMessage.success(`已载入 ${formatTime(item.createdAt)} 的诊断`)
  } finally {
    historyLoading.value = false
  }
}

// 删除一条诊断历史
async function removeHistory(item) {
  try {
    await ElMessageBox.confirm('删除这条诊断记录？删除后无法恢复。', '提示', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  await deleteResumeHistory(item.id)
  await loadHistory()
  ElMessage.success('已删除')
}

// 导出当前诊断报告为 txt
function exportReport() {
  if (!result.value) return
  const r = result.value
  const lines = [
    'OfferPilot 简历诊断报告',
    `生成时间：${new Date().toLocaleString('zh-CN')}`,
    '',
    `简历得分：${r.score}`,
    `简历字数：${r.charCount}`,
    '',
    '岗位关键词：',
    `已命中：${r.matchedSkills.join('、') || '无'}`,
    `待补齐：${r.missingSkills.join('、') || '无'}`,
    '',
    '检查项：',
    ...r.checks.map((item) => `${item.passed ? '✓' : '!'} ${item.label}：${item.detail}`),
    '',
    '个人总结草稿：',
    r.optimizedSummary,
    '',
    '优化建议：',
    ...r.suggestions.map((item, index) => `${index + 1}. ${item}`),
    '',
    '说明：本报告基于规则诊断，不替用户编造经历。'
  ]
  const blob = new Blob([lines.join('\n')], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `简历诊断报告_${new Date().toISOString().slice(0, 10)}.txt`
  link.click()
  URL.revokeObjectURL(url)
  ElMessage.success('报告已导出')
}

// 历史列表时间格式
function formatTime(value) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value)
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(loadHistory)
</script>

<template>
  <div class="page">
    <div class="page-header">
      <div>
        <span class="page-kicker">Workspace / 简历优化</span>
        <h1 class="page-title">简历优化</h1>
        <p class="page-sub">粘贴简历和目标岗位，先诊断，再改。</p>
      </div>
      <div class="header-actions">
        <el-button plain @click="fillSample">填入示例</el-button>
        <el-button plain :disabled="!result" @click="exportReport">导出报告</el-button>
      </div>
    </div>

    <div class="resume-layout">
      <!-- 左侧：简历 + 招聘要求 -->
      <section class="card input-card">
        <div class="section-head">
          <h2>简历与招聘要求</h2>
          <span>诊断结果自动存档，方便回看</span>
        </div>

        <el-form label-position="top">
          <el-form-item label="目标岗位">
            <el-input
              v-model="form.targetTitle"
              size="large"
              placeholder="例如：Java 后端开发实习生"
            />
          </el-form-item>

          <el-form-item label="招聘要求（建议填写）">
            <el-input
              v-model="form.jobRequirements"
              type="textarea"
              :rows="5"
              resize="none"
              placeholder="把岗位的硬性要求、加分项粘进来，诊断会按它拆解"
            />
          </el-form-item>

          <el-form-item label="简历正文">
            <el-input
              v-model="form.resumeText"
              type="textarea"
              :rows="11"
              resize="none"
              placeholder="把简历正文整段粘贴到这里：教育、技能、项目、实习经历..."
            />
          </el-form-item>

          <el-form-item label="岗位描述（可选）">
            <el-input
              v-model="form.jobDescription"
              type="textarea"
              :rows="3"
              resize="none"
              placeholder="公司、团队或业务背景，可选"
            />
          </el-form-item>
        </el-form>

        <div class="form-foot">
          <span class="muted small">只按你真实写过的内容诊断，不替你编经历。</span>
          <el-button type="primary" size="large" :loading="loading" @click="optimize">
            开始诊断
          </el-button>
        </div>
      </section>

      <!-- 右侧：诊断结果 -->
      <section class="card result-card">
        <div class="section-head">
          <h2>诊断结果</h2>
          <span v-if="result">{{ result.charCount }} 字</span>
        </div>

        <transition name="result" mode="out-in">
          <div v-if="!result" key="empty" class="empty-state">
            <div class="empty-score">?</div>
            <strong>还没有诊断结果</strong>
            <p>把简历和招聘要求填进来，右侧会按硬性项和加分项拆解。</p>
          </div>

          <div v-else key="result" class="result-content">
          <div class="score-row">
            <div class="score-ring" :style="{ '--score': result.score, '--ring': scoreColor(result.score) }">
              <div class="score-inner">
                <strong>{{ result.score }}</strong>
                <span>简历得分</span>
              </div>
            </div>
            <div class="score-copy">
              <span class="eyebrow">Resume check</span>
              <strong v-if="result.jobSkills.length">
                {{ result.matchedSkills.length }} / {{ result.jobSkills.length }} 个招聘要求关键词命中
              </strong>
              <strong v-else>未填招聘要求</strong>
              <p>{{ result.checks.filter((item) => item.passed).length }} / {{ result.checks.length }} 项检查通过</p>
              <p v-if="deltaText" class="score-delta" :class="{ up: currentDelta > 0, down: currentDelta < 0 }">
                {{ deltaText }}
              </p>
            </div>
          </div>

          <div class="check-list">
            <div
              v-for="check in result.checks"
              :key="check.label"
              class="check-item"
              :class="{ failed: !check.passed }"
            >
              <span class="check-icon">{{ check.passed ? '✓' : '!' }}</span>
              <div>
                <strong>{{ check.label }}</strong>
                <span>{{ check.detail }}</span>
              </div>
            </div>
          </div>

          <div v-if="result.coreSkills?.length || result.bonusSkills?.length" class="requirement-box">
            <div v-if="result.coreSkills?.length" class="req-row">
              <span class="req-label">硬性要求</span>
              <div class="tag-row">
                <el-tag v-for="skill in result.coreSkills" :key="skill" effect="plain">{{ skill }}</el-tag>
              </div>
            </div>
            <div v-if="result.bonusSkills?.length" class="req-row">
              <span class="req-label">加分项</span>
              <div class="tag-row">
                <el-tag v-for="skill in result.bonusSkills" :key="skill" type="info" effect="plain">
                  {{ skill }}
                </el-tag>
              </div>
            </div>
          </div>

          <div v-if="result.jobSkills.length" class="tag-section">
            <div class="tag-title">招聘要求里还缺</div>
            <div v-if="result.missingSkills.length" class="tag-row">
              <el-tag v-for="skill in result.missingSkills" :key="skill" type="warning" effect="light">
                {{ skill }}
              </el-tag>
            </div>
            <p v-else class="muted small">招聘要求关键词覆盖不错，没有明显缺口。</p>
          </div>
          <p v-else class="muted small no-jd-tip">填上招聘要求后，才会显示缺失关键词。</p>

          <div class="summary-box">
            <div class="summary-head">
              <span>个人总结草稿</span>
              <div class="summary-actions">
                <el-button link type="primary" @click="copySuggestions">复制全部</el-button>
                <el-button link type="primary" @click="exportReport">导出报告</el-button>
              </div>
            </div>
            <p>{{ result.optimizedSummary }}</p>
            <p class="honesty-note">只写简历里真实做过的；没做过的先补项目，不要把“了解”写成“精通”。</p>
          </div>

          <div class="suggestion-section">
            <div class="tag-title">优先改这几处</div>
            <ul class="suggestion-list">
              <li v-for="item in result.suggestions" :key="item">{{ item }}</li>
            </ul>
          </div>
          </div>
        </transition>
      </section>
    </div>

    <!-- 诊断历史：每次诊断自动存档，支持回看、对比和删除 -->
    <section v-loading="historyLoading" class="card history-card">
      <div class="section-head">
        <h2>诊断历史</h2>
        <span>每次诊断自动存档 · 共 {{ history.length }} 次</span>
      </div>

      <div v-if="!history.length" class="empty-history">
        还没有历史记录，完成一次诊断后会自动出现在这里。
      </div>
      <transition-group name="row" tag="div" class="history-list">
        <div v-for="item in history" :key="item.id" class="history-row">
          <div class="history-score" :style="{ '--ring': scoreColor(item.score) }">
            {{ item.score }}
          </div>
          <div class="history-main">
            <strong>{{ item.targetTitle }}</strong>
            <span>{{ formatTime(item.createdAt) }} · 命中 {{ item.matchedCount }} / 缺 {{ item.missingCount }}</span>
          </div>
          <span
            class="history-delta"
            :class="{ up: item.scoreDelta > 0, down: item.scoreDelta < 0 }"
          >
            {{ item.scoreDelta > 0 ? `+${item.scoreDelta}` : item.scoreDelta === 0 ? '首次' : item.scoreDelta }}
          </span>
          <div class="history-actions">
            <el-button link type="primary" @click="viewHistory(item)">回看</el-button>
            <el-button link type="danger" @click="removeHistory(item)">删除</el-button>
          </div>
        </div>
      </transition-group>
    </section>
  </div>
</template>

<style scoped>
.resume-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, 0.95fr);
  gap: 18px;
  align-items: start;
}

.header-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.summary-actions {
  display: flex;
  gap: 14px;
}

.score-copy .score-delta {
  margin: 4px 0 0;
  font-size: 11px;
  color: var(--muted);
}

.history-card {
  margin-top: 18px;
}

.empty-history {
  padding: 30px 8px;
  color: var(--muted);
  font-size: 12px;
  text-align: center;
}

.history-list {
  display: grid;
  gap: 2px;
}

.history-row {
  display: grid;
  grid-template-columns: 44px minmax(0, 1fr) 64px 112px;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-top: 1px solid var(--line);
}

.history-row:first-child {
  border-top: 0;
}

.history-score {
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  border: 2px solid var(--ring);
  border-radius: 50%;
  font-size: 14px;
  font-weight: 700;
}

.history-main {
  display: grid;
  gap: 4px;
  min-width: 0;
}

.history-main strong {
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.history-main span {
  color: var(--muted);
  font-size: 11px;
}

.history-delta {
  text-align: center;
  font-size: 12px;
  font-weight: 600;
  color: var(--muted);
}

.history-delta.up,
.score-delta.up {
  color: #059669;
}

.history-delta.down,
.score-delta.down {
  color: #dc2626;
}

.history-actions {
  display: flex;
  justify-content: flex-end;
  gap: 4px;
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

.form-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 4px;
}

.small {
  margin: 0;
  font-size: 12px;
  line-height: 1.5;
}

.result-card {
  position: sticky;
  top: 20px;
  min-height: 560px;
}

.empty-state {
  min-height: 480px;
  display: grid;
  place-items: center;
  align-content: center;
  gap: 8px;
  text-align: center;
  color: var(--muted);
}

.empty-score {
  width: 92px;
  height: 92px;
  margin-bottom: 8px;
  border: 1px dashed #d4d4d8;
  border-radius: 50%;
  display: grid;
  place-items: center;
  color: #a1a1aa;
  font-size: 26px;
  font-weight: 600;
}

.empty-state strong {
  color: var(--ink);
  font-size: 15px;
}

.empty-state p {
  margin: 0;
  max-width: 280px;
  font-size: 12px;
  line-height: 1.6;
}

.score-row {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 4px 0 18px;
  border-bottom: 1px solid var(--line);
}

.score-ring {
  width: 116px;
  height: 116px;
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
  font-size: 30px;
  line-height: 1;
  letter-spacing: -0.055em;
}

.score-inner span {
  margin-top: 4px;
  color: var(--muted);
  font-size: 10px;
}

.score-copy {
  display: grid;
  gap: 5px;
}

.eyebrow {
  color: #a1a1aa;
  font-size: 10px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.score-copy strong {
  font-size: 16px;
  font-weight: 600;
  letter-spacing: -0.02em;
}

.score-copy p {
  margin: 0;
  color: var(--muted);
  font-size: 11.5px;
}

.check-list {
  display: grid;
  gap: 0;
  margin-top: 4px;
}

.check-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px 0;
  border-top: 1px solid var(--line);
}

.check-item:first-child {
  border-top: 0;
}

.check-icon {
  width: 19px;
  height: 19px;
  flex: 0 0 auto;
  border-radius: 50%;
  display: grid;
  place-items: center;
  margin-top: 1px;
  background: #ecfdf5;
  border: 1px solid #a7f3d0;
  color: #047857;
  font-size: 11px;
  font-weight: 700;
}

.check-item.failed .check-icon {
  background: #fffbeb;
  border-color: #fde68a;
  color: #b45309;
}

.check-item div {
  display: grid;
  gap: 2px;
}

.check-item strong {
  font-size: 12.5px;
  font-weight: 600;
}

.check-item span:not(.check-icon) {
  color: var(--muted);
  font-size: 11.5px;
  line-height: 1.5;
}

.tag-section {
  margin-top: 18px;
}

.requirement-box {
  margin-top: 16px;
  padding: 12px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: #fff;
  display: grid;
  gap: 10px;
}

.req-row {
  display: grid;
  grid-template-columns: 58px 1fr;
  align-items: start;
  gap: 10px;
}

.req-label {
  padding-top: 2px;
  color: var(--muted);
  font-size: 11px;
  font-weight: 500;
}

.req-row .tag-row :deep(.el-tag) {
  border: 1px solid var(--line);
  background: #fafafa;
  color: #3f3f46;
}

.req-row .tag-row :deep(.el-tag--info) {
  background: #f4f4f5;
  color: #71717a;
}

.no-jd-tip {
  margin-top: 16px;
  padding: 10px 12px;
  border: 1px dashed var(--line);
  border-radius: 9px;
  background: #fafafa;
}

.tag-title {
  margin-bottom: 8px;
  font-size: 12.5px;
  font-weight: 600;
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

.summary-box {
  margin-top: 18px;
  padding: 14px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: #fafafa;
}

.summary-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  font-size: 12.5px;
  font-weight: 600;
}

.summary-box p {
  margin: 8px 0 0;
  color: #52525b;
  font-size: 12.5px;
  line-height: 1.7;
}

.honesty-note {
  color: #a1a1aa !important;
  font-size: 11.5px !important;
  line-height: 1.6 !important;
}

.suggestion-section {
  margin-top: 18px;
}

.suggestion-list {
  margin: 0;
  padding: 0;
  list-style: none;
  display: grid;
  gap: 8px;
}

.suggestion-list li {
  position: relative;
  padding-left: 15px;
  color: #52525b;
  font-size: 12.5px;
  line-height: 1.6;
}

.suggestion-list li::before {
  content: "";
  position: absolute;
  left: 0;
  top: 7px;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #18181b;
}

@media (max-width: 980px) {
  .resume-layout {
    grid-template-columns: 1fr;
  }

  .result-card {
    position: static;
    min-height: auto;
  }

  .empty-state {
    min-height: 260px;
  }

  .history-row {
    grid-template-columns: 44px minmax(0, 1fr) 64px;
  }

  .history-actions {
    grid-column: 2 / -1;
  }
}

@media (max-width: 640px) {
  .form-foot {
    align-items: stretch;
    flex-direction: column;
  }

  .form-foot .el-button {
    width: 100%;
  }

  .score-row {
    align-items: flex-start;
    flex-direction: column;
  }

  .req-row {
    grid-template-columns: 1fr;
    gap: 6px;
  }
}
</style>
