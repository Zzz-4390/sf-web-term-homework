<template>
  <div class="blob-background">
    <div class="blob blob--orange"></div>
    <div class="blob blob--blue"></div>
    <div class="blob blob--green"></div>
    <div class="blob-overlay"></div>
  </div>
</template>

<script setup>
// Pure CSS component - no logic needed
</script>

<style scoped>
.blob-background {
  position: fixed;
  inset: 0;
  background: #141413;
  overflow: hidden;
  z-index: 0;
}

.blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  opacity: 0.2;
  will-change: transform;
}

.blob--orange {
  width: 600px;
  height: 600px;
  background: #d97757;
  top: -15%;
  left: -10%;
  animation: blobFloat1 25s ease-in-out infinite;
}

.blob--blue {
  width: 500px;
  height: 500px;
  background: #6a9bcc;
  bottom: -20%;
  right: -10%;
  animation: blobFloat2 30s ease-in-out infinite;
}

.blob--green {
  width: 400px;
  height: 400px;
  background: #788c5d;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: blobFloat3 22s ease-in-out infinite;
}

.blob-overlay {
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at 50% 50%, transparent 0%, #141413 70%);
  pointer-events: none;
}

@keyframes blobFloat1 {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  25% {
    transform: translate(80px, -60px) scale(1.08);
  }
  50% {
    transform: translate(-40px, 40px) scale(0.95);
  }
  75% {
    transform: translate(60px, 80px) scale(1.05);
  }
}

@keyframes blobFloat2 {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  33% {
    transform: translate(-100px, -40px) scale(1.12);
  }
  66% {
    transform: translate(50px, 60px) scale(0.92);
  }
}

@keyframes blobFloat3 {
  0%, 100% {
    transform: translate(-50%, -50%) scale(1);
  }
  50% {
    transform: translate(-50%, -50%) scale(1.15);
  }
}
</style>
