<template>
  <div class="area-config-page">
    <div class="page-header">
      <div class="header-left">
        <el-icon :size="18"><Setting /></el-icon>
        <span class="page-title">区域报警阈值配置</span>
      </div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增配置</el-button>
    </div>

    <el-table :data="configList" stripe border style="width: 100%" v-loading="loading">
      <el-table-column prop="areaName" label="区域名称" width="160" />
      <el-table-column prop="tempThreshold" label="温度上限 (℃)" width="160" align="center">
        <template #default="{ row }">
          <span :class="{ 'threshold-alert': true, 'threshold-set': row.tempThreshold != null }">
            {{ row.tempThreshold != null ? row.tempThreshold + '℃' : '未设置' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="humidityThreshold" label="湿度上限 (%)" width="160" align="center">
        <template #default="{ row }">
          <span :class="{ 'threshold-alert': true, 'threshold-set': row.humidityThreshold != null }">
            {{ row.humidityThreshold != null ? row.humidityThreshold + '%' : '未设置' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="dutyPerson" label="值班人员" width="120" />
      <el-table-column prop="dutyEmail" label="值班邮箱" min-width="200" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" link @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确认删除该配置？" @confirm="handleDelete(row.areaName)">
            <template #reference>
              <el-button size="small" type="danger" link>删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑区域配置' : '新增区域配置'" width="500px" destroy-on-close>
      <el-form :model="formData" label-width="100px" :rules="formRules" ref="formRef">
        <el-form-item label="区域名称" prop="areaName">
          <el-select v-if="!isEdit" v-model="formData.areaName" placeholder="选择区域" style="width: 100%">
            <el-option v-for="a in availableAreas" :key="a" :label="a" :value="a" />
          </el-select>
          <el-input v-else :model-value="formData.areaName" disabled />
        </el-form-item>
        <el-form-item label="温度上限" prop="tempThreshold">
          <el-input-number v-model="formData.tempThreshold" :min="-40" :max="85" :step="0.5" :precision="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="湿度上限" prop="humidityThreshold">
          <el-input-number v-model="formData.humidityThreshold" :min="0" :max="100" :step="1" :precision="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="值班人员" prop="dutyPerson">
          <el-input v-model="formData.dutyPerson" placeholder="请输入值班人员姓名" />
        </el-form-item>
        <el-form-item label="值班邮箱" prop="dutyEmail">
          <el-input v-model="formData.dutyEmail" placeholder="报警邮件将发送到此邮箱" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Setting, Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { fetchAreaConfigs, saveAreaConfig, deleteAreaConfig } from '../api/monitor'

const AREA_NAMES = ['生产车间一', '生产车间二', '仓储区域', '组装车间', '检测区域', '包装区域']

const configList = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const formRef = ref(null)

const formData = ref({
  areaName: '',
  tempThreshold: 30,
  humidityThreshold: 70,
  dutyPerson: '',
  dutyEmail: ''
})

const formRules = {
  areaName: [{ required: true, message: '请选择区域', trigger: 'change' }],
  tempThreshold: [{ required: true, message: '请设置温度上限', trigger: 'blur' }],
  humidityThreshold: [{ required: true, message: '请设置湿度上限', trigger: 'blur' }],
  dutyEmail: [{ type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }]
}

const availableAreas = computed(() => {
  const configured = configList.value.map(c => c.areaName)
  return AREA_NAMES.filter(a => !configured.includes(a))
})

async function loadConfig() {
  loading.value = true
  try {
    const res = await fetchAreaConfigs()
    configList.value = res.data || []
  } catch (e) {
    console.error('加载配置失败:', e)
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  if (row) {
    isEdit.value = true
    formData.value = { ...row }
  } else {
    isEdit.value = false
    formData.value = {
      areaName: '',
      tempThreshold: 30,
      humidityThreshold: 70,
      dutyPerson: '',
      dutyEmail: ''
    }
  }
  dialogVisible.value = true
}

async function handleSave() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  saving.value = true
  try {
    await saveAreaConfig(formData.value)
    ElMessage.success(isEdit.value ? '配置已更新' : '配置已创建')
    dialogVisible.value = false
    await loadConfig()
  } catch (e) {
    ElMessage.error('保存失败: ' + (e.message || '未知错误'))
  } finally {
    saving.value = false
  }
}

async function handleDelete(areaName) {
  try {
    await deleteAreaConfig(areaName)
    ElMessage.success('配置已删除')
    await loadConfig()
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  loadConfig()
})
</script>

<style scoped>
.area-config-page {
  max-width: 1000px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  padding: 16px 20px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.page-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}

.threshold-alert {
  font-weight: 500;
}

.threshold-set {
  color: #f56c6c;
}
</style>
