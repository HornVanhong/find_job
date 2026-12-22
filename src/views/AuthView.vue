<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  ArrowLeft,
  ArrowRight,
  Building2,
  CheckCircle2,
  Eye,
  EyeOff,
  GraduationCap,
  Info,
  Lock,
  Mail,
  PlusCircle,
  ShieldCheck,
  User,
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
const showPassword = ref(false)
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
      errorMessage.value = 'Backend API is unreachable. Start the Spring Boot server on port 8085.'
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
          <div class="relative">
            <!-- Subtle dot-matrix corner accents matching showcase -->
            <div
              class="pointer-events-none absolute -top-5 -left-5 hidden grid-cols-4 gap-2 opacity-25 sm:grid"
              aria-hidden="true"
            >
              <span v-for="n in 16" :key="`tl-${n}`" class="size-1 rounded-full bg-violet-400"></span>
            </div>
            <div
              class="pointer-events-none absolute -right-5 -bottom-5 hidden grid-cols-4 gap-2 opacity-25 sm:grid"
              aria-hidden="true"
            >
              <span v-for="n in 16" :key="`br-${n}`" class="size-1 rounded-full bg-violet-400"></span>
            </div>

            <div
              class="relative overflow-hidden rounded-[24px] border border-violet-400/30 bg-gradient-to-b from-[#171336]/95 via-[#121026]/95 to-[#0b0a18]/98 p-6 shadow-[0_24px_80px_rgba(88,48,210,0.32)] ring-1 ring-white/10 backdrop-blur-xl sm:p-8"
              style="--mui-field-outer: #121026"
            >
              <!-- Ambient Radial Glows -->
              <div
                class="pointer-events-none absolute -top-16 -right-12 size-44 rounded-full bg-[#7c4dff]/20 blur-3xl"
                aria-hidden="true"
              ></div>
              <div
                class="pointer-events-none absolute -bottom-20 -left-12 size-44 rounded-full bg-[#6035f5]/20 blur-3xl"
                aria-hidden="true"
              ></div>

              <!-- Pill Segmented Control -->
              <div
                role="tablist"
                aria-label="Authentication mode"
                class="relative grid grid-cols-2 rounded-full border border-white/15 bg-[#090816]/80 p-1"
              >
                <button
                  type="button"
                  role="tab"
                  :aria-selected="mode === 'login'"
                  class="relative flex h-10 w-full items-center justify-center gap-2 rounded-full text-xs font-semibold transition-all"
                  :class="
                    mode === 'login'
                      ? 'bg-gradient-to-r from-[#8b5cf6] via-[#734bff] to-[#5b36e8] text-white shadow-[0_6px_22px_rgba(115,75,255,0.45)]'
                      : 'text-slate-300 hover:text-white'
                  "
                  @click="mode = 'login'; errorMessage = ''"
                >
                  <User class="size-3.5" />
                  <span>Sign In</span>
                </button>
                <button
                  type="button"
                  role="tab"
                  :aria-selected="mode === 'register'"
                  class="relative flex h-10 w-full items-center justify-center gap-2 rounded-full text-xs font-semibold transition-all"
                  :class="
                    mode === 'register'
                      ? 'bg-gradient-to-r from-[#8b5cf6] via-[#734bff] to-[#5b36e8] text-white shadow-[0_6px_22px_rgba(115,75,255,0.45)]'
                      : 'text-slate-300 hover:text-white'
                  "
                  @click="mode = 'register'; errorMessage = ''"
                >
                  <PlusCircle class="size-3.5" />
                  <span>Create Account</span>
                </button>
              </div>

              <!-- Shield-Lock Emblem Header -->
              <div class="relative mt-6 flex items-center gap-4">
                <div class="relative grid size-14 shrink-0 place-items-center" aria-hidden="true">
                  <svg class="size-14" viewBox="0 0 64 64" fill="none">
                    <defs>
                      <linearGradient id="authShieldBg" x1="12" y1="8" x2="52" y2="56" gradientUnits="userSpaceOnUse">
                        <stop offset="0%" stop-color="#8b5cf6" stop-opacity="0.35" />
                        <stop offset="100%" stop-color="#4c1d95" stop-opacity="0.18" />
                      </linearGradient>
                      <linearGradient id="authShieldStroke" x1="12" y1="8" x2="52" y2="56" gradientUnits="userSpaceOnUse">
                        <stop offset="0%" stop-color="#a78bfa" />
                        <stop offset="100%" stop-color="#6d28d9" />
                      </linearGradient>
                    </defs>
                    <ellipse
                      cx="32"
                      cy="34"
                      rx="25"
                      ry="9"
                      transform="rotate(-14 32 34)"
                      stroke="#7c3aed"
                      stroke-opacity="0.55"
                      stroke-width="1.5"
                    />
                    <path
                      d="M32 7L51 14.5V29.5C51 42.2 42.8 52.3 32 56.5C21.2 52.3 13 42.2 13 29.5V14.5L32 7Z"
                      fill="url(#authShieldBg)"
                      stroke="url(#authShieldStroke)"
                      stroke-width="1.75"
                    />
                    <rect x="25" y="29" width="14" height="11" rx="2.5" fill="#e9d5ff" />
                    <path
                      d="M28 29V25.8C28 23.6 29.8 21.8 32 21.8C34.2 21.8 36 23.6 36 25.8V29"
                      stroke="#e9d5ff"
                      stroke-width="2"
                      stroke-linecap="round"
                    />
                    <circle cx="32" cy="34" r="1.4" fill="#4c1d95" />
                  </svg>
                </div>

                <div>
                  <h2 class="text-xl font-extrabold tracking-tight text-white">
                    {{ mode === 'login' ? 'Welcome back' : 'Create your account' }}
                  </h2>
                  <p class="mt-0.5 text-xs leading-5 text-slate-300/85">
                    {{
                      mode === 'login'
                        ? 'Sign in with your email and password to access your workspace.'
                        : 'Select Candidate or Employer to unlock full-stack features.'
                    }}
                  </p>
                </div>
              </div>

              <form class="relative mt-6 space-y-4" @submit.prevent="handleSubmit">
                <div
                  v-if="errorMessage"
                  role="alert"
                  class="rounded-xl border border-rose-500/35 bg-rose-500/12 px-4 py-3 text-xs text-rose-200"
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
                        ? 'border-violet-400/60 bg-violet-500/18 text-white shadow-sm shadow-violet-500/20'
                        : 'border-white/10 bg-[#0b0a17]/90 text-slate-400 hover:border-white/25'
                    "
                    @click="registerRole = 'CANDIDATE'"
                  >
                    <GraduationCap class="size-4 shrink-0 text-violet-300" />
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
                        ? 'border-violet-400/60 bg-violet-500/18 text-white shadow-sm shadow-violet-500/20'
                        : 'border-white/10 bg-[#0b0a17]/90 text-slate-400 hover:border-white/25'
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

                <label class="mui-field h-12 !bg-[#0e0c1f]/90 px-4 focus-within:border-violet-400/75">
                  <span class="mui-field-label inline-flex items-center gap-1.5 text-slate-300">
                    <Mail class="size-3 text-slate-300" />
                    <span>Email address *</span>
                  </span>
                  <input
                    v-model="email"
                    type="email"
                    required
                    autocomplete="email"
                    placeholder="you@example.com"
                    class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-400/70"
                  />
                </label>

                <div class="space-y-1.5">
                  <label class="mui-field h-12 gap-2 !bg-[#0e0c1f]/90 px-4 focus-within:border-violet-400/75">
                    <span class="mui-field-label inline-flex items-center gap-1.5 text-slate-300">
                      <Lock class="size-3 text-slate-300" />
                      <span>Password *</span>
                    </span>
                    <input
                      v-model="password"
                      :type="showPassword ? 'text' : 'password'"
                      required
                      minlength="8"
                      :autocomplete="mode === 'login' ? 'current-password' : 'new-password'"
                      placeholder="At least 8 characters"
                      class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-400/70"
                    />
                    <button
                      type="button"
                      class="-mr-1 grid size-8 shrink-0 place-items-center rounded-lg text-slate-300 transition hover:bg-white/10 hover:text-white focus-visible:outline-2 focus-visible:outline-violet-400"
                      :aria-label="showPassword ? 'Hide password' : 'Show password'"
                      :aria-pressed="showPassword"
                      @click="showPassword = !showPassword"
                    >
                      <EyeOff v-if="showPassword" class="size-4" />
                      <Eye v-else class="size-4" />
                    </button>
                  </label>

                  <p
                    v-if="mode === 'register'"
                    class="flex items-center gap-1.5 px-1 text-[11px]"
                    :class="password.length >= 8 ? 'text-emerald-400' : 'text-slate-400'"
                  >
                    <CheckCircle2 class="size-3.5 shrink-0" />
                    <span>Minimum 8 characters required</span>
                  </p>
                </div>

                <template v-if="mode === 'register' && registerRole === 'CANDIDATE'">
                  <label class="mui-field h-12 gap-2.5 !bg-[#0e0c1f]/90 px-4">
                    <span class="mui-field-label inline-flex items-center gap-1.5 text-slate-300">
                      <UserCheck class="size-3 text-slate-300" />
                      <span>Full name</span>
                    </span>
                    <input
                      v-model="fullName"
                      type="text"
                      placeholder="e.g., Sokha Dara"
                      class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-400/70"
                    />
                  </label>

                  <div class="grid gap-4 sm:grid-cols-2">
                    <label class="mui-field h-12 !bg-[#0e0c1f]/90 px-4">
                      <span class="mui-field-label">Phone (optional)</span>
                      <input
                        v-model="phone"
                        type="tel"
                        placeholder="+855 12 345 678"
                        class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-400/70"
                      />
                    </label>
                    <label class="mui-field h-12 !bg-[#0e0c1f]/90 px-4">
                      <span class="mui-field-label">City / Province</span>
                      <input
                        v-model="location"
                        type="text"
                        placeholder="Phnom Penh"
                        class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-400/70"
                      />
                    </label>
                  </div>
                </template>

                <template v-if="mode === 'register' && registerRole === 'EMPLOYER'">
                  <label class="mui-field h-12 !bg-[#0e0c1f]/90 px-4">
                    <span class="mui-field-label">Company name *</span>
                    <input
                      v-model="companyName"
                      type="text"
                      required
                      placeholder="e.g., Angkor Tech Co."
                      class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-400/70"
                    />
                  </label>
                  <div class="grid gap-4 sm:grid-cols-2">
                    <label class="mui-field h-12 !bg-[#0e0c1f]/90 px-4">
                      <span class="mui-field-label">Industry</span>
                      <input
                        v-model="industry"
                        type="text"
                        placeholder="Software & Cloud"
                        class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-400/70"
                      />
                    </label>
                    <label class="mui-field h-12 !bg-[#0e0c1f]/90 px-4">
                      <span class="mui-field-label">Headquarters</span>
                      <input
                        v-model="location"
                        type="text"
                        placeholder="Phnom Penh"
                        class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-400/70"
                      />
                    </label>
                  </div>
                </template>

                <button
                  v-ripple
                  type="submit"
                  :disabled="authStore.isBusy"
                  class="flex h-12 w-full items-center justify-center gap-2 rounded-full bg-gradient-to-r from-[#a855f7] via-[#7c3aed] to-[#6366f1] text-sm font-bold text-white shadow-[0_12px_32px_rgba(124,58,237,0.45)] transition hover:brightness-110 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-violet-400 disabled:opacity-60"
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

                <div class="flex items-center justify-center gap-2 pt-2 text-xs text-slate-400">
                  <span class="h-px w-8 bg-white/10" aria-hidden="true"></span>
                  <p>
                    <template v-if="mode === 'login'">
                      New to NextStep?
                      <button
                        type="button"
                        class="font-semibold text-violet-300 underline-offset-4 hover:text-violet-200 hover:underline"
                        @click="mode = 'register'; errorMessage = ''"
                      >
                        Create Account
                      </button>
                    </template>
                    <template v-else>
                      Already have an account?
                      <button
                        type="button"
                        class="font-semibold text-violet-300 underline-offset-4 hover:text-violet-200 hover:underline"
                        @click="mode = 'login'; errorMessage = ''"
                      >
                        Sign In
                      </button>
                    </template>
                  </p>
                  <span class="h-px w-8 bg-white/10" aria-hidden="true"></span>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>
    </main>

    <AppFooter />
  </div>
</template>
