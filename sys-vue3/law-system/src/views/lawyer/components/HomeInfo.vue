<script setup>
import { ref, computed, onMounted } from 'vue'
import { getLawyerDetail } from '@/api/lawyer'
// import defaultAvatar from '@/assets/placeholder-avatar.svg'
import { useUserStore } from '@/stores/user' // 在文件顶部添加导入
const lawyerInfo = ref({
  id: 0,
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
// const lawyerId = ref(6)

const userStore = useUserStore() // 获取 userStore
const lawyerId = computed(() => userStore.lawyerId) // 从 store 中动态获取 lawyerId
function formatAvatarUrl(url) {
  // 把 \\ 换成 /
  url = url.replace(/\\\\/g, '/')
  // 去掉最前面的 @
  // url = url.replace('@', '')
  console.log('url:', url)
  return url
}

const fetchLawyerInfo = async () => {
  loading.value = true
  try {
    const res = await getLawyerDetail(lawyerId.value)
    lawyerInfo.value = res.data
  } catch (error) {
    console.error('获取律师信息失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchLawyerInfo()
})

const expertiseList = computed(() => {
  if (!lawyerInfo.value.expertise) return []
  return lawyerInfo.value.expertise.split(',')
})
</script>

<template>
  <div class="home-info">
    <h2>主页信息</h2>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else class="info-content">
      <div class="avatar-section">
        <img :src="formatAvatarUrl(lawyerInfo.avatarUrl)" alt="律师头像" class="avatar" />
        <!-- <img :src="defaultAvatar" alt="律师头像" class="avatar" /> -->
        <!-- <img src="@\assets\placeholder-avatar.svg" alt="律师头像" class="avatar" /> -->
      </div>

      <div class="info-grid">
        <div class="info-item">
          <span class="label">律师姓名：</span>
          <span class="value">{{ lawyerInfo.lawyerName }}</span>
        </div>

        <div class="info-item">
          <span class="label">所属律所：</span>
          <span class="value">{{ lawyerInfo.lawFirm }}</span>
        </div>

        <div class="info-item">
          <span class="label">所在地区：</span>
          <span class="value">{{ lawyerInfo.area }}</span>
        </div>

        <div class="info-item">
          <span class="label">执业年限：</span>
          <span class="value">{{ lawyerInfo.practiceYear }}年</span>
        </div>

        <div class="info-item">
          <span class="label">擅长领域：</span>
          <div class="value expertise-tags">
            <span v-for="(item, index) in expertiseList" :key="index" class="tag">
              {{ item }}
            </span>
          </div>
        </div>

        <div class="info-item">
          <span class="label">律师评分：</span>
          <span class="value rating">
            {{ lawyerInfo.rating }}
            <span class="stars">★</span>
            <span class="count">({{ lawyerInfo.reviewCount }}条评价)</span>
          </span>
        </div>

        <div class="info-item">
          <span class="label">联系方式：</span>
          <span class="value">{{ lawyerInfo.contactInfo }}</span>
        </div>
      </div>

      <div class="info-item full-width">
        <span class="label">个人简介：</span>
        <div class="value introduction">{{ lawyerInfo.introduction }}</div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.home-info {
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

.info-content {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.avatar-section {
  text-align: center;
  margin-bottom: 30px;
}

.avatar {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #1890ff;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.info-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 15px;
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.label {
  font-weight: bold;
  color: #666;
  min-width: 100px;
  flex-shrink: 0;
}

.value {
  color: #333;
  line-height: 1.6;
}

.expertise-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag {
  background: #e6f7ff;
  color: #1890ff;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 14px;
}

.rating {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stars {
  color: #faad14;
  font-size: 18px;
}

.count {
  color: #999;
  font-size: 14px;
}

.introduction {
  background: #f5f5f5;
  padding: 15px;
  border-radius: 4px;
  line-height: 1.8;
  white-space: pre-line;
}

@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
