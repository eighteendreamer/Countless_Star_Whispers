<template>
  <div class="login-page">
    <!-- 背景容器 -->
    <div class="login-background" :style="getLoginBackgroundStyle()"></div>
    
    <div class="login-container">
      <!-- 左侧：Logo和装饰 -->
      <div class="login-left">
        <div class="logo-section">
          <img src="/logo.png" alt="Logo" class="logo" @error="(e) => e.target.style.display = 'none'" />
          <h1 class="app-name">万阙星语</h1>
          <p class="app-slogan">智能对话，无限可能</p>
        </div>
        <div class="decoration">
          <div class="decoration-circle circle-1"></div>
          <div class="decoration-circle circle-2"></div>
          <div class="decoration-circle circle-3"></div>
        </div>
      </div>

      <!-- 右侧：登录表单 -->
      <div class="login-right">
        <div class="login-box">
          <h2 class="login-title">欢迎回来</h2>
          <p class="login-subtitle">登录您的账号继续使用</p>
          
          <form @submit.prevent="handleLogin" class="login-form">
            <div class="form-group">
              <label>用户名/邮箱</label>
              <input 
                v-model="form.username" 
                type="text" 
                placeholder="请输入用户名或邮箱" 
                required 
              />
            </div>
            <div class="form-group">
              <label>密码</label>
              <input 
                v-model="form.password" 
                type="password" 
                placeholder="请输入密码" 
                required 
              />
            </div>
            
            <div v-if="error" class="error-msg">{{ error }}</div>
            
            <button type="submit" class="login-btn" :disabled="loading">
              <span v-if="!loading">登录</span>
              <span v-else>登录中...</span>
            </button>
          </form>
          
          <div class="footer">
            <span>还没有账号？</span>
            <router-link to="/register" class="register-link">立即注册</router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()

const form = ref({
  username: '',
  password: ''
})

const loading = ref(false)
const error = ref('')

// 获取登录页背景样式（使用默认渐变背景）
const getLoginBackgroundStyle = () => {
  return {}
}

const handleLogin = async () => {
  loading.value = true
  error.value = ''
  
  try {
    const res = await request.post('/auth/login', form.value)
    
    // res.data contains LoginResponse with token and user info
    userStore.setToken(res.data.token)
    userStore.setUserInfo({
      id: res.data.userId,
      username: res.data.username,
      displayName: res.data.displayName,
      currentAvatarUrl: res.data.currentAvatarUrl
    })
    router.push('/')
  } catch (err) {
    error.value = err.message || err.response?.data?.message || '登录失败,请检查网络'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

/* 背景容器 */
.login-background {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 0;
}

.login-container {
  position: relative;
  display: flex;
  width: 100%;
  height: 100%;
  z-index: 1;
}

/* 左侧：Logo和装饰 */
.login-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px;
  position: relative;
  background: rgba(255, 255, 255, 0.05);
}

.logo-section {
  text-align: center;
  z-index: 2;
}

.logo {
  width: 120px;
  height: 120px;
  margin-bottom: 30px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-20px);
  }
}

.app-name {
  font-size: 48px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 16px;
  text-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.app-slogan {
  font-size: 20px;
  color: rgba(255, 255, 255, 0.9);
  font-weight: 300;
  letter-spacing: 2px;
}

/* 装饰圆圈 */
.decoration {
  position: absolute;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  overflow: hidden;
  z-index: 1;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: pulse 4s ease-in-out infinite;
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: 10%;
  left: 10%;
  animation-delay: 0s;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: 20%;
  right: 15%;
  animation-delay: 1s;
}

.circle-3 {
  width: 150px;
  height: 150px;
  top: 60%;
  left: 20%;
  animation-delay: 2s;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.3;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.5;
  }
}

/* 右侧：登录表单 */
.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  background: rgba(255, 255, 255, 0.95);
}

.login-box {
  width: 100%;
  max-width: 450px;
  padding: 50px 40px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.login-title {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 8px;
  text-align: center;
}

.login-subtitle {
  font-size: 15px;
  color: #909399;
  text-align: center;
  margin-bottom: 40px;
}

.login-form {
  margin-bottom: 24px;
}

.form-group {
  margin-bottom: 24px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #606266;
}

.form-group input {
  width: 100%;
  padding: 14px 16px;
  border: 2px solid #e4e7ed;
  border-radius: 10px;
  font-size: 15px;
  outline: none;
  transition: all 0.3s;
  background: #f5f7fa;
}

.form-group input:focus {
  border-color: #667eea;
  background: #fff;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-group input::placeholder {
  color: #c0c4cc;
}

.error-msg {
  margin-bottom: 20px;
  padding: 12px 16px;
  background: #fef0f0;
  color: #f56c6c;
  border-radius: 8px;
  font-size: 14px;
  border-left: 4px solid #f56c6c;
}

.login-btn {
  width: 100%;
  padding: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.login-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
}

.login-btn:active:not(:disabled) {
  transform: translateY(0);
}

.login-btn:disabled {
  background: linear-gradient(135deg, #c0c4cc 0%, #909399 100%);
  cursor: not-allowed;
  box-shadow: none;
}

.footer {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
  color: #909399;
}

.register-link {
  color: #667eea;
  text-decoration: none;
  font-weight: 600;
  margin-left: 8px;
  transition: color 0.3s;
}

.register-link:hover {
  color: #5568d3;
  text-decoration: underline;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .login-left {
    display: none;
  }
  
  .login-right {
    flex: 1;
  }
}
</style>
