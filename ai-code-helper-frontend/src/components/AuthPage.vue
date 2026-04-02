<template>
  <div class="auth-container">
    <div class="auth-card">
      <div class="auth-header">
        <h1>{{ isLogin ? '用户登录' : '用户注册' }}</h1>
        <p class="auth-subtitle">{{ isLogin ? '欢迎回来！' : '创建新账户' }}</p>
      </div>

      <form @submit.prevent="handleSubmit" class="auth-form">
        <!-- 用户名 -->
        <div class="form-group">
          <label for="username">用户名</label>
          <input 
            id="username"
            v-model="formData.username"
            type="text"
            placeholder="请输入用户名"
            required
            class="form-input"
          />
        </div>

        <!-- 邮箱（仅注册时显示） -->
        <div v-if="!isLogin" class="form-group">
          <label for="email">邮箱（可选）</label>
          <input 
            id="email"
            v-model="formData.email"
            type="email"
            placeholder="请输入邮箱"
            class="form-input"
          />
        </div>

        <!-- 密码 -->
        <div class="form-group">
          <label for="password">密码</label>
          <input 
            id="password"
            v-model="formData.password"
            type="password"
            :placeholder="isLogin ? '请输入密码' : '至少 6 位密码'"
            required
            minlength="6"
            class="form-input"
          />
        </div>

        <!-- 错误提示 -->
        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>

        <!-- 提交按钮 -->
        <button type="submit" class="submit-btn" :disabled="loading">
          {{ loading ? '处理中...' : (isLogin ? '登录' : '注册') }}
        </button>
      </form>

      <!-- 切换登录/注册 -->
      <div class="auth-footer">
        <span @click="toggleMode" class="toggle-link">
          {{ isLogin ? '还没有账号？立即注册' : '已有账号？立即登录' }}
        </span>
      </div>
    </div>
  </div>
</template>

<script>
import { login, register } from '../api/authApi.js'

export default {
  name: 'AuthPage',
  data() {
    return {
      isLogin: true, // true=登录，false=注册
      formData: {
        username: '',
        email: '',
        password: ''
      },
      loading: false,
      errorMessage: ''
    }
  },
  methods: {
    toggleMode() {
      this.isLogin = !this.isLogin
      this.errorMessage = ''
      this.formData.password = '' // 清空密码
    },

    async handleSubmit() {
      this.loading = true
      this.errorMessage = ''

      try {
        let result
        if (this.isLogin) {
          // 登录
          result = await login(this.formData.username, this.formData.password)
        } else {
          // 注册
          result = await register(this.formData.username, this.formData.email, this.formData.password)
        }

        if (result.success) {
          // 登录成功，先清除旧的 Token 和用户信息
          localStorage.removeItem('token')
          localStorage.removeItem('user')
          
          // 保存新的 Token 和用户信息
          if (this.isLogin && result.token) {
            localStorage.setItem('token', result.token)
            localStorage.setItem('user', JSON.stringify(result.user))
          }

          alert(this.isLogin ? '登录成功！' : '注册成功！')
          
          console.log('✅ 登录成功，准备跳转到首页...')
          
          // 使用路由跳转到首页（强制替换当前路由）
          this.$router.replace('/')
        } else {
          this.errorMessage = result.message || '操作失败'
        }
      } catch (error) {
        console.error('认证失败:', error)
        this.errorMessage = error.response?.data?.message || '网络错误，请稍后重试'
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.auth-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.auth-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  padding: 40px;
  width: 100%;
  max-width: 420px;
  animation: slideUp 0.5s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.auth-header {
  text-align: center;
  margin-bottom: 30px;
}

.auth-header h1 {
  color: #333;
  font-size: 28px;
  margin-bottom: 8px;
}

.auth-subtitle {
  color: #666;
  font-size: 14px;
}

.auth-form {
  margin-bottom: 24px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #333;
  font-weight: 500;
  font-size: 14px;
}

.form-input {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.3s;
  box-sizing: border-box;
}

.form-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.error-message {
  background-color: #fee;
  color: #c33;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 20px;
  font-size: 14px;
  border-left: 4px solid #c33;
}

.submit-btn {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 10px 20px rgba(102, 126, 234, 0.3);
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.auth-footer {
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #e0e0e0;
}

.toggle-link {
  color: #667eea;
  cursor: pointer;
  font-size: 14px;
  transition: color 0.3s;
}

.toggle-link:hover {
  color: #764ba2;
  text-decoration: underline;
}
</style>
