<template>
  <div class="chat-input">
    <div class="input-container">
      <!-- 功能开关按钮 -->
      <div class="feature-toggles">
        <button
          @click="toggleRag"
          :class="['toggle-btn', { active: ragEnabled }]"
          title="智能搜索（RAG）"
        >
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <span>智能搜索</span>
        </button>
        <button
          @click="toggleMcp"
          :class="['toggle-btn', { active: mcpEnabled }]"
          title="深度思考（MCP）"
        >
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M9.66347 17H14.3365C17.196 17 19.3894 14.4198 18.8523 11.6089L18.0389 7.35259C17.6041 5.07929 15.6176 3.44409 13.3019 3.44409H10.6981C8.38238 3.44409 6.39594 5.07929 5.9611 7.35259L5.14772 11.6089C4.61064 14.4198 6.80396 17 9.66347 17Z" stroke="currentColor" stroke-width="2"/>
            <path d="M9 12C9 12 10.5 14 12 14C13.5 14 15 12 15 12" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
          <span>深度思考</span>
        </button>
      </div>
      
      <textarea
        ref="inputRef"
        v-model="inputMessage"
        :placeholder="placeholder"
        :disabled="disabled"
        class="input-textarea"
        rows="1"
        @keydown="handleKeyDown"
        @input="adjustHeight"
      />
      <button
        :disabled="disabled || !inputMessage.trim()"
        @click="sendMessage"
        class="send-button"
      >
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M2 21l21-9L2 3v7l15 2-15 2v7z" fill="currentColor"/>
        </svg>
      </button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ChatInput',
  props: {
    disabled: {
      type: Boolean,
      default: false
    },
    placeholder: {
      type: String,
      default: '请输入您的问题...'
    }
  },
  emits: ['send-message', 'feature-toggle'],
  data() {
    return {
      inputMessage: '',
      ragEnabled: false,  // RAG 功能开关
      mcpEnabled: false   // MCP 功能开关
    }
  },
  methods: {
    sendMessage() {
      if (this.inputMessage.trim() && !this.disabled) {
        // 发送消息时带上功能开关状态
        this.$emit('send-message', {
          message: this.inputMessage.trim(),
          ragEnabled: this.ragEnabled,
          mcpEnabled: this.mcpEnabled
        })
        this.inputMessage = ''
        this.adjustHeight()
      }
    },
    toggleRag() {
      this.ragEnabled = !this.ragEnabled
      this.$emit('feature-toggle', { rag: this.ragEnabled, mcp: this.mcpEnabled })
    },
    toggleMcp() {
      this.mcpEnabled = !this.mcpEnabled
      this.$emit('feature-toggle', { rag: this.ragEnabled, mcp: this.mcpEnabled })
    },
    handleKeyDown(event) {
      if (event.key === 'Enter' && !event.shiftKey) {
        event.preventDefault()
        this.sendMessage()
      }
    },
    adjustHeight() {
      this.$nextTick(() => {
        const textarea = this.$refs.inputRef
        textarea.style.height = 'auto'
        textarea.style.height = Math.min(textarea.scrollHeight, 120) + 'px'
      })
    },
    focus() {
      this.$refs.inputRef.focus()
    }
  },
  mounted() {
    this.adjustHeight()
  }
}
</script>

<style scoped>
.chat-input {
  padding: 20px;
  background-color: white;
  border-top: 1px solid #e5e5e5;
}

.input-container {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  max-width: 800px;
  margin: 0 auto;
}

.feature-toggles {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.toggle-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background-color: #f5f5f5;
  border: 1px solid #e5e5e5;
  border-radius: 16px;
  font-size: 13px;
  color: #666;
  cursor: pointer;
  transition: all 0.2s;
  outline: none;
}

.toggle-btn:hover {
  background-color: #e8e8e8;
}

.toggle-btn.active {
  background-color: #e3f2fd;
  border-color: #4a90e2;
  color: #4a90e2;
}

.toggle-btn.active:hover {
  background-color: #bbdefb;
}

.toggle-btn svg {
  flex-shrink: 0;
}

.input-textarea {
  flex: 1;
  padding: 12px 16px;
  border: 1px solid #e5e5e5;
  border-radius: 24px;
  font-size: 14px;
  line-height: 1.4;
  resize: none;
  outline: none;
  transition: border-color 0.2s;
  min-height: 44px;
  max-height: 120px;
  overflow-y: auto;
}

.input-textarea:focus {
  border-color: #4a90e2;
}

.input-textarea:disabled {
  background-color: #f5f5f5;
  color: #999;
  cursor: not-allowed;
}

.send-button {
  width: 44px;
  height: 44px;
  background-color: #4a90e2;
  border: none;
  border-radius: 50%;
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.2s;
  flex-shrink: 0;
}

.send-button:hover:not(:disabled) {
  background-color: #357abd;
}

.send-button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .chat-input {
    padding: 15px;
  }
  
  .input-container {
    gap: 8px;
  }
  
  .input-textarea {
    font-size: 16px; /* 防止在移动设备上自动缩放 */
  }
}
</style> 