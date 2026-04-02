<template>
  <div class="model-settings">
    <div class="settings-header">
      <h2>⚙️ 模型配置</h2>
      <button class="close-btn" @click="$emit('close')">×</button>
    </div>

    <div class="settings-content">
      <!-- 当前模型信息 -->
      <div class="current-model-section">
        <div class="section-title">当前使用的模型</div>
        <div class="model-card active">
          <div class="model-icon">🤖</div>
          <div class="model-info">
            <div class="model-name">{{ currentProviderName }}</div>
            <div class="model-detail">{{ currentModel }}</div>
          </div>
        </div>
      </div>

      <!-- 模型提供商选择 -->
      <div class="provider-section">
        <div class="section-title">模型提供商</div>
        <div class="provider-grid">
          <div 
            v-for="provider in providers" 
            :key="provider.id"
            class="provider-card"
            :class="{ 'selected': currentProvider === provider.id }"
            @click="selectProvider(provider.id)"
          >
            <div class="provider-icon">{{ provider.icon }}</div>
            <div class="provider-name">{{ provider.name }}</div>
            <div class="provider-status">
              {{ getProviderStatus(provider.id) }}
            </div>
          </div>
        </div>
      </div>

      <!-- 当前模型配置 -->
      <div class="config-section">
        <div class="section-title">模型配置</div>
        
        <div class="config-group">
          <div class="config-item">
            <label>API Key</label>
            <div class="input-with-toggle">
              <input 
                :type="showApiKey ? 'text' : 'password'" 
                v-model="currentConfig.apiKey"
                placeholder="请输入 API Key"
                class="config-input"
              />
              <button 
                class="toggle-visibility" 
                @click="showApiKey = !showApiKey"
                type="button"
              >
                {{ showApiKey ? '👁️' : '🔒' }}
              </button>
            </div>
          </div>

          <div class="config-item">
            <label>聊天模型</label>
            <input 
              type="text" 
              v-model="currentConfig.chatModel"
              placeholder="例如：qwen-max"
              class="config-input"
            />
          </div>

          <div class="config-item" v-if="currentProvider === 'qwen'">
            <label>流式聊天模型</label>
            <input 
              type="text" 
              v-model="currentConfig.streamingChatModel"
              placeholder="例如：qwen-max"
              class="config-input"
            />
          </div>

          <div class="config-item" v-if="currentProvider === 'qwen'">
            <label>嵌入模型</label>
            <input 
              type="text" 
              v-model="currentConfig.embeddingModel"
              placeholder="例如：text-embedding-v2"
              class="config-input"
            />
          </div>

          <button class="save-btn" @click="saveConfig">
            保存配置
          </button>
        </div>
      </div>
    </div>

    <!-- 底部提示 -->
    <div class="settings-footer">
      <div class="tip">
        💡 配置实时生效，无需重启应用
      </div>
    </div>
  </div>
</template>

<script>
import { getAllConfigs, switchModel, updateModelConfig } from '../api/modelApi.js'

export default {
  name: 'ModelSettings',
  emits: ['close', 'model-switched'],
  data() {
    return {
      allConfigs: {},
      currentProvider: 'qwen',
      currentModel: 'qwen-max',
      showApiKey: false,
      currentConfig: {
        apiKey: '',
        chatModel: '',
        streamingChatModel: '',
        embeddingModel: ''
      },
      providers: [
        { id: 'qwen', name: '通义千问', icon: '🔹' },
        { id: 'deepseek', name: 'DeepSeek', icon: '🟢' },
        { id: 'glm', name: '智谱 GLM', icon: '🟣' }
      ]
    }
  },
  computed: {
    currentProviderName() {
      const provider = this.providers.find(p => p.id === this.currentProvider)
      return provider ? provider.name : this.currentProvider
    }
  },
  async mounted() {
    await this.loadConfigs()
  },
  methods: {
    async loadConfigs() {
      try {
        this.allConfigs = await getAllConfigs()
        this.currentProvider = this.allConfigs.model?.currentProvider || 'qwen'
        
        // 加载当前提供商的配置
        const providerConfig = this.allConfigs.model?.providers?.[this.currentProvider]
        if (providerConfig) {
          this.currentConfig = {
            apiKey: '', // 不显示完整 API Key
            chatModel: providerConfig.chatModel || '',
            streamingChatModel: providerConfig.streamingChatModel || '',
            embeddingModel: providerConfig.embeddingModel || ''
          }
          this.currentModel = providerConfig.chatModel || ''
        }
      } catch (error) {
        console.error('加载配置失败:', error)
        alert('加载配置失败，请检查后端服务')
      }
    },

    selectProvider(providerId) {
      if (this.currentProvider === providerId) {
        return
      }
      
      if (confirm(`确定要切换到 ${this.getProviderLabel(providerId)} 吗？`)) {
        this.switchProvider(providerId)
      }
    },

    async switchProvider(providerId) {
      try {
        await switchModel(providerId)
        this.currentProvider = providerId
        
        // 更新当前配置
        const providerConfig = this.allConfigs.model?.providers?.[providerId]
        if (providerConfig) {
          this.currentConfig = {
            apiKey: '',
            chatModel: providerConfig.chatModel || '',
            streamingChatModel: providerConfig.streamingChatModel || '',
            embeddingModel: providerConfig.embeddingModel || ''
          }
          this.currentModel = providerConfig.chatModel || ''
        }
        
        alert('模型已切换成功！')
        this.$emit('model-switched', providerId)
      } catch (error) {
        console.error('切换模型失败:', error)
        alert('切换模型失败：' + (error.response?.data?.message || error.message))
      }
    },

    async saveConfig() {
      try {
        await updateModelConfig(
          this.currentProvider,
          this.currentConfig.apiKey,
          this.currentConfig.chatModel,
          this.currentConfig.embeddingModel
        )
        alert('配置保存成功！')
        await this.loadConfigs()
      } catch (error) {
        console.error('保存配置失败:', error)
        alert('保存配置失败：' + (error.response?.data?.message || error.message))
      }
    },

    getProviderLabel(key) {
      const provider = this.providers.find(p => p.id === key)
      return provider ? provider.name : key
    },

    getProviderStatus(providerId) {
      if (providerId === this.currentProvider) {
        return '✓ 使用中'
      }
      const config = this.allConfigs.model?.providers?.[providerId]
      if (config && config.apiKey && config.apiKey !== '') {
        return '○ 已配置'
      }
      return '○ 未配置'
    }
  }
}
</script>

<style scoped>
.model-settings {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #fff;
}

.settings-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e5e7eb;
}

.settings-header h2 {
  margin: 0;
  font-size: 18px;
  color: #1f2937;
}

.close-btn {
  background: none;
  border: none;
  font-size: 28px;
  color: #6b7280;
  cursor: pointer;
  padding: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
}

.close-btn:hover {
  background: #f3f4f6;
}

.settings-content {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #6b7280;
  margin-bottom: 12px;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.current-model-section {
  margin-bottom: 24px;
}

.model-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
}

.model-icon {
  font-size: 32px;
}

.model-name {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.model-detail {
  font-size: 13px;
  opacity: 0.9;
}

.provider-section {
  margin-bottom: 24px;
}

.provider-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 12px;
}

.provider-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px;
  background: #f9fafb;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.provider-card:hover {
  background: #f3f4f6;
  border-color: #d1d5db;
}

.provider-card.selected {
  background: #eff6ff;
  border-color: #3b82f6;
}

.provider-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.provider-name {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.provider-status {
  font-size: 12px;
  color: #6b7280;
}

.config-section {
  margin-bottom: 24px;
}

.config-group {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 16px;
  background: #fff;
}

.config-item {
  margin-bottom: 16px;
}

.config-item:last-child {
  margin-bottom: 0;
}

.config-item label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 6px;
}

.input-with-toggle {
  display: flex;
  gap: 8px;
}

.config-input {
  flex: 1;
  padding: 8px 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 13px;
  transition: all 0.2s;
}

.config-input:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.toggle-visibility {
  padding: 8px 12px;
  background: #f3f4f6;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.2s;
}

.toggle-visibility:hover {
  background: #e5e7eb;
}

.save-btn {
  width: 100%;
  padding: 10px;
  background: #3b82f6;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  margin-top: 16px;
}

.save-btn:hover {
  background: #2563eb;
}

.settings-footer {
  padding: 16px 20px;
  border-top: 1px solid #e5e7eb;
  background: #f9fafb;
}

.tip {
  font-size: 13px;
  color: #6b7280;
  line-height: 1.5;
}
</style>
