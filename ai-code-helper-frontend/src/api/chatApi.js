import { get, post, del } from './request'

/**
 * 使用 SSE 方式调用聊天接口
 * @param {number} memoryId 聊天室 ID
 * @param {string} userMessage 用户消息
 * @param {boolean} ragEnabled 是否启用 RAG
 * @param {boolean} mcpEnabled 是否启用 MCP
 * @param {Function} onMessage 接收消息的回调函数
 * @param {Function} onError 错误处理回调函数
 * @param {Function} onClose 连接关闭回调函数
 * @returns {EventSource} 返回 EventSource 对象，用于手动关闭连接
 */
export function chatWithSSE(memoryId, userMessage, ragEnabled, mcpEnabled, onMessage, onError, onClose) {
    const params = new URLSearchParams({
        memoryId: memoryId,
        userMessage: userMessage,
        ragEnabled: ragEnabled.toString(),
        mcpEnabled: mcpEnabled.toString()
    })

    let url = `http://localhost:8081/api/ai/chat?${params}`
    console.log('🌐 创建 SSE 连接:', url)

    // 获取 Token 并添加到 URL（EventSource 不支持自定义 headers）
    const token = localStorage.getItem('token')
    if (token) {
        url += `&token=${encodeURIComponent(token)}`
        console.log('🔑 [SSE] Token 已添加到 URL')
    }

    const eventSource = new EventSource(url)
    console.log('✅ SSE 连接已创建，readyState:', eventSource.readyState)

    eventSource.onmessage = function(event) {
        console.log('📨 收到 SSE 消息:', event.data)
        try {
            const data = event.data
            if (data && data.trim() !== '') {
                onMessage(data)
            }
        } catch (error) {
            console.error('解析消息失败:', error)
            onError && onError(error)
        }
    }

    eventSource.onerror = function(error) {
        console.log('SSE 连接状态:', eventSource.readyState)
        if (eventSource.readyState !== EventSource.CLOSED) {
            console.error('SSE 连接错误:', error)
            onError && onError(error)
        } else {
            console.log('SSE 连接正常结束')
        }

        if (eventSource.readyState !== EventSource.CLOSED) {
            eventSource.close()
        }
    }

    eventSource.onclose = function() {
        console.log('SSE 连接已关闭')
        onClose && onClose()
    }

    return eventSource
}

/**
 * 获取用户的所有会话
 * @param {number} userId 用户 ID
 * @returns {Promise<Object>} 返回会话列表数据
 */
export async function getUserSessions(userId) {
    return get('/session/list', { userId })
}

/**
 * 创建新会话
 * @param {number} userId 用户 ID
 * @param {string} title 会话标题
 * @returns {Promise<Object>} 返回创建的会话数据
 */
export async function createSession(userId, title) {
    return post('/session', { userId, title })
}

/**
 * 获取历史对话消息
 * @param {number} sessionId 会话 ID
 * @returns {Promise<Object>} 返回历史消息数据
 */
export async function getChatHistory(sessionId) {
    return get(`/session/${sessionId}`)
}

/**
 * 删除会话的所有消息
 * @param {number} sessionId 会话 ID
 * @returns {Promise<Object>} 返回删除结果
 */
export async function deleteSession(sessionId) {
    return del(`/session/${sessionId}`)
}

/**
 * 批量删除多个会话
 * @param {Array<number>} sessionIds 会话 ID 数组
 * @returns {Promise<Object>} 返回删除结果
 */
export async function deleteBatchSessions(sessionIds) {
    return del('/session/batch', sessionIds)
}
