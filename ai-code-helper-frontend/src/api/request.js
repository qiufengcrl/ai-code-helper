import axios from 'axios'

// API 基础路径
const API_BASE_URL = 'http://localhost:8081/api'

/**
 * 创建统一的 axios 实例
 */
const apiClient = axios.create({
    baseURL: API_BASE_URL,
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json'
    }
})

/**
 * 请求拦截器 - 自动添加 JWT Token
 */
apiClient.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        return config
    },
    error => {
        console.error('❌ [API] 请求错误:', error)
        return Promise.reject(error)
    }
)

/**
 * 响应拦截器 - 统一处理错误
 */
apiClient.interceptors.response.use(
    response => response,
    error => {
        console.error('❌ [API] 响应错误:', error.message)
        
        // 401 未授权，跳转到登录页
        if (error.response?.status === 401) {
            localStorage.removeItem('token')
            localStorage.removeItem('user')
            window.location.href = '/login'
        }
        
        return Promise.reject(error)
    }
)

/**
 * GET 请求封装
 * @param {string} url - 请求路径
 * @param {Object} params - URL 参数
 * @returns {Promise<Object>} 响应数据
 */
export function get(url, params = {}) {
    return apiClient.get(url, { params })
        .then(response => response.data)
        .catch(error => {
            console.error(`❌ [GET] ${url} 失败:`, error.message)
            throw error
        })
}

/**
 * POST 请求封装
 * @param {string} url - 请求路径
 * @param {Object} data - 请求体数据
 * @returns {Promise<Object>} 响应数据
 */
export function post(url, data = {}) {
    return apiClient.post(url, data)
        .then(response => response.data)
        .catch(error => {
            console.error(`❌ [POST] ${url} 失败:`, error.message)
            throw error
        })
}

/**
 * DELETE 请求封装
 * @param {string} url - 请求路径
 * @param {Object} data - 请求体数据（用于批量删除等场景）
 * @returns {Promise<Object>} 响应数据
 */
export function del(url, data = null) {
    const config = data ? { data } : {}
    return apiClient.delete(url, config)
        .then(response => response.data)
        .catch(error => {
            console.error(`❌ [DELETE] ${url} 失败:`, error.message)
            throw error
        })
}
