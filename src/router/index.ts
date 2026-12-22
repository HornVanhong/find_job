import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '@/views/HomeView.vue'
import JobsView from '@/views/JobsView.vue'
import JourneyView from '@/views/JourneyView.vue'
import ApplicationsView from '@/views/ApplicationsView.vue'
import MyCvView from '@/views/MyCvView.vue'
import AuthView from '@/views/AuthView.vue'
import EmployerPortalView from '@/views/EmployerPortalView.vue'
import AdminPortalView from '@/views/AdminPortalView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: HomeView },
    { path: '/jobs', name: 'jobs', component: JobsView },
    { path: '/journey', name: 'journey', component: JourneyView },
    { path: '/applications', name: 'applications', component: ApplicationsView },
    { path: '/cv', name: 'my-cv', component: MyCvView },
    { path: '/auth', name: 'auth', component: AuthView },
    { path: '/employer', name: 'employer', component: EmployerPortalView },
    { path: '/admin', name: 'admin', component: AdminPortalView },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
  scrollBehavior(to) {
    if (to.hash) {
      return {
        el: to.hash,
        behavior: 'smooth',
      }
    }
    return { top: 0 }
  },
})

export default router
