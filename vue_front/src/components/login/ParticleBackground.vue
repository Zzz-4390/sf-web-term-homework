<template>
  <canvas ref="canvasRef" class="particle-canvas"></canvas>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const canvasRef = ref(null)
let animationId = null
let particles = []
let mouseX = -1000
let mouseY = -1000
let isVisible = true

// 颜色配置：暖白 60%，橙 20%，蓝 15%，绿 5%
const colorPalette = [
  { color: '#faf9f5', weight: 60 },
  { color: '#d97757', weight: 20 },
  { color: '#6a9bcc', weight: 15 },
  { color: '#788c5d', weight: 5 }
]

function pickColor() {
  const total = colorPalette.reduce((sum, c) => sum + c.weight, 0)
  let rand = Math.random() * total
  for (const item of colorPalette) {
    rand -= item.weight
    if (rand <= 0) return item.color
  }
  return colorPalette[0].color
}

function initParticles(width, height) {
  const count = Math.floor(Math.min(width, height) * 0.08)
  const limit = Math.min(count, 150)
  particles = []
  for (let i = 0; i < limit; i++) {
    particles.push({
      x: Math.random() * width,
      y: Math.random() * height,
      vx: (Math.random() - 0.5) * 0.6,
      vy: -(Math.random() * 0.3 + 0.15),
      radius: Math.random() * 3 + 2,
      alpha: Math.random() * 0.5 + 0.3,
      alphaDir: Math.random() > 0.5 ? 1 : -1,
      alphaSpeed: Math.random() * 0.008 + 0.003,
      color: pickColor()
    })
  }
}

function initCanvas() {
  const canvas = canvasRef.value
  if (!canvas) return
  const dpr = Math.min(window.devicePixelRatio || 1, 2)
  const width = window.innerWidth
  const height = window.innerHeight
  canvas.width = width * dpr
  canvas.height = height * dpr
  canvas.style.width = width + 'px'
  canvas.style.height = height + 'px'
  const ctx = canvas.getContext('2d')
  ctx.scale(dpr, dpr)
  return { ctx, width, height, dpr }
}

function animate(ctx, width, height) {
  if (!ctx || !isVisible) {
    animationId = requestAnimationFrame(() => animate(ctx, width, height))
    return
  }

  ctx.clearRect(0, 0, width, height)

  // 更新和绘制粒子
  for (const p of particles) {
    p.x += p.vx
    p.y += p.vy

    // 透明度呼吸
    p.alpha += p.alphaDir * p.alphaSpeed
    if (p.alpha > 0.8) { p.alpha = 0.8; p.alphaDir = -1 }
    if (p.alpha < 0.2) { p.alpha = 0.2; p.alphaDir = 1 }

    // 鼠标交互 - 微弱斥力
    const dx = p.x - mouseX
    const dy = p.y - mouseY
    const dist = Math.sqrt(dx * dx + dy * dy)
    if (dist < 200 && dist > 0) {
      const force = ((200 - dist) / 200) * 0.8
      p.x += (dx / dist) * force
      p.y += (dy / dist) * force
    }

    // 边界环绕
    const margin = p.radius * 2
    if (p.y + margin < 0) p.y = height + margin
    if (p.y - margin > height) p.y = -margin
    if (p.x + margin < 0) p.x = width + margin
    if (p.x - margin > width) p.x = -margin

    // 绘制粒子
    ctx.beginPath()
    ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2)
    ctx.fillStyle = p.color
    ctx.globalAlpha = p.alpha
    ctx.fill()
  }

  // 绘制连接线
  for (let i = 0; i < particles.length; i++) {
    for (let j = i + 1; j < particles.length; j++) {
      const dx = particles[i].x - particles[j].x
      const dy = particles[i].y - particles[j].y
      const distSq = dx * dx + dy * dy
      if (distSq < 14400) {
        const dist = Math.sqrt(distSq)
        const lineAlpha = (1 - dist / 120) * 0.08
        ctx.beginPath()
        ctx.moveTo(particles[i].x, particles[i].y)
        ctx.lineTo(particles[j].x, particles[j].y)
        ctx.strokeStyle = '#faf9f5'
        ctx.globalAlpha = lineAlpha
        ctx.lineWidth = 0.5
        ctx.stroke()
      }
    }
  }

  ctx.globalAlpha = 1
  animationId = requestAnimationFrame(() => animate(ctx, width, height))
}

function handleResize() {
  const result = initCanvas()
  if (result) {
    initParticles(result.width, result.height)
  }
}

function handleMouseMove(e) {
  mouseX = e.clientX
  mouseY = e.clientY
}

function handleVisibilityChange() {
  isVisible = !document.hidden
}

onMounted(() => {
  const result = initCanvas()
  if (result) {
    const { ctx, width, height } = result
    initParticles(width, height)
    animate(ctx, width, height)
  }
  window.addEventListener('resize', handleResize)
  window.addEventListener('mousemove', handleMouseMove)
  document.addEventListener('visibilitychange', handleVisibilityChange)
})

onUnmounted(() => {
  if (animationId) {
    cancelAnimationFrame(animationId)
    animationId = null
  }
  window.removeEventListener('resize', handleResize)
  window.removeEventListener('mousemove', handleMouseMove)
  document.removeEventListener('visibilitychange', handleVisibilityChange)
})
</script>

<style scoped>
.particle-canvas {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  pointer-events: none;
}
</style>
