import type { Directive } from 'vue'

interface RippleHostElement extends HTMLElement {
  __nsRippleHandler?: (event: PointerEvent) => void
}

function spawnRipple(el: HTMLElement, event: PointerEvent): void {
  if (
    el.hasAttribute('disabled') ||
    el.getAttribute('aria-disabled') === 'true' ||
    window.matchMedia('(prefers-reduced-motion: reduce)').matches
  ) {
    return
  }

  const rect = el.getBoundingClientRect()
  if (rect.width === 0 || rect.height === 0) return

  const size = Math.max(rect.width, rect.height) * 2
  const hasPointerCoords = event.clientX !== 0 || event.clientY !== 0
  const x = hasPointerCoords ? event.clientX - rect.left - size / 2 : rect.width / 2 - size / 2
  const y = hasPointerCoords ? event.clientY - rect.top - size / 2 : rect.height / 2 - size / 2

  const ripple = document.createElement('span')
  ripple.className = 'mui-ripple'
  ripple.style.width = `${size}px`
  ripple.style.height = `${size}px`
  ripple.style.left = `${x}px`
  ripple.style.top = `${y}px`

  el.appendChild(ripple)

  const cleanup = (): void => {
    ripple.remove()
  }

  ripple.addEventListener('animationend', cleanup, { once: true })
  window.setTimeout(cleanup, 650)
}

export const vRipple: Directive<RippleHostElement> = {
  mounted(el) {
    const computedStyle = window.getComputedStyle(el)
    if (computedStyle.position === 'static') {
      el.style.position = 'relative'
    }
    if (computedStyle.overflow !== 'hidden') {
      el.style.overflow = 'hidden'
    }

    const handler = (event: PointerEvent): void => {
      spawnRipple(el, event)
    }

    el.__nsRippleHandler = handler
    el.addEventListener('pointerdown', handler)
  },
  unmounted(el) {
    if (el.__nsRippleHandler) {
      el.removeEventListener('pointerdown', el.__nsRippleHandler)
      delete el.__nsRippleHandler
    }
  },
}
