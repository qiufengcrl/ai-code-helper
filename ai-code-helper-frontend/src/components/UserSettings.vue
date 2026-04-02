<template>
  <div class="user-settings">
    <div class="settings-header">
      <h2>账户设置</h2>
      <button class="close-btn" @click="$emit('close')" title="关闭">
        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M18 6L6 18M6 6l12 12"/>
        </svg>
      </button>
    </div>

    <div class="settings-content">
      <!-- 用户信息 -->
      <div class="user-info-section" v-if="currentUser">
        <h3>个人信息</h3>
        <div class="info-item">
          <label>用户名</label>
          <span>{{ currentUser.username }}</span>
        </div>
        <div class="info-item">
          <label>昵称</label>
          <span>{{ currentUser.nickname || '-' }}</span>
        </div>
        <div class="info-item">
          <label>邮箱</label>
          <span>{{ currentUser.email || '-' }}</span>
        </div>
      </div>
      
      <!-- 加载中提示 -->
      <div class="loading-user" v-else>
        <p>加载中...</p>
      </div>

      <!-- 修改密码 -->
      <div class="password-section">
        <h3>修改密码</h3>
        <form @submit.prevent="handleChangePassword" class="password-form">
          <div class="form-group">
            <label for="old-password">当前密码</label>
            <input 
              id="old-password"
              v-model="passwordForm.oldPassword"
              type="password"
              placeholder="请输入当前密码"
              required
              class="form-input"
            />
          </div>
          <div class="form-group">
            <label for="new-password">新密码</label>
            <input 
              id="new-password"
              v-model="passwordForm.newPassword"
              type="password"
              placeholder="至少 6 位密码"
              required
              minlength="6"
              class="form-input"
            />
          </div>
          <div class="form-group">
            <label for="confirm-password">确认新密码</label>
            <input 
              id="confirm-password"
              v-model="passwordForm.confirmPassword"
              type="password"
              placeholder="再次输入新密码"
              required
              minlength="6"
              class="form-input"
            />
          </div>

          <div v-if="errorMessage" class="error-message">
            {{ errorMessage }}
          </div>
          <div v-if="successMessage" class="success-message">
            {{ successMessage }}
          </div>

          <button type="submit" class="submit-btn" :disabled="loading">
            {{ loading ? '修改中...' : '修改密码' }}
          </button>
        </form>
      </div>

      <!-- 退出登录 -->
      <div class="logout-section">
        <h3>退出登录</h3>
        <p class="logout-tip">退出登录后需要重新登录才能使用</p>
        <button @click="handleLogout" class="logout-btn">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9"/>
          </svg>
          退出登录
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { logout as apiLogout, changePassword } from '../api/authApi.js'

export default {
  name: 'UserSettings',
  props: {
    currentUser: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      loading: false,
      errorMessage: '',
      successMessage: ''
    }
  },
  methods: {
    async handleChangePassword() {
      this.loading = true
      this.errorMessage = ''
      this.successMessage = ''

      // 验证两次输入的密码是否一致
      if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
        this.errorMessage = '两次输入的新密码不一致'
        this.loading = false
        return
      }

      try {
        const result = await changePassword(
          this.passwordForm.oldPassword,
          this.passwordForm.newPassword,
          this.passwordForm.confirmPassword
        )

        if (result.success) {
          this.successMessage = '密码修改成功，正在退出登录...'
          
          // 清空表单
          this.passwordForm = {
            oldPassword: '',
            newPassword: '',
            confirmPassword: ''
          }

          // 延迟 2 秒后退出登录
          setTimeout(() => {
            this.$emit('logout')
          }, 2000)
        } else {
          this.errorMessage = result.message || '修改密码失败'
        }
      } catch (error) {
        console.error('修改密码失败:', error)
        this.errorMessage = error.response?.data?.message || '网络错误，请稍后重试'
      } finally {
        this.loading = false
      }
    },

    async handleLogout() {
      console.log('🔴 UserSettings.handleLogout 被调用')
      try {
        await apiLogout()
        console.log('✅ 后端退出登录成功，准备触发 @logout 事件')
        this.$emit('logout')
      } catch (error) {
        console.error('退出登录失败:', error)
        // 即使后端失败，也清除前端状态
        console.log('⚠️ 后端调用失败，但仍触发 @logout 事件')
        this.$emit('logout')
      }
    }
  }
}
</script>

<style scoped>
.user-settings {
  position: fixed;
  top: 0;
  right: 0;
  width: 400px;
  height: 100vh;
  background: white;
  box-shadow: -2px 0 8px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  display: flex;
  flex-direction: column;
  animation: slideInRight 0.3s ease-out;
}

@keyframes slideInRight {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

.settings-header {
  padding: 20px;
  border-bottom: 1px solid #e5e5e5;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.settings-header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.close-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  color: #666;
  transition: all 0.2s;
}

.close-btn:hover {
  background: #f5f5f5;
  color: #333;
}

.settings-content {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.user-info-section {
  margin-bottom: 30px;
}

.user-info-section h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  color: #333;
  font-weight: 600;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-item label {
  color: #666;
  font-size: 14px;
}

.info-item span {
  color: #333;
  font-size: 14px;
}

.password-section {
  margin-bottom: 30px;
}

.password-section h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  color: #333;
  font-weight: 600;
}

.password-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  color: #333;
  font-size: 14px;
  font-weight: 500;
}

.form-input {
  padding: 10px 14px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.2s;
}

.form-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.submit-btn {
  padding: 12px 20px;
  background-color: #667eea;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.submit-btn:hover:not(:disabled) {
  background-color: #5568d3;
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.error-message {
  color: #dc3545;
  font-size: 13px;
  padding: 8px;
  background: #fff5f5;
  border-radius: 6px;
  border-left: 3px solid #dc3545;
}

.success-message {
  color: #28a745;
  font-size: 13px;
  padding: 8px;
  background: #f0fff4;
  border-radius: 6px;
  border-left: 3px solid #28a745;
}

.logout-section {
  padding-top: 20px;
  border-top: 1px solid #e5e5e5;
}

.logout-section h3 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: #333;
  font-weight: 600;
}

.logout-tip {
  color: #666;
  font-size: 13px;
  margin-bottom: 16px;
}

.logout-btn {
  width: 100%;
  padding: 12px 20px;
  background-color: white;
  color: #dc3545;
  border: 2px solid #dc3545;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.2s;
}

.logout-btn:hover {
  background-color: #dc3545;
  color: white;
}

/* 滚动条样式 */
.settings-content::-webkit-scrollbar {
  width: 6px;
}

.settings-content::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.settings-content::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.settings-content::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>
