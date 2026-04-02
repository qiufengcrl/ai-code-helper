import { post, get } from './request'

/**
 * 用户登录
 */
export async function login(username, password) {
    return post('/auth/login', { username, password })
}

/**
 * 用户注册
 */
export async function register(username, email, password) {
    return post('/auth/register', { username, email, password })
}

/**
 * 获取当前用户信息
 */
export async function getCurrentUser() {
    const token = localStorage.getItem('token')
    if (!token) {
        throw new Error('未登录')
    }
    return get('/auth/me')
}

/**
 * 退出登录（本地）
 */
export function logout() {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
}

/**
 * 调用后端退出登录 API
 */
export async function logoutApi() {
    try {
        const token = localStorage.getItem('token')
        if (!token) {
            logout()
            return { success: true }
        }
        
        const result = await post('/auth/logout')
        logout()
        return result
    } catch (error) {
        console.error('退出登录失败:', error)
        logout()
        throw error
    }
}

/**
 * 修改密码
 */
export async function changePassword(oldPassword, newPassword, confirmPassword) {
    return post('/auth/change-password', {
        oldPassword,
        newPassword,
        confirmPassword
    })
}
