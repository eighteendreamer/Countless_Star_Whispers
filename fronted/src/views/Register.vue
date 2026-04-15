<template>
  <div class="register-page">
    <!-- 背景容器 -->
    <div class="register-background"></div>
    
    <div class="register-container">
      <!-- 左侧：Logo和装饰 -->
      <div class="register-left">
        <div class="logo-section">
          <img src="/logo.png" alt="Logo" class="logo" @error="(e) => e.target.style.display = 'none'" />
          <h1 class="app-name">万阙星语</h1>
          <p class="app-slogan">开启您的智能对话之旅</p>
        </div>
        <div class="decoration">
          <div class="decoration-circle circle-1"></div>
          <div class="decoration-circle circle-2"></div>
          <div class="decoration-circle circle-3"></div>
        </div>
      </div>

      <!-- 右侧：注册表单 -->
      <div class="register-right">
        <div class="register-box">
          <h2 class="register-title">创建账号</h2>
          <p class="register-subtitle">填写信息开始使用</p>
          
          <form @submit.prevent="handleRegister" class="register-form">
            <div class="form-row">
              <div class="form-group">
                <label>用户名</label>
                <input 
                  v-model="form.username" 
                  type="text" 
                  placeholder="请输入用户名" 
                  required 
                />
              </div>
              <div class="form-group">
                <label>邮箱</label>
                <input 
                  v-model="form.email" 
                  type="email" 
                  placeholder="请输入邮箱地址" 
                  required 
                />
              </div>
            </div>
            
            <div class="form-row">
              <div class="form-group">
                <label>密码</label>
                <input 
                  v-model="form.password" 
                  type="password" 
                  placeholder="请输入密码" 
                  required 
                />
              </div>
              <div class="form-group">
                <label>确认密码</label>
                <input 
                  v-model="form.confirmPassword" 
                  type="password" 
                  placeholder="请再次输入密码" 
                  required 
                />
              </div>
            </div>
            
            <div v-if="error" class="error-msg">{{ error }}</div>
            
            <button type="submit" class="register-btn" :disabled="loading">
              <span v-if="!loading">注册</span>
              <span v-else>注册中...</span>
            </button>
          </form>
          
          <div class="footer">
            <span>已有账号？</span>
            <router-link to="/login" class="login-link">立即登录</router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useMessage } from 'naive-ui'
import request from '@/utils/request'

const router = useRouter()
const message = useMessage()

const form = ref({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const loading = ref(false)
const error = ref('')

const handleRegister = async () => {
  if (form.value.password !== form.value.confirmPassword) {
    error.value = '两次密码不一致'
    return
  }
  
  if (form.value.password.length < 6) {
    error.value = '密码长度至少6位'
    return
  }
  
  loading.value = true
  error.value = ''
  
  try {
    const res = await request.post('/auth/register', {
      username: form.value.username,
      email: form.value.email,
      password: form.value.password,
      displayName: form.value.username // Use username as default display name
    })
    
    message.success('注册成功，请登录')
    setTimeout(() => {
      router.push('/login')
    }, 1000)
  } catch (err) {
    error.value = err.message || err.response?.data?.message || '注册失败,请检查网络'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
}

/* 背景容器 */
.register-background {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 0;
}

.register-container {
  position: relative;
  display: flex;
  width: 100%;
  height: 100%;
  z-index: 1;
}

/* 左侧：Logo和装饰 */
.register-left {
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

/* 右侧：注册表单 */
.register-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  background: rgba(255, 255, 255, 0.95);
}

.register-box {
  width: 100%;
  max-width: 450px;
  padding: 50px 40px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.register-title {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 8px;
  text-align: center;
}

.register-subtitle {
  font-size: 15px;
  color: #909399;
  text-align: center;
  margin-bottom: 40px;
}

.register-form {
  margin-bottom: 28px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 24px;
}

.form-group {
  margin-bottom: 0;
}

.form-group label {
  display: block;
  margin-bottom: 10px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  letter-spacing: 0.3px;
}

.form-group input {
  width: 100%;
  padding: 15px 18px;
  border: 2px solid #e4e7ed;
  border-radius: 12px;
  font-size: 15px;
  outline: none;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  background: #fafbfc;
  color: #303133;
}

.form-group input:hover {
  border-color: #d0d3d9;
}

.form-group input:focus {
  border-color: #764ba2;
  background: #fff;
  box-shadow: 0 0 0 4px rgba(118, 75, 162, 0.1);
  transform: translateY(-1px);
}

.form-group input::placeholder {
  color: #c0c4cc;
  font-size: 14px;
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

.register-btn {
  width: 100%;
  padding: 17px;
  margin-top: 28px;
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
  color: #fff;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 15px rgba(118, 75, 162, 0.35);
  letter-spacing: 0.5px;
}

.register-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(118, 75, 162, 0.5);
}

.register-btn:active:not(:disabled) {
  transform: translateY(0);
}

.register-btn:disabled {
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

.login-link {
  color: #667eea;
  text-decoration: none;
  font-weight: 600;
  margin-left: 8px;
  transition: color 0.3s;
}

.login-link:hover {
  color: #5568d3;
  text-decoration: underline;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .register-left {
    display: none;
  }
  
  .register-right {
    flex: 1;
  }
}

@media (max-width: 768px) {
  .form-row {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .register-box {
    padding: 40px 30px;
  }
}
</style>
