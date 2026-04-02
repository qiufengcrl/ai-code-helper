import axios from 'axios'

const API_BASE_URL = 'http://localhost:8081/api'

/**
 * 获取所有配置信息
 */
export async function getAllConfigs() {
    const response = await axios.get(`${API_BASE_URL}/config`)
    return response.data
}

/**
 * 切换模型提供商
 */
export async function switchModel(provider) {
    const response = await axios.post(`${API_BASE_URL}/config/model/switch`, {
        provider
    })
    return response.data
}

/**
 * 更新模型配置
 */
export async function updateModelConfig(provider, apiKey, chatModel, embeddingModel) {
    const response = await axios.post(`${API_BASE_URL}/config/model/update`, {
        provider,
        apiKey,
        chatModel,
        embeddingModel
    })
    return response.data
}
