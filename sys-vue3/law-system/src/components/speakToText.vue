<template>
  <div class="speech-container">
    <el-button
      :type="isRecording ? 'danger' : 'primary'"
      @click="toggleRecord"
      :icon="isRecording ? 'el-icon-microphone-slash' : 'el-icon-microphone'"
    >
      {{ isRecording ? '结束语音' : '开始语音' }}
    </el-button>
    <el-tooltip v-if="isRecording" content="可以开始说话了" placement="top" :effect="'light'">
      <div class="recording-indicator"></div>
    </el-tooltip>
  </div>
</template>

<script setup>
import { ref, onBeforeUnmount } from 'vue'
import { useUserStore } from '@/stores/user'

const emit = defineEmits(['text-change'])

// 状态
const isRecording = ref(false)
const userStore = useUserStore()

// WebSocket & 音频对象
let ws = null
let audioContext = null
let sourceNode = null
let scriptProcessor = null
let mediaStream = null

// WebSocket 地址
const WS_URL = 'ws://localhost:8080/ws/speech'

// 连接 WebSocket
function connectWebSocket() {
  const token = userStore.token
  const wsUrl = token ? `${WS_URL}?token=${token}` : WS_URL

  ws = new WebSocket(wsUrl)

  ws.onopen = () => {
    console.log('WebSocket 连接成功')
  }

  ws.onmessage = (event) => {
    const msg = event.data
    console.log('接收结果：', msg)

    // 过滤状态消息，不显示
    if (
      msg === 'RECORDING_STARTED' ||
      msg === 'RECORDING_STOPPED' ||
      msg.includes('✅ 语音识别结束')
    ) {
      return
    }

    // 提取纯文字，移除所有前缀
    let pureText = msg
      .replace('RECOGNIZED_TEXT:', '')
      .replace('实时识别：', '')
      .replace('【实时】', '')
      .replace('最终结果：', '')
      .replace('【最终】', '')
      .trim()

    // 有内容才更新
    if (pureText) {
      emit('text-change', pureText)
    }
  }

  ws.onclose = () => {
    console.log('WebSocket 连接关闭')
  }

  ws.onerror = (err) => {
    console.error('WebSocket 错误：', err)
  }
}

// 开始录音
function startRecord() {
  if (isRecording.value) return

  // 未连接则先连接
  if (!ws || ws.readyState !== WebSocket.OPEN) {
    connectWebSocket()
    setTimeout(() => {
      startRecord()
    }, 500)
    return
  }

  isRecording.value = true
  ws.send('START_RECORD')

  // 打开麦克风
  navigator.mediaDevices
    .getUserMedia({ audio: true })
    .then((stream) => {
      mediaStream = stream
      audioContext = new AudioContext({ sampleRate: 16000 })
      sourceNode = audioContext.createMediaStreamSource(stream)
      scriptProcessor = audioContext.createScriptProcessor(4096, 1, 1)

      sourceNode.connect(scriptProcessor)
      scriptProcessor.connect(audioContext.destination)

      // 实时发送音频
      scriptProcessor.onaudioprocess = (event) => {
        if (!isRecording.value) return
        const channelData = event.inputBuffer.getChannelData(0)
        const pcmData = float32ToInt16(channelData)
        ws.send(pcmData)
      }
    })
    .catch((err) => {
      console.error('麦克风授权失败：', err)
      alert('请允许麦克风权限')
      isRecording.value = false
    })
}

// 停止录音
function stopRecord() {
  if (!isRecording.value) return

  isRecording.value = false
  ws.send('STOP_RECORD')

  // 释放资源
  if (mediaStream) {
    mediaStream.getTracks().forEach((track) => track.stop())
  }
  if (scriptProcessor) scriptProcessor.disconnect()
  if (sourceNode) sourceNode.disconnect()
  if (audioContext) audioContext.close()
}

// 切换录音状态
function toggleRecord() {
  if (isRecording.value) {
    stopRecord()
  } else {
    startRecord()
  }
}

// PCM 格式转换
function float32ToInt16(floatArray) {
  const length = floatArray.length
  const int16Array = new Int16Array(length)
  for (let i = 0; i < length; i++) {
    let s = Math.max(-1, Math.min(1, floatArray[i]))
    int16Array[i] = s < 0 ? s * 0x8000 : s * 0x7fff
  }
  return new Uint8Array(int16Array.buffer)
}

// 页面销毁时自动释放
onBeforeUnmount(() => {
  stopRecord()
  if (ws) ws.close()
})
</script>

<style scoped>
.speech-container {
  display: inline-flex;
  align-items: center;
  margin-right: 20px;
}

.recording-indicator {
  width: 8px;
  height: 8px;
  background-color: #f56c6c;
  border-radius: 50%;
  margin-left: 8px;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0% {
    transform: scale(0.8);
    opacity: 1;
  }
  100% {
    transform: scale(1.5);
    opacity: 0;
  }
}
</style>
