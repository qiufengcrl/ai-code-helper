import axios from 'axios'

/**
 * Axios 请求拦截器
 * 为所有请求自动添加 Authorization header
 */
axios.interceptors.request.use(
    config => {
        // 从 localStorage 获取 token
        const token = localStorage.getItem('token')
        
        // 如果存在 token，添加到 header
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        
        console.log('🔐 [Axios 拦截器] 发送请求:', config.method.toUpperCase(), config.url)
        console.log('🔑 [Axios 拦截器] Token:', token ? `${token.substring(0, 20)}...` : '无')
        
        return config
    },
    error => {
        console.error('❌ [Axios 拦截器] 请求错误:', error)
        return Promise.reject(error)
    }
)

/**
 * Axios 响应拦截器
 * 处理 401 未授权等错误
 */
axios.interceptors.response.use(
    response => {
        return response
    },
    error => {
        // 处理 401 错误（Token 过期或无效）
        if (error.response && error.response.status === 401) {
            console.warn('⚠️ [Axios 拦截器] Token 已失效，清除登录状态')
            localStorage.removeItem('token')
            localStorage.removeItem('user')
            
            // 跳转到登录页
            window.location.href = '/login'
        }
        
        return Promise.reject(error)
    }
)

export default axios
