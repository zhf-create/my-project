<template>
  <MainLayout>
    <div class="ai-chat-page fade-in">
      <div class="page-header card">
        <h2 class="page-title">🤖 AI 聊天助手</h2>
        <p class="page-subtitle">与 AI 助手对话，获取智能回复</p>
      </div>

      <el-card class="chat-card">
        <!-- 聊天消息区域 -->
        <div class="chat-messages" ref="messagesContainer">
          <div 
            v-for="(message, index) in messages" 
            :key="index"
            :class="['message', message.role]"
          >
            <div class="message-avatar">
              {{ message.role === 'user' ? '👤' : '🤖' }}
            </div>
            <div class="message-body">
              <div class="message-content">{{ message.content }}</div>
              <div class="message-time">{{ message.time }}</div>
            </div>
          </div>
          
          <!-- 加载状态 -->
          <div v-if="loading" class="loading-message">
            <div class="loading-dots">
              <span></span>
              <span></span>
              <span></span>
            </div>
            <span>AI 正在思考...</span>
          </div>
        </div>

        <!-- 输入区域 -->
        <div class="chat-input-area">
          <el-input
            v-model="inputMessage"
            type="textarea"
            placeholder="输入您的问题，按 Ctrl+Enter 发送..."
            :rows="3"
            maxlength="1000"
            show-word-limit
            @keyup.enter.ctrl="sendMessage"
            class="message-input"
          />
          <div class="input-actions">
            <span class="tip">Ctrl + Enter 发送</span>
            <el-button 
              type="primary" 
              @click="sendMessage" 
              :loading="loading"
              class="send-btn"
            >
              <el-icon><Message /></el-icon>
              发送
            </el-button>
          </div>
        </div>
      </el-card>
    </div>
  </MainLayout>
</template>

<script setup lang="ts">
import { ref, nextTick, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { Message } from '@element-plus/icons-vue';
import MainLayout from '../components/MainLayout.vue';
import { aiChat } from '../api/ai';

const messages = ref<Array<{ role: 'user' | 'assistant'; content: string; time: string }>>([
  {
    role: 'assistant',
    content: '您好！我是您的 AI 助手，有什么问题我可以帮您解答？',
    time: new Date().toLocaleString()
  }
]);
const inputMessage = ref('');
const loading = ref(false);
const messagesContainer = ref<HTMLElement | null>(null);

const scrollToBottom = async () => {
  await nextTick();
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight;
  }
};

const sendMessage = async () => {
  if (!inputMessage.value.trim()) {
    ElMessage.warning('请输入消息内容');
    return;
  }

  const userMessage = inputMessage.value.trim();
  messages.value.push({
    role: 'user',
    content: userMessage,
    time: new Date().toLocaleString()
  });
  inputMessage.value = '';
  loading.value = true;

  await scrollToBottom();

  try {
    const res = await aiChat(userMessage);
    if (res.code === 0) {
      messages.value.push({
        role: 'assistant',
        content: res.data,
        time: new Date().toLocaleString()
      });
    } else {
      ElMessage.error(res.message || 'AI 响应失败');
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试');
  } finally {
    loading.value = false;
    await scrollToBottom();
  }
};

onMounted(() => {
  scrollToBottom();
});
</script>

<style scoped>
.ai-chat-page {
  max-width: 800px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
  padding: 28px;
}

.page-title {
  font-size: 26px;
  font-weight: 700;
  background: var(--primary-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 6px 0;
}

.page-subtitle {
  color: var(--text-color-light);
  font-size: 14px;
  margin: 0;
}

.chat-card {
  border-radius: var(--radius-lg) !important;
  overflow: hidden;
}

/* 消息区域 */
.chat-messages {
  height: 500px;
  overflow-y: auto;
  padding: 24px;
  background: var(--background-color-dark);
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: transparent;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.1);
  border-radius: 3px;
}

/* 消息样式 */
.message {
  display: flex;
  gap: 12px;
  animation: fadeInUp 0.3s ease-out;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
  box-shadow: var(--shadow-sm);
}

.message.user .message-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.message-body {
  max-width: 70%;
}

.message.user .message-body {
  align-self: flex-end;
}

.message-content {
  background: white;
  padding: 14px 18px;
  border-radius: 0 16px 16px 16px;
  line-height: 1.6;
  font-size: 15px;
  color: var(--text-color);
  box-shadow: var(--shadow-sm);
}

.message.user .message-content {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 16px 16px 0 16px;
}

.message-time {
  font-size: 12px;
  color: var(--text-color-light);
  margin-top: 6px;
  padding-left: 4px;
}

/* 加载消息 */
.loading-message {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--text-color-light);
  padding: 14px 18px;
  background: white;
  border-radius: 0 16px 16px 16px;
  align-self: flex-start;
}

.loading-dots {
  display: flex;
  gap: 4px;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  background: var(--primary-color);
  border-radius: 50%;
  animation: loadingDot 1.4s infinite ease-in-out both;
}

.loading-dots span:nth-child(1) { animation-delay: -0.32s; }
.loading-dots span:nth-child(2) { animation-delay: -0.16s; }

@keyframes loadingDot {
  0%, 80%, 100% { transform: scale(0); opacity: 0.5; }
  40% { transform: scale(1); opacity: 1; }
}

/* 输入区域 */
.chat-input-area {
  padding: 20px 24px;
  background: white;
  border-top: 1px solid var(--border-color-light);
}

.message-input {
  margin-bottom: 12px;
}

.message-input :deep(.el-textarea__inner) {
  border-radius: var(--radius-md);
  resize: none;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.tip {
  font-size: 12px;
  color: var(--text-color-light);
}

.send-btn {
  background: var(--primary-gradient) !important;
  border: none !important;
}

/* 动画 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 响应式 */
@media (max-width: 768px) {
  .chat-messages {
    height: 400px;
  }
  
  .message-body {
    max-width: 85%;
  }
}
</style>
