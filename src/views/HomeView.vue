<script setup lang="ts">
import AppFooter from '@/components/common/AppFooter.vue'
import AppNavbar from '@/components/common/AppNavbar.vue'
import OpportunityDetailModal from '@/components/common/OpportunityDetailModal.vue'
import CareerDevelopmentSection from '@/components/home/CareerDevelopmentSection.vue'
import FeaturedOpportunitiesSection from '@/components/home/FeaturedOpportunitiesSection.vue'
import HeroSection from '@/components/home/HeroSection.vue'
import PlatformStatsSection from '@/components/home/PlatformStatsSection.vue'
import ProductDemoModal from '@/components/home/ProductDemoModal.vue'
import StudentGraduateSection from '@/components/home/StudentGraduateSection.vue'
import TrustVerificationSection from '@/components/home/TrustVerificationSection.vue'
import { useOpportunityStore } from '@/stores/opportunities'

const store = useOpportunityStore()
</script>

<template>
  <div class="flex min-h-screen flex-col bg-[#07070d] text-slate-100">
    <AppNavbar />

    <main class="flex-1">
      <HeroSection />
      <FeaturedOpportunitiesSection />
      <PlatformStatsSection />
      <CareerDevelopmentSection />
      <StudentGraduateSection />
      <TrustVerificationSection />
    </main>

    <AppFooter />

    <OpportunityDetailModal
      :opportunity="store.selectedOpportunity"
      :company="store.selectedCompany"
      :saved="store.selectedOpportunity ? store.isSaved(store.selectedOpportunity.id) : false"
      @close="store.closeOpportunity"
      @toggle-save="store.toggleSaved"
    />

    <ProductDemoModal />
  </div>
</template>
