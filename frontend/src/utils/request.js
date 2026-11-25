import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

/**
 * 创建axios实例，统一处理请求和响应
 */
const service = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截器：附加token
service.interceptors.request.use(
  config => {
    const user = JSON.parse(localStorage.getItem('userInfo') || '{}')
    if (user && user.id) {
      config.headers['X-User-Id'] = user.id
      config.headers['X-Username'] = user.username || ''
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器：统一处理错误
service.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '操作失败')
      return Promise.reject(new Error(res.message || '操作失败'))
    }
    return res
  },
  error => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default service
