<template>
  <div class="login-container">
    <!-- 动态背景效果 -->
    <div class="dynamic-background">
      <div class="bg-shape bg-shape-1"></div>
      <div class="bg-shape bg-shape-2"></div>
      <div class="bg-shape bg-shape-3"></div>
    </div>
    
    <div class="login-wrapper">
      <!-- 左侧内容 -->
      <div class="login-left">
        <div class="login-left-content">
          <h1>大事件</h1>
          <p class="login-description">
            分享你的故事，记录生活的精彩瞬间
          </p>
          <div class="login-features">
            <div class="feature-item">
              <el-icon class="feature-icon"><Edit /></el-icon>
              <span>发布文章</span>
            </div>
            <div class="feature-item">
              <el-icon class="feature-icon"><Collection /></el-icon>
              <span>分类管理</span>
            </div>
            <div class="feature-item">
              <el-icon class="feature-icon"><House /></el-icon>
              <span>个人中心</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 右侧表单 -->
      <div class="login-right">
        <el-card class="login-card">
          <template #header>
            <div class="login-header">
              <h2>用户登录</h2>
            </div>
          </template>
          <el-form :model="loginForm" :rules="rules" ref="formRef" label-width="80px">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="loginForm.username" placeholder="请输入用户名" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleLogin" style="width: 100%">登录</el-button>
            </el-form-item>
            <Vcode 
              :show="showVcode"
              :puzzleScale="0.9"
              @success="handleVcodeSuccess"
              @close="handleVcodeClose"
            />
            <el-form-item>
              <span>还没有账号？</span>
              <el-link type="primary" @click="$router.push('/register')">立即注册</el-link>
            </el-form-item>
          </el-form>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Edit, Collection, House } from '@element-plus/icons-vue';
import { login } from '../api/user';
import type { LoginRequest } from '../types';
import Vcode from 'vue3-puzzle-vcode';

const router = useRouter();
const formRef = ref();
const showVcode = ref(false);
const vcodePass = ref(false);
const loginForm = reactive<LoginRequest>({
  username: '',
  password: '',
});

const rules = {
  username: [
    {
      required: true,
      message: '请输入用户名',
      trigger: 'blur',
    },
    {
      min: 5,
      max: 16,
      message: '用户名长度为5-16位',
      trigger: 'blur',
    },
  ],
  password: [
    {
      required: true,
      message: '请输入密码',
      trigger: 'blur',
    },
    {
      min: 5,
      max: 16,
      message: '密码长度为5-16位',
      trigger: 'blur',
    },
  ],
};

const handleVcodeSuccess = async () => {
  vcodePass.value = true;
  showVcode.value = false;
  ElMessage.success('验证成功');
  // 验证成功后自动执行登录操作
  const res = await login(loginForm);
  if (res.code === 0) {
    localStorage.setItem('token', res.data);
    ElMessage.success('登录成功');
    router.push('/home');
  }
};

const handleVcodeClose = () => {
  console.log('验证码关闭');
};

const handleLogin = async () => {
  if (!formRef.value) return;
  await formRef.value.validate();
  if (!vcodePass.value) {
    showVcode.value = true;
    return;
  }
  const res = await login(loginForm);
  if (res.code === 0) {
    localStorage.setItem('token', res.data);
    ElMessage.success('登录成功');
    router.push('/home');
  }
};
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
}

/* 动态背景效果 */
.dynamic-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 0;
}

.bg-shape {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 8s ease-in-out infinite;
}

.bg-shape-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  left: -100px;
  animation-delay: 0s;
}

.bg-shape-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  right: -50px;
  animation-delay: 2s;
}

.bg-shape-3 {
  width: 150px;
  height: 150px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: 4s;
}

@keyframes float {
  0% {
    transform: translate(0, 0) scale(1);
    opacity: 0.3;
  }
  50% {
    transform: translate(20px, 20px) scale(1.1);
    opacity: 0.1;
  }
  100% {
    transform: translate(0, 0) scale(1);
    opacity: 0.3;
  }
}

.login-wrapper {
  position: relative;
  z-index: 1;
  display: flex;
  width: 90%;
  max-width: 1000px;
  height: 80vh;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

.login-left {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  color: white;
}

.login-left-content {
  text-align: center;
  max-width: 300px;
}

.login-left h1 {
  font-size: 48px;
  font-weight: 700;
  margin-bottom: 20px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.login-description {
  font-size: 18px;
  line-height: 1.6;
  margin-bottom: 40px;
  opacity: 0.9;
}

.login-features {
  display: flex;
  flex-direction: column;
  gap: 20px;
  align-items: center;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 16px;
  font-weight: 500;
  padding: 12px 20px;
  border-radius: 25px;
  background: rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.feature-icon {
  font-size: 24px;
}

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  background: white;
}

.login-card {
  width: 100%;
  max-width: 400px;
  border-radius: 12px;
  box-shadow: none;
  overflow: hidden;
  background: white;
  transition: all 0.3s ease;
}

.login-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 24px;
  text-align: center;
}

.login-header h2 {
  margin: 0;
  color: white;
  font-size: 24px;
  font-weight: 600;
}

.el-form {
  padding: 40px;
}

.el-form-item {
  margin-bottom: 24px;
}

.el-input {
  border-radius: 8px;
  transition: all 0.3s ease;
  height: 48px;
  font-size: 16px;
}

.el-input:focus-within {
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.3);
}

.el-button {
  border-radius: 8px;
  padding: 14px;
  font-size: 16px;
  font-weight: 500;
  transition: all 0.3s ease;
  height: 48px;
}

.el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.el-form-item:last-child {
  text-align: center;
  margin-top: 30px;
}

.el-link {
  font-weight: 500;
  font-size: 14px;
}

@media (max-width: 768px) {
  .login-wrapper {
    flex-direction: column;
    height: 90vh;
  }
  
  .login-left {
    padding: 40px;
  }
  
  .login-left h1 {
    font-size: 36px;
  }
  
  .login-right {
    padding: 40px;
  }
  
  .el-form {
    padding: 30px;
  }
  
  .el-input {
    height: 44px;
  }
  
  .el-button {
    height: 44px;
  }
}

@media (max-width: 480px) {
  .login-wrapper {
    width: 95%;
    height: 95vh;
  }
  
  .login-left {
    padding: 30px;
  }
  
  .login-left h1 {
    font-size: 28px;
  }
  
  .login-description {
    font-size: 16px;
  }
  
  .login-right {
    padding: 30px;
  }
  
  .el-form {
    padding: 24px;
  }
}

/* 确保验证码组件在新布局中正确显示 */
:deep(.vcode-wrapper) {
  z-index: 1000;
}
</style>