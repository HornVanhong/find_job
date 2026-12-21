<template>
  <div
    class="pointer-events-none absolute inset-0 overflow-hidden select-none"
    aria-hidden="true"
  >
    <div
      class="bg-aceternity-grid absolute inset-0 opacity-90 [mask-image:radial-gradient(ellipse_75%_65%_at_50%_30%,#000_55%,transparent_100%)]"
    ></div>

    <svg
      class="absolute inset-0 h-full w-full opacity-90"
      viewBox="0 0 1440 720"
      fill="none"
      preserveAspectRatio="xMidYMid slice"
    >
      <defs>
        <linearGradient id="ns-beam-1" x1="0%" y1="0%" x2="100%" y2="100%">
          <stop offset="0%" stop-color="#734BFF" stop-opacity="0" />
          <stop offset="50%" stop-color="#A78BFA" stop-opacity="0.75" />
          <stop offset="100%" stop-color="#38BDF8" stop-opacity="0" />
        </linearGradient>
        <linearGradient id="ns-beam-2" x1="100%" y1="0%" x2="0%" y2="100%">
          <stop offset="0%" stop-color="#8B5CF6" stop-opacity="0" />
          <stop offset="50%" stop-color="#734BFF" stop-opacity="0.65" />
          <stop offset="100%" stop-color="#C4B5FD" stop-opacity="0" />
        </linearGradient>
      </defs>

      <path
        d="M-80 120 C 260 40, 540 240, 880 110 C 1140 10, 1320 90, 1520 40"
        stroke="#A78BFA"
        stroke-opacity="0.12"
        stroke-width="1.25"
      />
      <path
        d="M-60 420 C 240 310, 620 490, 980 340 C 1220 240, 1360 320, 1520 260"
        stroke="#8B5CF6"
        stroke-opacity="0.1"
        stroke-width="1.25"
      />

      <path
        d="M-80 120 C 260 40, 540 240, 880 110 C 1140 10, 1320 90, 1520 40"
        stroke="url(#ns-beam-1)"
        stroke-width="2"
        stroke-linecap="round"
        class="animate-aceternity-beam"
      />
      <path
        d="M-60 420 C 240 310, 620 490, 980 340 C 1220 240, 1360 320, 1520 260"
        stroke="url(#ns-beam-2)"
        stroke-width="1.75"
        stroke-linecap="round"
        class="animate-aceternity-beam-delayed"
      />
      <path
        d="M120 -40 C 320 180, 560 340, 920 560 C 1100 670, 1280 710, 1480 740"
        stroke="url(#ns-beam-1)"
        stroke-width="1.5"
        stroke-linecap="round"
        class="animate-aceternity-beam-delayed"
      />
    </svg>
  </div>
</template>
