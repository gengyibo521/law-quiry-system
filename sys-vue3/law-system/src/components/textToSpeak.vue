<template>
  <div class="ai-speech-container">
    <h1>AI语音合成</h1>
    <input v-model="text" placeholder="请输入文字" />
    <button @click="synthesizeSpeech" :disabled="loading">
      {{ loading ? '合成中...' : '合成语音' }}
    </button>

    <audio
      ref="audioRef"
      v-if="audioUrl"
      controls
      :src="audioUrl"
      style="width: 100%; margin-top: 20px"
    ></audio>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'

const text = ref('今天天气怎么样')
const loading = ref(false)
const audioUrl = ref('')
const audioRef = ref(null)

const synthesizeSpeech = async () => {
  loading.value = true
  // 销毁旧URL，避免内存泄漏
  if (audioUrl.value) {
    URL.revokeObjectURL(audioUrl.value)
  }
  audioUrl.value = ''

  try {
    const response = await fetch(
      `http://localhost:8080/api/v1/ai/text-to-speech?text=${encodeURIComponent(text.value)}`,
      {
        method: 'POST',
        headers: {
          'Content-Type': 'application/x-www-form-urlencoded',
        },
      },
    )

    if (!response.ok) throw new Error(`请求失败: ${response.status}`)

    const blob = await response.blob()
    console.log('音频大小:', blob.size, '类型:', blob.type)
    if (blob.size === 0) throw new Error('音频数据为空')

    audioUrl.value = URL.createObjectURL(blob)

    // 自动播放
    nextTick(() => {
      audioRef.value?.play()
    })
  } catch (e) {
    console.error('合成失败:', e)
    alert(`合成失败: ${e.message}`)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.ai-speech-container {
  width: 800px;
  margin: 50px auto;
  padding: 20px;
}
input {
  width: 100%;
  padding: 12px;
  margin-bottom: 15px;
  font-size: 16px;
}
button {
  padding: 12px 24px;
  background: #4caf50;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
}
button:disabled {
  background: #90c992;
  cursor: not-allowed;
}
</style>
