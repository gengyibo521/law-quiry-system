<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { getLawyerDetail, updateLawyer } from '@/api/lawyer'
import { ElMessage } from 'element-plus'
import defaultAvatar from '@/assets/placeholder-avatar.svg'
import { useUserStore } from '@/stores/user' // 在文件顶部添加导入
const lawyerForm = reactive({
  lawyerName: '',
  avatarUrl: '',
  lawyerIdCard: '',
  lawFirm: '',
  area: '',
  practiceYear: 0,
  expertise: '',
  introduction: '',
  contactInfo: '',
  rating: 0.0,
  reviewCount: 0,
})

const loading = ref(false)
const submitLoading = ref(false)
const userStore = useUserStore() // 获取 userStore
const lawyerId = computed(() => userStore.lawyerId) // 从 store 中动态获取 lawyerId
const fetchLawyerInfo = async () => {
  loading.value = true
  try {
    const res = await getLawyerDetail(lawyerId.value)
    Object.assign(lawyerForm, res.data)
  } catch (error) {
    console.error('获取律师信息失败:', error)
    ElMessage.error('加载律师信息失败')
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  submitLoading.value = true
  try {
    await updateLawyer(lawyerId.value, lawyerForm)
    ElMessage.success('修改成功')
    fetchLawyerInfo()
  } catch (error) {
    console.error('修改律师信息失败:', error)
    ElMessage.error('修改失败，请重试')
  } finally {
    submitLoading.value = false
  }
}

const handleReset = () => {
  fetchLawyerInfo()
}

const expertiseTags = computed(() => {
  if (!lawyerForm.expertise) return []
  return lawyerForm.expertise.split(',')
})

const getAvatarUrl = (url) => {
  if (!url) return defaultAvatar
  if (url.startsWith('@/assets/')) {
    const fileName = url.replace('@/assets/', '')
    try {
      return new URL(`@/assets/${fileName}`, import.meta.url).href
    } catch {
      return defaultAvatar
    }
  }
  return url
}

onMounted(() => {
  fetchLawyerInfo()
})
</script>

<template>
  <div class="edit-info">
    <h2>修改信息</h2>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else class="form-content">
      <el-form :model="lawyerForm" label-width="120px" class="lawyer-form">
        <el-form-item label="律师姓名">
          <el-input v-model="lawyerForm.lawyerName" placeholder="请输入律师姓名" />
        </el-form-item>

        <el-form-item label="身份证号">
          <el-input v-model="lawyerForm.lawyerIdCard" placeholder="请输入身份证号" maxlength="18" />
        </el-form-item>

        <el-form-item label="头像链接">
          <!-- <el-input v-model="lawyerForm.avatarUrl" placeholder="请输入头像 URL" /> -->
          <div v-if="lawyerForm.avatarUrl" class="avatar-preview">
            <img :src="getAvatarUrl(lawyerForm.avatarUrl)" alt="头像预览" class="preview-img" />
          </div>
        </el-form-item>

        <el-form-item label="所属律所">
          <el-input v-model="lawyerForm.lawFirm" placeholder="请输入律所名称" />
        </el-form-item>

        <el-form-item label="所在地区">
          <el-input v-model="lawyerForm.area" placeholder="请输入地区，如：北京市朝阳区" />
        </el-form-item>

        <el-form-item label="执业年限">
          <el-input-number
            v-model="lawyerForm.practiceYear"
            :min="0"
            :max="50"
            placeholder="请输入执业年限"
          />
        </el-form-item>

        <el-form-item label="擅长领域">
          <el-input
            v-model="lawyerForm.expertise"
            placeholder="多个领域用英文逗号分隔，如：婚姻家庭，遗产继承"
          />
          <div v-if="expertiseTags.length > 0" class="current-tags">
            <span v-for="(tag, index) in expertiseTags" :key="index" class="tag">
              {{ tag }}
            </span>
          </div>
          <div class="tips">提示：多个擅长领域请用英文逗号分隔</div>
        </el-form-item>

        <el-form-item label="个人简介">
          <el-input
            v-model="lawyerForm.introduction"
            type="textarea"
            :rows="5"
            placeholder="请输入个人简介"
          />
        </el-form-item>

        <el-form-item label="联系方式">
          <el-input v-model="lawyerForm.contactInfo" placeholder="请输入手机号或邮箱" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
            保存修改
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.edit-info {
  padding: 20px;
}

h2 {
  margin-bottom: 20px;
  color: #333;
  font-size: 24px;
}

.loading {
  text-align: center;
  padding: 40px;
  color: #999;
}

.form-content {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.lawyer-form {
  max-width: 800px;
}

.avatar-preview {
  margin-top: 10px;
}

.preview-img {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #e0e0e0;
}

.current-tags {
  margin-top: 8px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.current-tags .tag {
  background: #e6f7ff;
  color: #1890ff;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 14px;
}

.tips {
  margin-top: 5px;
  font-size: 12px;
  color: #999;
}

:deep(.el-form-item) {
  margin-bottom: 22px;
}

:deep(.el-input),
:deep(.el-textarea) {
  width: 100%;
}
</style>
