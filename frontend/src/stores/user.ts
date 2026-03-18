import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getProfile } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const userId = ref<number | null>(null)
  const username = ref('')
  const realName = ref('')
  const avatar = ref('')
  const token = ref(localStorage.getItem('token') || '')

  // 设置登录信息
  function setLoginInfo(data: {
    token: string
    userId: number
    username: string
    realName: string
    avatar: string
  }) {
    token.value = data.token
    userId.value = data.userId
    username.value = data.username
    realName.value = data.realName
    avatar.value = data.avatar
    localStorage.setItem('token', data.token)
  }

  // 获取用户信息
  async function fetchProfile() {
    try {
      const res: any = await getProfile()
      userId.value = res.data.id
      username.value = res.data.username
      realName.value = res.data.realName
      avatar.value = res.data.avatar
    } catch (e) {
      console.error('获取用户信息失败', e)
    }
  }

  // 退出登录
  function logout() {
    token.value = ''
    userId.value = null
    username.value = ''
    realName.value = ''
    avatar.value = ''
    localStorage.removeItem('token')
  }

  return {
    userId,
    username,
    realName,
    avatar,
    token,
    setLoginInfo,
    fetchProfile,
    logout
  }
})
