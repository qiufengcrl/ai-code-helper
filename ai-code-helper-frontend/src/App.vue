<template>
  <div class="app-container">
    <!-- 左侧边栏 -->
      <div class="sidebar">
      <div class="sidebar-header">
        <div class="logo">🤖 AI 编程助手</div>
        <div class="header-buttons">
          <button class="settings-btn" @click="showUserSettings = true" title="账户设置">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
              <circle cx="12" cy="7" r="4"></circle>
            </svg>
          </button>
          <button class="settings-btn" @click="showModelSettings = true" title="模型设置">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="3"></circle>
              <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"></path>
            </svg>
          </button>
        </div>
      </div>
      <button class="new-chat-btn" @click="startNewChat">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M12 5v14M5 12h14"/>
        </svg>
        开启新对话
      </button>
      <div class="chat-history">
        <div v-if="chatSessions.length === 0" class="empty-history">
          暂无历史对话
        </div>
        <div class="history-section" v-else>
          <div class="section-title">今天</div>
          <div class="history-item" 
               v-for="session in chatSessions" 
               :key="session.id" 
               @click="loadChat(session)"
               :class="{ 'active': currentSessionId === session.id }">
            <svg width="16" height="16" viewbox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
            </svg>
            <span>{{ session.title }}</span>
            <button class="delete-btn" @click.stop="deleteSession(session, $event)" title="删除会话">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 主聊天区域 -->
    <div class="main-container">
      <!-- 头部 -->
      <div class="main-header">
        <button class="menu-btn" @click="toggleSidebar">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="3" y1="12" x2="21" y2="12"></line>
            <line x1="3" y1="6" x2="21" y2="6"></line>
            <line x1="3" y1="18" x2="21" y2="18"></line>
          </svg>
        </button>
      </div>

      <!-- 聊天内容区域 -->
      <div class="chat-container">
        <div v-if="messages.length === 0" class="welcome-container">
          <div class="welcome-content">
            <div class="welcome-icon">🤖</div>
            <h1>今天有什么可以帮到你？</h1>
          </div>
        </div>

        <!-- 消息列表 -->
        <div class="messages-container" ref="messagesContainer">
          <!-- 历史消息 -->
          <ChatMessage
            v-for="message in messages"
            :key="message.id"
            :message="message.content"
            :is-user="message.isUser"
            :timestamp="message.timestamp"
          />

          <!-- AI 正在回复的消息 -->
          <div v-if="isAiTyping" class="chat-message ai-message">
            <div class="message-avatar">
              <div class="avatar ai-avatar">AI</div>
            </div>
            <div class="message-content">
              <div class="message-bubble">
                <div class="ai-typing-content">
                  <div class="ai-response-text message-markdown" v-html="currentAiResponseRendered"></div>
                  <LoadingDots v-if="isStreaming" />
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 输入框 -->
        <ChatInput
          :disabled="isAiTyping"
          @send-message="sendMessage"
          @feature-toggle="handleFeatureToggle"
          placeholder="给 AI 编程助手发送消息"
        />
      </div>
    </div>

    <!-- 连接状态提示 -->
    <div v-if="connectionError" class="connection-error">
      <div class="error-content">
        <span class="error-icon">⚠️</span>
        <span>连接服务器失败，请检查后端服务是否启动</span>
      </div>
    </div>

    <!-- 确认对话框 -->
    <ConfirmDialog
      :visible="showDeleteConfirm"
      title="删除会话"
      :message="deleteConfirmMessage"
      @confirm="confirmDelete"
      @cancel="cancelDelete"
    />

    <!-- 模型设置面板 -->
    <transition name="slide-right">
      <ModelSettings
        v-if="showModelSettings"
        @close="showModelSettings = false"
        @model-switched="onModelSwitched"
      />
    </transition>

    <!-- 用户设置面板 -->
    <transition name="slide-right">
      <UserSettings
        v-if="showUserSettings"
        :current-user="currentUser"
        @close="showUserSettings = false"
        @logout="handleUserLogout"
      />
    </transition>
  </div><!-- /.app-container -->
</template>

<script>
import ChatMessage from './components/ChatMessage.vue'
import ChatInput from './components/ChatInput.vue'
import LoadingDots from './components/LoadingDots.vue'
import ConfirmDialog from './components/ConfirmDialog.vue'
import ModelSettings from './components/ModelSettings.vue'
import UserSettings from './components/UserSettings.vue'
import { chatWithSSE, getChatHistory, deleteSession, getUserSessions, createSession } from './api/chatApi.js'
import { getCurrentUser } from './api/authApi.js'
import { marked } from 'marked'

export default {
  name: 'App',
  components: {
    ChatMessage,
    ChatInput,
    LoadingDots,
    ConfirmDialog,
    ModelSettings,
    UserSettings
  },
  data() {
    return {
      currentUser: null,  // 当前用户信息（从路由守卫获取）
      messages: [],
      memoryId: null,
      isAiTyping: false,
      isStreaming: false,
      currentAiResponse: '',
      currentEventSource: null,
      connectionError: false,
      sidebarOpen: true,
      chatSessions: [],
      currentSessionId: null,
      showDeleteConfirm: false,
      deleteConfirmMessage: '',
      sessionToDelete: null,
      showModelSettings: false,
      showUserSettings: false,
      // 功能开关状态
      ragEnabled: false,
      mcpEnabled: false
    }
  },
  computed: {
    currentAiResponseRendered() {
      if (!this.currentAiResponse) return ''
      // 配置 marked 选项
      marked.setOptions({
        breaks: true, // 支持换行
        gfm: true, // 支持 GitHub 风格的 Markdown
        sanitize: false, // 不过滤 HTML（根据需要可以开启）
        highlight: function(code, lang) {
          // 可以在这里添加代码高亮功能
          return code
        }
      })
      return marked(this.currentAiResponse)
    }
  },
  methods: {
    // 处理用户退出登录（由 UserSettings 组件触发）
    handleUserLogout() {
      console.log('👋 用户退出登录')
      console.log('📍 当前路由路径:', this.$route?.path)
      
      // 清除本地 Token 和用户信息
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      
      // 关闭用户设置面板
      this.showUserSettings = false
      
      // 如果当前不在登录页，跳转到登录页
      if (this.$route?.path !== '/login') {
        console.log('🚀 跳转到 /login...')
        this.$router.push('/login')
      } else {
        // 如果已经在登录页，刷新页面
        console.log('🔄 已在登录页，刷新页面...')
        window.location.reload()
      }
    },
    
    startNewChat() {
      // 从数据库创建新会话
      if (this.currentUser && this.currentUser.id) {
        createSession(this.currentUser.id, '新对话')
          .then(result => {
            if (result.success) {
              const newSession = result.data
              this.chatSessions.unshift(newSession)
              this.currentSessionId = newSession.id
              this.memoryId = newSession.id
              this.messages = []
              this.isAiTyping = false
              this.isStreaming = false
              this.currentAiResponse = ''
              this.connectionError = false
              
              if (this.currentEventSource) {
                this.currentEventSource.close()
                this.currentEventSource = null
              }
              
              console.log('✅ 创建新会话成功，会话 ID:', newSession.id)
            }
          })
          .catch(error => {
            console.error('❌ 创建新会话失败:', error)
          })
      } else {
        console.error('❌ 用户信息不存在，无法创建会话')
      }
    },

    onModelSwitched(provider) {
      console.log('模型已切换为:', provider)
      // 可以在这里添加切换模型后的提示或操作
    },

    toggleSidebar() {
      this.sidebarOpen = !this.sidebarOpen
    },

    async loadChat(session) {
      const savedSession = this.chatSessions.find(s => s.id === session.id)
      if (savedSession) {
        this.currentSessionId = savedSession.id
        this.memoryId = savedSession.id
        
        // 从数据库加载历史消息
        try {
          const historyData = await getChatHistory(savedSession.id)
          if (historyData.success && historyData.data && historyData.data.length > 0) {
            // 从数据库加载成功，转换为前端格式
            this.messages = historyData.data.map(msg => ({
              id: msg.id,
              content: msg.content,
              isUser: msg.role === 'USER',
              timestamp: new Date(msg.createdAt),
              tokensUsed: msg.tokensUsed
            }))
            console.log('📚 从数据库加载历史消息:', this.messages.length, '条')
          } else {
            this.messages = []
            console.log('💾 该会话没有历史消息')
          }
        } catch (error) {
          console.error('从数据库加载失败:', error)
          this.messages = []
        }
        
        // 切换会话时，关闭正在进行的 AI 回复
        this.isAiTyping = false
        this.isStreaming = false
        this.currentAiResponse = ''
        this.connectionError = false
        
        if (this.currentEventSource) {
          this.currentEventSource.close()
          this.currentEventSource = null
        }
        
        console.log('加载对话:', savedSession.title, '消息数:', this.messages.length)
      }
    },

    deleteSession(session, event) {
      event.stopPropagation()
      
      this.sessionToDelete = session
      this.deleteConfirmMessage = `确定要删除会话 "${session.title}" 吗？`
      this.showDeleteConfirm = true
    },

    async confirmDelete() {
      if (!this.sessionToDelete) return
      
      try {
        // 调用后端 API 删除会话（包括消息和会话本身）
        const result = await deleteSession(this.sessionToDelete.id)
        
        if (result.success) {
          console.log('✅ 删除会话成功:', this.sessionToDelete.id)
          
          // 从列表中移除
          const index = this.chatSessions.findIndex(s => s.id === this.sessionToDelete.id)
          if (index !== -1) {
            this.chatSessions.splice(index, 1)
          }
          
          // 如果删除的是当前会话，切换到第一个可用会话或创建新会话
          if (this.sessionToDelete.id === this.currentSessionId) {
            if (this.chatSessions.length > 0) {
              this.loadChat(this.chatSessions[0])
            } else {
              this.startNewChat()
            }
          }
        } else {
          throw new Error(result.message || '删除失败')
        }
      } catch (error) {
        console.error('❌ 删除会话失败:', error)
        alert('删除失败：' + (error.message || '请重试'))
      } finally {
        // 关闭对话框
        this.showDeleteConfirm = false
        this.sessionToDelete = null
      }
    },

    cancelDelete() {
      this.showDeleteConfirm = false
      this.sessionToDelete = null
    },

    sendMessage(messageObj) {
      // 解析消息对象
      const message = typeof messageObj === 'string' ? messageObj : messageObj.message
      const ragEnabled = typeof messageObj === 'object' ? messageObj.ragEnabled : false
      const mcpEnabled = typeof messageObj === 'object' ? messageObj.mcpEnabled : false
          
      console.log('📤 发送消息:', { message, ragEnabled, mcpEnabled })
      
      // 添加用户消息
      this.addMessage(message, true)
    
      // 开始 AI 回复，传递功能开关状态
      this.startAiResponse(message, ragEnabled, mcpEnabled)
    },
        
    handleFeatureToggle({ rag, mcp }) {
      this.ragEnabled = rag
      this.mcpEnabled = mcp
      console.log('功能开关状态:', { rag, mcp })
    },

    addMessage(content, isUser = false) {
      const message = {
        id: Date.now() + Math.random(),
        content,
        isUser,
        timestamp: new Date()
      }
      console.log('💬 添加消息:', { content: content.substring(0, 50), isUser, messageId: message.id })
      this.messages.push(message)
      
      // 保存到数据库（如果是用户消息或 AI 回复完成）
      if (this.currentSessionId && this.currentUser) {
        if (isUser) {
          // 用户消息 - 立即保存
          this.saveMessageToDatabase(content, 'USER', 0)
        } else if (this.currentAiResponse) {
          // AI 消息 - 在流式完成后保存
          this.saveMessageToDatabase(this.currentAiResponse, 'AI', content.length)
        }
      }
      
      this.scrollToBottom()
    },

    startAiResponse(userMessage, ragEnabled = false, mcpEnabled = false) {
      this.isAiTyping = true
      this.isStreaming = true
      this.currentAiResponse = ''
      this.connectionError = false

      // 关闭之前的连接
      if (this.currentEventSource) {
        this.currentEventSource.close()
      }

      // 开始 SSE 连接（注意参数顺序：memoryId, userMessage, ragEnabled, mcpEnabled, onMessage, onError, onClose）
      this.currentEventSource = chatWithSSE(
        this.memoryId,
        userMessage,
        ragEnabled,
        mcpEnabled,
        this.handleAiMessage,
        this.handleAiError,
        this.handleAiClose
      )
    },

    handleAiMessage(data) {
      console.log('📥 收到 AI 消息:', data)
      this.currentAiResponse += data
      console.log('当前累积内容:', this.currentAiResponse)
      this.scrollToBottom()
    },

    handleAiError(error) {
      console.error('AI 回复出错:', error)
      this.connectionError = true
      this.finishAiResponse()

      // 5秒后自动隐藏错误提示
      setTimeout(() => {
        this.connectionError = false
      }, 5000)
    },

    handleAiClose() {
      this.finishAiResponse()
    },

    finishAiResponse() {
      this.isStreaming = false

      // 如果有内容，添加到消息列表（会自动保存到数据库）
      if (this.currentAiResponse.trim()) {
        this.addMessage(this.currentAiResponse.trim(), false)
      }

      // 重置状态
      this.isAiTyping = false
      this.currentAiResponse = ''

      // 重置连接错误状态（确保正常结束时清除错误提示）
      this.connectionError = false

      // 关闭连接
      if (this.currentEventSource) {
        this.currentEventSource.close()
        this.currentEventSource = null
      }
    },

    scrollToBottom() {
      this.$nextTick(() => {
        const container = this.$refs.messagesContainer
        if (container) {
          container.scrollTop = container.scrollHeight
        }
      })
    },

    /**
     * 保存消息到数据库
     */
    saveMessageToDatabase(content, role, tokensUsed) {
      // 注意：这里不需要手动调用，后端 SSE 接口会自动保存
      console.log('💾 消息将自动保存到数据库 - sessionId:', this.currentSessionId, 'role:', role)
    },

    initializeChat() {
      this.memoryId = generateMemoryId()
      console.log('聊天室ID:', this.memoryId)
    }
  },

  async mounted() {
    // 路由守卫已处理登录验证，这里只需要加载数据
    console.log('🚀 应用已挂载')
    
    // 从 localStorage 恢复用户信息（路由守卫已验证过 Token）
    const savedUser = localStorage.getItem('user')
    if (savedUser) {
      this.currentUser = JSON.parse(savedUser)
      console.log('💾 从 localStorage 恢复用户信息:', this.currentUser.username)
    }
    
    // 从数据库加载会话列表
    if (this.currentUser && this.currentUser.id) {
      try {
        const result = await getUserSessions(this.currentUser.id)
        if (result.success && result.data) {
          this.chatSessions = result.data
          console.log('📚 从数据库加载会话列表:', this.chatSessions.length, '个')
          
          // 加载第一个会话
          if (this.chatSessions.length > 0) {
            this.loadChat(this.chatSessions[0])
          } else {
            this.startNewChat()
          }
        } else {
          console.warn('⚠️ 获取会话列表失败:', result.message)
          this.startNewChat()
        }
      } catch (error) {
        console.error('❌ 加载会话列表失败:', error)
        this.startNewChat()
      }
    } else {
      console.error('❌ 用户信息不存在')
      this.startNewChat()
    }
  },

  beforeUnmount() {
    // 组件销毁前关闭连接
    if (this.currentEventSource) {
      this.currentEventSource.close()
    }
  }
}
</script>

<style scoped>
.app-container {
  height: 100vh;
  display: flex;
  background-color: #fff;
}

/* 左侧边栏样式 */
.sidebar {
  width: 260px;
  background-color: #f9f9fb;
  border-right: 1px solid #e5e5e5;
  display: flex;
  flex-direction: column;
  transition: width 0.3s;
}

.sidebar-header {
  padding: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
}

.logo {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.settings-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  color: #6b7280;
  transition: all 0.2s;
}

.settings-btn:hover {
  background: #f3f4f6;
  color: #1f2937;
}

.new-chat-btn {
  margin: 0 12px 16px;
  padding: 12px;
  background-color: white;
  border: 1px solid #e5e5e5;
  border-radius: 8px;
  color: #333;
  font-size: 14px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.2s;
}

.new-chat-btn:hover {
  background-color: #f0f0f0;
  border-color: #d0d0d0;
}

.chat-history {
  flex: 1;
  overflow-y: auto;
  padding: 0 12px;
}

.history-section {
  margin-bottom: 20px;
}

.section-title {
  font-size: 12px;
  color: #999;
  padding: 8px 12px;
  font-weight: 500;
}

.history-item {
  padding: 10px 12px;
  margin-bottom: 4px;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #333;
  transition: background-color 0.2s;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.history-item:hover {
  background-color: #e9e9eb;
}

.history-item.active {
  background-color: #e0e0e0;
  font-weight: 500;
}

.history-item svg {
  flex-shrink: 0;
}

.delete-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  color: #999;
  opacity: 0;
  transition: all 0.2s;
  margin-left: auto;
}

.history-item:hover .delete-btn {
  opacity: 1;
}

.delete-btn:hover {
  background-color: #ff4444;
  color: white;
}

.empty-history {
  padding: 20px 12px;
  text-align: center;
  color: #999;
  font-size: 14px;
}

/* 主容器样式 */
.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.main-header {
  padding: 12px 20px;
  display: flex;
  align-items: center;
}

.menu-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  transition: background-color 0.2s;
  color: #333;
}

.menu-btn:hover {
  background-color: #f5f5f5;
}

.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.welcome-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  padding: 0 20px;
}

.welcome-content {
  text-align: center;
  color: #333;
}

.welcome-icon {
  font-size: 48px;
  margin-bottom: 20px;
}

.welcome-content h1 {
  font-size: 28px;
  margin: 0;
  color: #333;
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

/* AI 正在回复时的消息样式 */
.chat-message {
  display: flex;
  margin-bottom: 20px;
  padding: 0 20px;
}

.ai-message {
  justify-content: flex-start;
  flex-direction: row;
}

.message-avatar {
  display: flex;
  align-items: flex-start;
  margin: 0 10px;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
  color: white;
}

.ai-avatar {
  background-color: #6c757d;
}

.message-content {
  max-width: 70%;
  min-width: 100px;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 18px;
  position: relative;
  word-wrap: break-word;
  word-break: break-word;
  background-color: #f1f3f4;
  color: #333;
  border-bottom-left-radius: 4px;
}

.ai-typing-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.ai-response-text {
  font-size: 14px;
  line-height: 1.5;
}

/* AI 实时回复的 Markdown 样式 */
.ai-response-text.message-markdown h1,
.ai-response-text.message-markdown h2,
.ai-response-text.message-markdown h3,
.ai-response-text.message-markdown h4,
.ai-response-text.message-markdown h5,
.ai-response-text.message-markdown h6 {
  margin: 0.5em 0;
  font-weight: bold;
}

.ai-response-text.message-markdown h1 { font-size: 1.5em; }
.ai-response-text.message-markdown h2 { font-size: 1.3em; }
.ai-response-text.message-markdown h3 { font-size: 1.2em; }
.ai-response-text.message-markdown h4 { font-size: 1.1em; }
.ai-response-text.message-markdown h5 { font-size: 1em; }
.ai-response-text.message-markdown h6 { font-size: 0.9em; }

.ai-response-text.message-markdown p {
  margin: 0.5em 0;
}

.ai-response-text.message-markdown ul,
.ai-response-text.message-markdown ol {
  margin: 0.5em 0;
  padding-left: 1.5em;
}

.ai-response-text.message-markdown li {
  margin: 0.2em 0;
}

.ai-response-text.message-markdown code {
  background-color: rgba(0, 0, 0, 0.1);
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 0.9em;
}

.ai-response-text.message-markdown pre {
  background-color: rgba(0, 0, 0, 0.1);
  padding: 1em;
  border-radius: 5px;
  overflow-x: auto;
  margin: 0.5em 0;
}

.ai-response-text.message-markdown pre code {
  background-color: transparent;
  padding: 0;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 0.9em;
}

.ai-response-text.message-markdown blockquote {
  border-left: 4px solid #ccc;
  padding-left: 1em;
  margin: 0.5em 0;
  font-style: italic;
  color: #666;
}

.ai-response-text.message-markdown a {
  color: #007bff;
  text-decoration: underline;
}

.ai-response-text.message-markdown table {
  border-collapse: collapse;
  width: 100%;
  margin: 0.5em 0;
}

.ai-response-text.message-markdown th,
.ai-response-text.message-markdown td {
  border: 1px solid #ddd;
  padding: 0.5em;
  text-align: left;
}

.ai-response-text.message-markdown th {
  background-color: #f2f2f2;
  font-weight: bold;
}

.ai-response-text.message-markdown hr {
  border: none;
  border-top: 1px solid #ddd;
  margin: 1em 0;
}

.connection-error {
  position: fixed;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  background-color: #ff4444;
  color: white;
  padding: 10px 20px;
  border-radius: 5px;
  z-index: 1000;
  animation: slideDown 0.3s ease-out;
}

.error-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.error-icon {
  font-size: 16px;
}

@keyframes slideDown {
  from {
    transform: translateX(-50%) translateY(-100%);
    opacity: 0;
  }
  to {
    transform: translateX(-50%) translateY(0);
    opacity: 1;
  }
}

/* 滚动条样式 */
.messages-container::-webkit-scrollbar {
  width: 6px;
}

.messages-container::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.messages-container::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.messages-container::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.chat-history::-webkit-scrollbar {
  width: 4px;
}

.chat-history::-webkit-scrollbar-track {
  background: transparent;
}

.chat-history::-webkit-scrollbar-thumb {
  background: #ddd;
  border-radius: 2px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .sidebar {
    position: fixed;
    left: 0;
    top: 0;
    bottom: 0;
    z-index: 100;
    transform: translateX(-100%);
  }

  .sidebar.open {
    transform: translateX(0);
  }

  .main-header {
    padding: 12px 16px;
  }

  .messages-container {
    padding: 15px;
  }

  .welcome-content h1 {
    font-size: 24px;
  }

  .message-content {
    max-width: 85%;
  }

  .chat-message {
    padding: 0 10px;
  }
}

/* 模型设置面板过渡动画 */
.slide-right-enter-active,
.slide-right-leave-active {
  transition: transform 0.3s ease;
}

.slide-right-enter-from {
  transform: translateX(-100%);
}

.slide-right-leave-to {
  transform: translateX(-100%);
}
</style>
