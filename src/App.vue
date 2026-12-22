<script setup lang="ts">
import { onMounted } from 'vue'
import ApplyOpportunityModal from '@/components/common/ApplyOpportunityModal.vue'
import ToastRegion from '@/components/common/ToastRegion.vue'
import { useAuthStore } from '@/stores/auth'
import { useOpportunityStore } from '@/stores/opportunities'

const authStore = useAuthStore()
const opportunityStore = useOpportunityStore()

onMounted(async () => {
  await authStore.refreshSession()
  await opportunityStore.bootstrapBackendData()
})
</script>

<template>
  <RouterView />
  <ApplyOpportunityModal />
  <ToastRegion />
</template>
