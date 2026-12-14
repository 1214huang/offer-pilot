<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createApply, deleteApply, listApply, updateApply } from '../api/apply'

const route = useRoute()

// 投递状态：数字和后端保持一致
const statusOptions = [
  { value: 0, label: '已投递', tag: 'info' },
  { value: 1, label: '笔试', tag: 'warning' },
  { value: 2, label: '面试', tag: 'primary' },
  { value: 3, label: 'Offer', tag: 'success' },
  { value: 4, label: '已拒绝', tag: 'danger' }
]

// 默认投递日期用今天
const today = new Date().toISOString().slice(0, 10)

const formRef = ref()
const editFormRef = ref()
const loading = ref(false)
const submitting = ref(false)
const savingEdit = ref(false)
const rows = ref([])
const editDialog = ref(false)
const editId = ref(null)
const fromJd = ref(false)

// 列表筛选条件
const filters = reactive({
  keyword: '',
  status: null
})

// 新增表单；jdId 用于记录“这条投递来自哪次 JD 匹配”
const form = reactive({
  jdId: null,
  company: '',
  position: '',
  status: 0,
  appliedAt: today,
  note: ''
})

// 编辑弹窗表单
const editForm = reactive({
  jdId: null,
  company: '',
  position: '',
  status: 0,
  appliedAt: today,
  note: ''
})

// 新增和编辑共用校验规则
const rules = {
  company: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
  position: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  appliedAt: [{ required: true, message: '请选择投递日期', trigger: 'change' }]
}

// 加载列表：状态和关键词都交给后端筛选
async function load() {
  loading.value = true
  try {
    rows.value = await listApply(filters.status, filters.keyword.trim())
  } finally {
    loading.value = false
  }
}

// 清空新增表单
function resetForm() {
  form.jdId = null
  form.company = ''
  form.position = ''
  form.status = 0
  form.appliedAt = today
  form.note = ''
  fromJd.value = false
}

// 新增：校验表单 → 调后端 → 清空表单 → 刷新列表
async function add() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await createApply({
      jdId: form.jdId,
      company: form.company.trim(),
      position: form.position.trim(),
      status: form.status,
      appliedAt: form.appliedAt,
      note: form.note.trim()
    })
    ElMessage.success('投递记录已添加')
    resetForm()
    await load()
  } finally {
    submitting.value = false
  }
}

// 打开编辑弹窗，把当前行复制到 editForm
function openEdit(row) {
  editId.value = row.id
  editForm.jdId = row.jdId || null
  editForm.company = row.company
  editForm.position = row.position
  editForm.status = row.status
  editForm.appliedAt = row.appliedAt
  editForm.note = row.note || ''
  editDialog.value = true
}

// 保存整条投递记录
async function saveEdit() {
  const valid = await editFormRef.value.validate().catch(() => false)
  if (!valid) return

  savingEdit.value = true
  try {
    await updateApply(editId.value, {
      jdId: editForm.jdId,
      company: editForm.company.trim(),
      position: editForm.position.trim(),
      status: editForm.status,
      appliedAt: editForm.appliedAt,
      note: editForm.note.trim()
    })
    ElMessage.success('投递记录已更新')
    editDialog.value = false
    await load()
  } finally {
    savingEdit.value = false
  }
}

// 表格里直接改状态，改完调更新接口
async function changeStatus(row) {
  try {
    await updateApply(row.id, {
      jdId: row.jdId || null,
      company: row.company,
      position: row.position,
      status: row.status,
      appliedAt: row.appliedAt,
      note: row.note || ''
    })
    ElMessage.success('状态已更新')
    await load()
  } catch {
    await load()
  }
}

// 删除：先弹确认框，确认后再调删除接口
async function remove(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除「${row.company} · ${row.position}」这条记录吗？`,
      '删除投递记录',
      { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' }
    )
  } catch {
    return
  }

  await deleteApply(row.id)
  ElMessage.success('已删除')
  await load()
}

// 清空筛选并重新查询
function resetFilters() {
  filters.keyword = ''
  filters.status = null
  load()
}

// 从 JD 匹配页跳过来时，自动带入岗位和 jdId
function applyQueryPrefill() {
  const jdId = Number(route.query.jdId)
  if (Number.isFinite(jdId) && jdId > 0) {
    form.jdId = jdId
    form.position = String(route.query.position || '')
    fromJd.value = true
  }
}

// 页面打开时先处理带入参数，再加载列表
onMounted(async () => {
  applyQueryPrefill()
  await load()
})
</script>

<template>
  <div class="page">
    <div class="page-header">
      <div>
        <span class="page-kicker">Workspace / 投递记录</span>
        <h1 class="page-title">投递记录</h1>
        <p class="page-sub">把每一次投递记下来，别让机会停在聊天记录里。</p>
      </div>
      <el-button plain @click="load">刷新列表</el-button>
    </div>

    <el-alert
      v-if="fromJd"
      class="from-jd"
      type="info"
      :closable="false"
      show-icon
      title="已从 JD 匹配带入岗位，补充公司名称后保存即可。"
    />

    <!-- 新增投递表单 -->
    <section class="card form-card">
      <div class="section-head">
        <h2>新增投递</h2>
        <span>状态可以随时改</span>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="公司" prop="company">
            <el-input v-model="form.company" size="large" placeholder="例如：字节跳动" />
          </el-form-item>

          <el-form-item label="岗位" prop="position">
            <el-input v-model="form.position" size="large" placeholder="例如：Java 后端实习" />
          </el-form-item>

          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" size="large" style="width: 100%">
              <el-option
                v-for="item in statusOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="投递日期" prop="appliedAt">
            <el-date-picker
              v-model="form.appliedAt"
              type="date"
              size="large"
              value-format="YYYY-MM-DD"
              placeholder="选择日期"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item class="note-field" label="备注">
            <el-input v-model="form.note" size="large" placeholder="例如：官网投递 / 内推 / 一面" />
          </el-form-item>

          <div class="form-action">
            <el-button type="primary" size="large" :loading="submitting" @click="add">
              添加记录
            </el-button>
          </div>
        </div>
      </el-form>
    </section>

    <!-- 投递列表表格 -->
    <section class="card table-card">
      <div class="section-head">
        <h2>我的投递</h2>
        <span class="count-pill">{{ rows.length }} 条</span>
      </div>

      <div class="filter-bar">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索公司 / 岗位 / 备注"
          clearable
          style="max-width: 260px"
          @keyup.enter="load"
          @clear="load"
        />
        <el-select
          v-model="filters.status"
          placeholder="全部状态"
          clearable
          style="width: 140px"
          @change="load"
        >
          <el-option
            v-for="item in statusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <el-button @click="load">搜索</el-button>
        <el-button plain @click="resetFilters">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" empty-text="还没有投递记录，先添加一条">
        <el-table-column prop="company" label="公司" min-width="130" />
        <el-table-column prop="position" label="岗位" min-width="170" />
        <el-table-column label="状态" width="130">
          <template #default="{ row }">
            <el-select v-model="row.status" size="small" @change="changeStatus(row)">
              <el-option
                v-for="item in statusOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column prop="appliedAt" label="投递日期" width="120" />
        <el-table-column prop="note" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <!-- 编辑整条投递记录 -->
    <el-dialog v-model="editDialog" title="编辑投递" width="90%" style="max-width: 520px">
      <el-form ref="editFormRef" :model="editForm" :rules="rules" label-position="top">
        <div class="edit-grid">
          <el-form-item label="公司" prop="company">
            <el-input v-model="editForm.company" size="large" />
          </el-form-item>
          <el-form-item label="岗位" prop="position">
            <el-input v-model="editForm.position" size="large" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="editForm.status" size="large" style="width: 100%">
              <el-option
                v-for="item in statusOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="投递日期" prop="appliedAt">
            <el-date-picker
              v-model="editForm.appliedAt"
              type="date"
              size="large"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item class="edit-note" label="备注">
            <el-input v-model="editForm.note" type="textarea" :rows="3" resize="none" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="editDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingEdit" @click="saveEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.section-head {
  display: flex;
  align-items: center;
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

.count-pill {
  padding: 3px 9px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: #fafafa;
  color: #52525b !important;
  font-size: 11px !important;
}

.from-jd {
  margin-bottom: 14px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr 140px 150px;
  gap: 0 14px;
}

.note-field {
  grid-column: 1 / 4;
}

.form-action {
  display: flex;
  align-items: flex-end;
  padding-bottom: 18px;
}

.form-action .el-button {
  width: 100%;
}

.table-card {
  margin-top: 16px;
}

.filter-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 9px;
  margin-bottom: 14px;
  padding: 10px 12px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: #fafafa;
}

:deep(.el-table .el-select) {
  width: 100%;
}

.edit-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 14px;
}

.edit-note {
  grid-column: 1 / -1;
}

@media (max-width: 1000px) {
  .form-grid {
    grid-template-columns: 1fr 1fr;
  }

  .note-field {
    grid-column: 1 / -1;
  }

  .form-action {
    grid-column: 1 / -1;
  }
}

@media (max-width: 640px) {
  .form-grid,
  .edit-grid {
    grid-template-columns: 1fr;
  }

  .note-field,
  .form-action,
  .edit-note {
    grid-column: auto;
  }
}
</style>
