import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  const menuList = ref(JSON.parse(localStorage.getItem('menuList') || '[]'))
  const balance = ref(parseFloat(localStorage.getItem('userBalance') || '0'))

  const isLogin = computed(() => !!userInfo.value)
  const isUser = computed(() => userInfo.value?.roleId === 3)
  const isAdmin = computed(() => userInfo.value?.roleId === 1)
  const isCoach = computed(() => userInfo.value?.roleId === 2)
  const avatar = computed(() => {
    if (!userInfo.value || !userInfo.value.avatar) return ''
    return 'http://localhost:8082/files/' + userInfo.value.avatar
  })

  function setUser(user) {
    userInfo.value = user
    localStorage.setItem('userInfo', JSON.stringify(user))
  }

  function setMenuList(menus) {
    menuList.value = menus
    localStorage.setItem('menuList', JSON.stringify(menus))
  }

  function setBalance(val) {
    balance.value = parseFloat(val) || 0
    localStorage.setItem('userBalance', String(balance.value))
  }

  function logout() {
    userInfo.value = null
    menuList.value = []
    balance.value = 0
    localStorage.removeItem('userInfo')
    localStorage.removeItem('menuList')
    localStorage.removeItem('userBalance')
  }

  function updateAvatar(avatarPath) {
    if (userInfo.value) {
      userInfo.value.avatar = avatarPath
      localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    }
  }

  return { userInfo, menuList, balance, isLogin, isUser, isAdmin, isCoach, avatar, setUser, setMenuList, setBalance, logout, updateAvatar }
})
