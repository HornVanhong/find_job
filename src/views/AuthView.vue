<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  ArrowLeft,
  ArrowRight,
  Building2,
  GraduationCap,
  Info,
  Lock,
  Mail,
  ShieldCheck,
  UserCheck,
} from 'lucide-vue-next'
import BackgroundBeams from '@/components/aceternity/BackgroundBeams.vue'
import AppFooter from '@/components/common/AppFooter.vue'
import AppNavbar from '@/components/common/AppNavbar.vue'
import { ApiClientError } from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useOpportunityStore } from '@/stores/opportunities'

const router = useRouter()
const authStore = useAuthStore()
const opportunityStore = useOpportunityStore()

const mode = ref<'login' | 'register'>('login')
const registerRole = ref<'CANDIDATE' | 'EMPLOYER'>('CANDIDATE')

const email = ref('')
const password = ref('')
const fullName = ref('')
const phone = ref('')
const location = ref('Phnom Penh')
const companyName = ref('')
const industry = ref('Software & Cloud Services')
const errorMessage = ref('')

async function handleSubmit(): Promise<void> {
  errorMessage.value = ''

  if (!email.value.trim() || !password.value) {
    errorMessage.value = 'Please enter both email address and password.'
    return
  }

  try {
    const loggedInUser =
      mode.value === 'login'
        ? await authStore.login(email.value.trim(), password.value)
        : await authStore.register({
            email: email.value.trim(),
            password: password.value,
            role: registerRole.value,
            fullName: registerRole.value === 'CANDIDATE' ? fullName.value.trim() : undefined,
            phone: registerRole.value === 'CANDIDATE' ? phone.value.trim() : undefined,
            location: location.value.trim(),
            companyName: registerRole.value === 'EMPLOYER' ? companyName.value.trim() : undefined,
            industry: registerRole.value === 'EMPLOYER' ? industry.value.trim() : undefined,
          })

    await opportunityStore.bootstrapBackendData()
    opportunityStore.showToast(`Signed in as ${loggedInUser.fullName}`, 'emerald')

    if (loggedInUser.role === 'EMPLOYER') {
      router.push('/employer')
    } else if (loggedInUser.role === 'ADMIN') {
      router.push('/admin')
    } else {
      router.push('/jobs')
    }
  } catch (err) {
    if (err instanceof ApiClientError) {
      errorMessage.value = err.message
    } else {
      errorMessage.value = 'Backend API is unreachable. Start the Spring Boot server on port 8080.'
    }
  }
}
</script>

<template>
  <div class="flex min-h-screen flex-col bg-[#07070d] text-slate-100">
    <AppNavbar />

    <main class="bg-hero-lavender relative flex flex-1 items-center overflow-hidden py-12 sm:py-16">
      <BackgroundBeams />
      <div class="relative mx-auto w-full max-w-5xl px-4 sm:px-6 lg:px-8">
        <RouterLink
          to="/"
          class="inline-flex items-center gap-1.5 text-xs font-semibold text-violet-400 transition hover:text-violet-300"
        >
          <ArrowLeft class="size-3.5" />
          <span>Back to homepage</span>
        </RouterLink>

        <div class="mt-6 grid gap-8 lg:grid-cols-[0.95fr_1.15fr] lg:items-start">
          <!-- Left Info -->
          <div class="space-y-5">
            <div
              class="inline-flex items-center gap-2 rounded-full border border-violet-500/30 bg-[#121222]/90 px-3 py-1 text-xs font-semibold text-violet-300"
            >
              <ShieldCheck class="size-3.5" />
              <span>HttpOnly Session Security</span>
            </div>
            <h1 class="text-3xl font-extrabold tracking-[-0.04em] text-white sm:text-4xl">
              Sign in or create your NextStep account
            </h1>
            <p class="text-sm leading-6 text-slate-300">
              Candidates can save opportunities, upload a private CV, apply with duplicate-protection,
              and track real database status updates. Employers can verify their company, publish
              jobs, and review applicants securely.
            </p>

            <div class="rounded-2xl border border-white/10 bg-[#10101b]/90 p-5 text-xs leading-5 text-slate-300">
              <div class="flex items-start gap-2.5">
                <Info class="mt-0.5 size-4 shrink-0 text-violet-400" />
                <div>
                  <p class="font-semibold text-white">Full-Stack Role Authorization</p>
                  <p class="mt-1 text-slate-400">
                    Passwords are hashed with BCrypt and sessions use signed HttpOnly cookies
                    enforced by Spring Security on every API endpoint.
                  </p>
                </div>
              </div>
            </div>
          </div>

          <!-- Right Auth Card -->
          <div class="card card--default border border-white/12 bg-[#10101c]/95 p-6 shadow-2xl sm:p-8">
            <div class="grid grid-cols-2 gap-2 rounded-xl border border-white/10 bg-[#0a0a13] p-1">
              <button
                type="button"
                class="button button--sm text-xs"
                :class="mode === 'login' ? 'button--primary' : 'button--ghost text-slate-300'"
                @click="mode = 'login'; errorMessage = ''"
              >
                Sign In
              </button>
              <button
                type="button"
                class="button button--sm text-xs"
                :class="mode === 'register' ? 'button--primary' : 'button--ghost text-slate-300'"
                @click="mode = 'register'; errorMessage = ''"
              >
                Create Account
              </button>
            </div>

            <form class="mt-6 space-y-4" @submit.prevent="handleSubmit">
              <div
                v-if="errorMessage"
                role="alert"
                class="rounded-xl border border-rose-500/30 bg-rose-500/10 px-4 py-3 text-xs text-rose-200"
              >
                {{ errorMessage }}
              </div>

              <!-- Role selector on Register -->
              <div v-if="mode === 'register'" class="grid grid-cols-2 gap-3">
                <button
                  type="button"
                  class="flex items-center gap-2.5 rounded-xl border p-3 text-left text-xs transition"
                  :class="
                    registerRole === 'CANDIDATE'
                      ? 'border-violet-400/60 bg-violet-500/15 text-white'
                      : 'border-white/10 bg-[#0a0a13] text-slate-400 hover:border-white/20'
                  "
                  @click="registerRole = 'CANDIDATE'"
                >
                  <GraduationCap class="size-4 shrink-0 text-violet-400" />
                  <div>
                    <p class="font-bold">Candidate</p>
                    <p class="text-[11px] text-slate-400">Apply &amp; upload CV</p>
                  </div>
                </button>
                <button
                  type="button"
                  class="flex items-center gap-2.5 rounded-xl border p-3 text-left text-xs transition"
                  :class="
                    registerRole === 'EMPLOYER'
                      ? 'border-violet-400/60 bg-violet-500/15 text-white'
                      : 'border-white/10 bg-[#0a0a13] text-slate-400 hover:border-white/20'
                  "
                  @click="registerRole = 'EMPLOYER'"
                >
                  <Building2 class="size-4 shrink-0 text-emerald-400" />
                  <div>
                    <p class="font-bold">Employer</p>
                    <p class="text-[11px] text-slate-400">Post roles &amp; review</p>
                  </div>
                </button>
              </div>

              <label class="mui-field h-12 gap-2.5 px-3.5">
                <span class="mui-field-label">Email address *</span>
                <Mail class="size-4 shrink-0 text-slate-400" />
                <input
                  v-model="email"
                  type="email"
                  required
                  autocomplete="email"
                  placeholder="you@example.com"
                  class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
                />
              </label>

              <label class="mui-field h-12 gap-2.5 px-3.5">
                <span class="mui-field-label">Password *</span>
                <Lock class="size-4 shrink-0 text-slate-400" />
                <input
                  v-model="password"
                  type="password"
                  required
                  minlength="8"
                  :autocomplete="mode === 'login' ? 'current-password' : 'new-password'"
                  placeholder="At least 8 characters"
                  class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
                />
              </label>

              <template v-if="mode === 'register' && registerRole === 'CANDIDATE'">
                <label class="mui-field h-12 gap-2.5 px-3.5">
                  <span class="mui-field-label">Full name</span>
                  <UserCheck class="size-4 shrink-0 text-slate-400" />
                  <input
                    v-model="fullName"
                    type="text"
                    placeholder="e.g., Sokha Dara"
                    class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
                  />
                </label>

                <div class="grid gap-4 sm:grid-cols-2">
                  <label class="mui-field h-12 px-3.5">
                    <span class="mui-field-label">Phone (optional)</span>
                    <input
                      v-model="phone"
                      type="tel"
                      placeholder="+855 12 345 678"
                      class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
                    />
                  </label>
                  <label class="mui-field h-12 px-3.5">
                    <span class="mui-field-label">City / Province</span>
                    <input
                      v-model="location"
                      type="text"
                      placeholder="Phnom Penh"
                      class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
                    />
                  </label>
                </div>
              </template>

              <template v-if="mode === 'register' && registerRole === 'EMPLOYER'">
                <label class="mui-field h-12 px-3.5">
                  <span class="mui-field-label">Company name *</span>
                  <input
                    v-model="companyName"
                    type="text"
                    required
                    placeholder="e.g., Angkor Tech Co."
                    class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
                  />
                </label>
                <div class="grid gap-4 sm:grid-cols-2">
                  <label class="mui-field h-12 px-3.5">
                    <span class="mui-field-label">Industry</span>
                    <input
                      v-model="industry"
                      type="text"
                      placeholder="Software & Cloud"
                      class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
                    />
                  </label>
                  <label class="mui-field h-12 px-3.5">
                    <span class="mui-field-label">Headquarters</span>
                    <input
                      v-model="location"
                      type="text"
                      placeholder="Phnom Penh"
                      class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
                    />
                  </label>
                </div>
              </template>

              <button
                v-ripple
                type="submit"
                :disabled="authStore.isBusy"
                class="button button--primary h-11 w-full !rounded-xl shadow-md shadow-[#734bff]/35 disabled:opacity-60"
              >
                <span>
                  {{
                    authStore.isBusy
                      ? 'Submitting...'
                      : mode === 'login'
                        ? 'Sign In'
                        : 'Create Account'
                  }}
                </span>
                <ArrowRight class="size-4" />
              </button>
            </form>
          </div>
        </div>
      </div>
    </main>

    <AppFooter />
  </div>
</template>
