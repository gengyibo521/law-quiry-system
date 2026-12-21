<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import {
  getLawyerExperiences,
  addExperience,
  updateExperience,
  deleteExperience,
} from '@/api/lawyer'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user' // 在文件顶部添加导入
const experiences = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const userStore = useUserStore() // 获取 userStore
const lawyerId = computed(() => userStore.lawyerId) // 从 store 中动态获取 lawyerId

const experienceForm = reactive({
  id: null,
  lawyerId: useUserStore.lawyerId,
  startTime: '',
  endTime: '',
  experienceContent: '',
})

const fetchExperiences = async () => {
  loading.value = true
  try {
    const res = await getLawyerExperiences(lawyerId.value)
    experiences.value = res.data || []
  } catch (error) {
    console.error('获取经历列表失败:', error)
    ElMessage.error('加载经历失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  experienceForm.id = null
  experienceForm.lawyerId = lawyerId.value
  experienceForm.startTime = ''
  experienceForm.endTime = ''
  experienceForm.experienceContent = ''
  dialogVisible.value = true
}

const handleEdit = (item) => {
  isEdit.value = true
  experienceForm.id = item.id
  experienceForm.lawyerId = item.lawyerId
  experienceForm.startTime = item.startTime
  experienceForm.endTime = item.endTime || ''
  experienceForm.experienceContent = item.experienceContent
  dialogVisible.value = true
}

const handleDelete = async (item) => {
  try {
    await ElMessageBox.confirm('确定要删除这条经历吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })

    await deleteExperience(item.id)
    ElMessage.success('删除成功')
    fetchExperiences()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!experienceForm.startTime || !experienceForm.experienceContent) {
    ElMessage.warning('请填写开始时间和经历内容')
    return
  }

  try {
    if (isEdit.value) {
      await updateExperience(experienceForm.id, experienceForm)
      ElMessage.success('修改成功')
    } else {
      await addExperience(experienceForm)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchExperiences()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error(isEdit.value ? '修改失败' : '添加失败')
  }
}

onMounted(() => {
  fetchExperiences()
})
</script>

<template>
  <div class="experience-page">
    <h2>发布经验</h2>

    <div class="toolbar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        发布新经历
      </el-button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="experiences.length === 0" class="empty">
      <el-empty description="还没有经历，点击发布新经历" />
    </div>

    <div v-else class="experience-list">
      <div v-for="item in experiences" :key="item.id" class="experience-card">
        <div class="card-header">
          <div class="time-info">
            <span class="start-time">{{ item.startTime.replace(/-/g, '.') }}</span>
            <span class="separator">至</span>
            <span class="end-time">{{
              item.endTime ? item.endTime.replace(/-/g, '.') : '至今'
            }}</span>
          </div>
          <div class="actions">
            <el-button type="primary" size="small" @click="handleEdit(item)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(item)">删除</el-button>
          </div>
        </div>
        <div class="card-content">
          {{ item.experienceContent }}
        </div>
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="isEdit ? '编辑经历' : '发布新经历'" v-model="dialogVisible" width="600px">
      <el-form :model="experienceForm" label-width="100px">
        <el-form-item label="开始时间" required>
          <el-date-picker
            v-model="experienceForm.startTime"
            type="month"
            placeholder="选择开始月份"
            format="YYYY-MM"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="结束时间">
          <el-date-picker
            v-model="experienceForm.endTime"
            type="month"
            placeholder="选择结束月份"
            format="YYYY-MM"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
          <div class="tips">不填表示至今</div>
        </el-form-item>

        <el-form-item label="经历内容" required>
          <el-input
            v-model="experienceForm.experienceContent"
            type="textarea"
            :rows="6"
            placeholder="请输入详细经历内容，如：工作/学习经历、承办案件类型等"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.experience-page {
  padding: 20px;
}

h2 {
  margin-bottom: 20px;
  color: #333;
  font-size: 24px;
}

.toolbar {
  margin-bottom: 20px;
}

.loading {
  text-align: center;
  padding: 40px;
  color: #999;
}

.empty {
  padding: 40px;
  background: #fff;
  border-radius: 8px;
}

.experience-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.experience-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
}

.experience-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e8e8e8;
}

.time-info {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  color: #666;
}

.start-time {
  font-weight: bold;
  color: #1890ff;
}

.separator {
  color: #999;
}

.end-time {
  color: #52c41a;
}

.actions {
  display: flex;
  gap: 8px;
}

.card-content {
  line-height: 1.8;
  color: #333;
  white-space: pre-line;
}

.tips {
  margin-top: 5px;
  font-size: 12px;
  color: #999;
}

:deep(.el-dialog__body) {
  padding-top: 20px;
}

:deep(.el-form-item) {
  margin-bottom: 20px;
}
</style>
