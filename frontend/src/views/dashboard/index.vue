<template>
  <AdminDashboard v-if="isAdmin" />
  <CoachDashboard v-else-if="isCoach" />
  <UserDashboard v-else />
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '../../stores/user'
import AdminDashboard from './AdminDashboard.vue'
import CoachDashboard from './CoachDashboard.vue'
import UserDashboard from './UserDashboard.vue'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.userInfo?.roleId === 1)
const isCoach = computed(() => userStore.userInfo?.roleId === 2)
</script>
