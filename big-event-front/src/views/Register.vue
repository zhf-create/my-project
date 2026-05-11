<template>
  <div class="register-container">
    <!-- 动态背景效果 -->
    <div class="dynamic-background">
      <div class="bg-shape bg-shape-1"></div>
      <div class="bg-shape bg-shape-2"></div>
      <div class="bg-shape bg-shape-3"></div>
    </div>
    
    <div class="register-wrapper">
      <!-- 左侧内容 -->
      <div class="register-left">
        <div class="register-left-content">
          <h1>大事件</h1>
          <p class="register-description">
            加入我们，开始你的创作之旅
          </p>
          <div class="register-features">
            <div class="feature-item">
              <el-icon class="feature-icon"><Edit /></el-icon>
              <span>自由创作</span>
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
      <div class="register-right">
        <el-card class="register-card">
          <template #header>
            <div class="register-header">
              <h2>用户注册</h2>
            </div>
          </template>
          <el-form :model="registerForm" :rules="rules" ref="formRef" label-width="80px">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="registerForm.username" placeholder="请输入用户名" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请确认密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleRegister" style="width: 100%">注册</el-button>
            </el-form-item>
            <Vcode 
              :show="showVcode"
              :puzzleScale="0.9"
              @success="handleVcodeSuccess"
              @close="handleVcodeClose"
            />
            <el-form-item>
              <span>已有账号？</span>
              <el-link type="primary" @click="$router.push('/login')">立即登录</el-link>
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
import { register } from '../api/user';
import Vcode from 'vue3-puzzle-vcode';

const router = useRouter();
const formRef = ref();
const showVcode = ref(false);
const vcodePass = ref(false);
const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
});

const validatePass2 = (rule: any, value: string, callback: any) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入密码不一致'));
  } else {
    callback();
  }
};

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
  confirmPassword: [
    {
      required: true,
      message: '请确认密码',
      trigger: 'blur',
    },
    {
      validator: validatePass2,
      trigger: 'blur',
    },
  ],
};

const handleVcodeSuccess = async () => {
  vcodePass.value = true;
  showVcode.value = false;
  ElMessage.success('验证成功');
  // 验证成功后自动执行注册操作
  const res = await register({
    username: registerForm.username,
    password: registerForm.password,
  });
  if (res.code === 0) {
    ElMessage.success('注册成功');
    router.push('/login');
  }
};

const handleVcodeClose = () => {
  console.log('验证码关闭');
};

const handleRegister = async () => {
  if (!formRef.value) return;
  await formRef.value.validate();
  if (!vcodePass.value) {
    showVcode.value = true;
    return;
  }
  const res = await register({
    username: registerForm.username,
    password: registerForm.password,
  });
  if (res.code === 0) {
    ElMessage.success('注册成功');
    router.push('/login');
  }
};
</script>

<style scoped>
.register-container {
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

.register-wrapper {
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

.register-left {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  color: white;
}

.register-left-content {
  text-align: center;
  max-width: 300px;
}

.register-left h1 {
  font-size: 48px;
  font-weight: 700;
  margin-bottom: 20px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.register-description {
  font-size: 18px;
  line-height: 1.6;
  margin-bottom: 40px;
  opacity: 0.9;
}

.register-features {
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

.register-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  background: white;
}

.register-card {
  width: 100%;
  max-width: 400px;
  border-radius: 12px;
  box-shadow: none;
  overflow: hidden;
  background: white;
  transition: all 0.3s ease;
}

.register-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 24px;
  text-align: center;
}

.register-header h2 {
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
  .register-wrapper {
    flex-direction: column;
    height: 90vh;
  }
  
  .register-left {
    padding: 40px;
  }
  
  .register-left h1 {
    font-size: 36px;
  }
  
  .register-right {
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
  .register-wrapper {
    width: 95%;
    height: 95vh;
  }
  
  .register-left {
    padding: 30px;
  }
  
  .register-left h1 {
    font-size: 28px;
  }
  
  .register-description {
    font-size: 16px;
  }
  
  .register-right {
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