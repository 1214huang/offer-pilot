<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createApply, deleteApply, listApply, updateApply } from '../api/apply'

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
const loading = ref(false)
const submitting = ref(false)
const rows = ref([])

// 新增表单
const form = reactive({
  company: '',
  position: '',
  status: 0,
  appliedAt: today,
  note: ''
})

// 表单校验规则
const rules = {
  company: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
  position: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  appliedAt: [{ required: true, message: '请选择投递日期', trigger: 'change' }]
}

// 加载当前用户的投递列表
async function load() {
  loading.value = true
  try {
    rows.value = await listApply()
  } finally {
    loading.value = false
  }
}

// 新增：校验表单 → 调后端 → 清空表单 → 刷新列表
async function add() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await createApply({
      company: form.company.trim(),
      position: form.position.trim(),
      status: form.status,
      appliedAt: form.appliedAt,
      note: form.note.trim()
    })
    ElMessage.success('投递记录已添加')
    form.company = ''
    form.position = ''
    form.status = 0
    form.appliedAt = today
    form.note = ''
    await load()
  } finally {
    submitting.value = false
  }
}

// 表格里直接改状态，改完调更新接口
async function changeStatus(row) {
  try {
    await updateApply(row.id, {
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

// 页面打开时加载列表
onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h1 class="page-title">投递记录</h1>
        <p class="page-sub">把每一次投递记下来，别让机会停在聊天记录里。</p>
      </div>
      <el-button plain @click="load">刷新列表</el-button>
    </div>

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
        <span>共 {{ rows.length }} 条</span>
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
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<style scoped>
.section-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 18px;
}

.section-head h2 {
  margin: 0;
  font-size: 16px;
  letter-spacing: -0.02em;
}

.section-head span {
  color: var(--muted);
  font-size: 12px;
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
  margin-top: 18px;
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
  .form-grid {
    grid-template-columns: 1fr;
  }

  .note-field,
  .form-action {
    grid-column: auto;
  }
}
</style>
