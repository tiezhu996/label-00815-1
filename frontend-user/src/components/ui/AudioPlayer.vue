<template>
  <div class="audio-player" :class="{ playing: isPlaying }">
    <!-- Play / Pause -->
    <button class="play-btn" @click="togglePlay" :disabled="!canPlay">
      <el-icon :size="24" v-if="!isPlaying"><VideoPlay /></el-icon>
      <el-icon :size="24" v-else><VideoPause /></el-icon>
    </button>

    <!-- Progress Area -->
    <div class="progress-area">
      <!-- Time display -->
      <div class="time-display">
        <span class="current-time">{{ formatTime(currentTime) }}</span>
        <span class="separator">/</span>
        <span class="duration-time">{{ formatTime(duration) }}</span>
      </div>

      <!-- Progress Bar -->
      <div class="progress-bar-wrap" ref="progressBarRef" @click="seekTo" @mousedown="startDrag">
        <div class="progress-track">
          <div class="progress-buffered" :style="{ width: bufferedPercent + '%' }"></div>
          <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
          <div
            class="progress-thumb"
            :style="{ left: progressPercent + '%' }"
          ></div>
        </div>
      </div>
    </div>

    <!-- Volume Control -->
    <div class="volume-control">
      <button class="volume-btn" @click="toggleMute">
        <el-icon :size="18" v-if="isMuted || volume === 0"><Mute /></el-icon>
        <el-icon :size="18" v-else-if="volume < 0.5"><Microphone /></el-icon>
        <el-icon :size="18" v-else><Microphone /></el-icon>
      </button>
      <div class="volume-slider-wrap">
        <el-slider
          v-model="volumePercent"
          :min="0"
          :max="100"
          :show-tooltip="false"
          size="small"
          @input="handleVolumeChange"
          class="volume-slider"
        />
      </div>
    </div>

    <!-- Speed -->
    <el-dropdown trigger="click" @command="changeSpeed">
      <button class="speed-btn">
        {{ playbackRate }}x
      </button>
      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item v-for="rate in speedOptions" :key="rate" :command="rate" :class="{ active: playbackRate === rate }">
            {{ rate }}x
          </el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>

    <!-- Hidden Audio Element -->
    <audio
      ref="audioRef"
      :src="src"
      preload="metadata"
      @loadedmetadata="handleLoadedMetadata"
      @timeupdate="handleTimeUpdate"
      @ended="handleEnded"
      @canplay="handleCanPlay"
      @progress="handleProgress"
      @error="handleError"
    ></audio>
  </div>
</template>

<script setup>
import { ref, computed, onBeforeUnmount, watch } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  src: { type: String, required: true },
})

const emit = defineEmits(['ended', 'timeupdate'])

const audioRef = ref(null)
const isPlaying = ref(false)
const canPlay = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const volume = ref(0.8)
const isMuted = ref(false)
const buffered = ref(0)
const playbackRate = ref(1)
const isDragging = ref(false)

const speedOptions = [0.5, 0.75, 1, 1.25, 1.5, 2]

const progressPercent = computed(() => {
  if (duration.value === 0) return 0
  return (currentTime.value / duration.value) * 100
})

const bufferedPercent = computed(() => {
  if (duration.value === 0) return 0
  return (buffered.value / duration.value) * 100
})

const volumePercent = ref(80)

function formatTime(seconds) {
  if (!seconds || isNaN(seconds)) return '0:00'
  const min = Math.floor(seconds / 60)
  const sec = Math.floor(seconds % 60)
  return `${min}:${String(sec).padStart(2, '0')}`
}

function togglePlay() {
  if (!audioRef.value) return
  if (isPlaying.value) {
    audioRef.value.pause()
    isPlaying.value = false
  } else {
    audioRef.value.play().catch(() => {
      ElMessage.warning('无法播放音频，请检查音频文件')
    })
    isPlaying.value = true
  }
}

function toggleMute() {
  if (!audioRef.value) return
  isMuted.value = !isMuted.value
  audioRef.value.muted = isMuted.value
}

function handleVolumeChange(val) {
  volume.value = val / 100
  if (audioRef.value) {
    audioRef.value.volume = volume.value
    isMuted.value = volume.value === 0
  }
}

function changeSpeed(rate) {
  playbackRate.value = rate
  if (audioRef.value) {
    audioRef.value.playbackRate = rate
  }
}

const progressBarRef = ref(null)

function seekTo(e) {
  if (!audioRef.value || !progressBarRef.value) return
  const rect = progressBarRef.value.getBoundingClientRect()
  const percent = Math.max(0, Math.min(1, (e.clientX - rect.left) / rect.width))
  audioRef.value.currentTime = percent * duration.value
}

function startDrag(e) {
  isDragging.value = true
  const onMove = (ev) => {
    if (!progressBarRef.value || !audioRef.value) return
    const rect = progressBarRef.value.getBoundingClientRect()
    const percent = Math.max(0, Math.min(1, (ev.clientX - rect.left) / rect.width))
    currentTime.value = percent * duration.value
  }
  const onUp = (ev) => {
    isDragging.value = false
    if (progressBarRef.value && audioRef.value) {
      const rect = progressBarRef.value.getBoundingClientRect()
      const percent = Math.max(0, Math.min(1, (ev.clientX - rect.left) / rect.width))
      audioRef.value.currentTime = percent * duration.value
    }
    document.removeEventListener('mousemove', onMove)
    document.removeEventListener('mouseup', onUp)
  }
  document.addEventListener('mousemove', onMove)
  document.addEventListener('mouseup', onUp)
}

function handleLoadedMetadata() {
  if (audioRef.value) {
    duration.value = audioRef.value.duration || 0
  }
}

function handleTimeUpdate() {
  if (!isDragging.value && audioRef.value) {
    currentTime.value = audioRef.value.currentTime || 0
    emit('timeupdate', {
      currentTime: currentTime.value,
      duration: duration.value,
    })
  }
}

function handleEnded() {
  isPlaying.value = false
  emit('ended')
}

function handleCanPlay() {
  canPlay.value = true
}

function handleProgress() {
  if (audioRef.value && audioRef.value.buffered.length > 0) {
    buffered.value = audioRef.value.buffered.end(audioRef.value.buffered.length - 1)
  }
}

function handleError() {
  canPlay.value = false
  ElMessage.error('音频加载失败')
}

watch(() => props.src, () => {
  isPlaying.value = false
  currentTime.value = 0
  duration.value = 0
  canPlay.value = false
})

onBeforeUnmount(() => {
  if (audioRef.value) {
    audioRef.value.pause()
  }
})
</script>

<style scoped>
.audio-player {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-xl);
  padding: var(--space-4) var(--space-5);
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-base);
}

.audio-player.playing {
  border-color: var(--color-secondary-lighter);
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.08), var(--shadow-sm);
}

/* Play Button */
.play-btn {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-full);
  border: none;
  background: linear-gradient(135deg, var(--color-secondary), var(--color-secondary-dark));
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all var(--transition-base);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

.play-btn:hover {
  transform: scale(1.08);
  box-shadow: 0 6px 16px rgba(59, 130, 246, 0.4);
}

.play-btn:active {
  transform: scale(0.95);
}

.play-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

/* Progress Area */
.progress-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
  min-width: 0;
}

.time-display {
  display: flex;
  align-items: center;
  gap: var(--space-1);
  font-size: var(--text-xs);
  font-family: var(--font-mono);
  color: var(--text-tertiary);
}

.current-time {
  color: var(--text-primary);
  font-weight: var(--font-medium);
}

/* Progress Bar */
.progress-bar-wrap {
  position: relative;
  cursor: pointer;
  padding: 6px 0;
}

.progress-track {
  position: relative;
  height: 6px;
  background: var(--color-neutral-200);
  border-radius: 3px;
  overflow: visible;
}

.progress-buffered {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background: var(--color-neutral-300);
  border-radius: 3px;
  transition: width 100ms linear;
}

.progress-fill {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background: linear-gradient(90deg, var(--color-secondary), var(--color-secondary-light));
  border-radius: 3px;
  transition: width 100ms linear;
}

.progress-thumb {
  position: absolute;
  top: 50%;
  width: 14px;
  height: 14px;
  border-radius: var(--radius-full);
  background: var(--color-secondary);
  border: 2px solid white;
  box-shadow: 0 2px 6px rgba(59, 130, 246, 0.3);
  transform: translate(-50%, -50%);
  transition: transform var(--transition-fast);
  z-index: 1;
}

.progress-bar-wrap:hover .progress-thumb {
  transform: translate(-50%, -50%) scale(1.3);
}

/* Volume */
.volume-control {
  display: flex;
  align-items: center;
  gap: var(--space-1);
  flex-shrink: 0;
}

.volume-btn {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-md);
  border: none;
  background: transparent;
  color: var(--text-secondary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-fast);
}

.volume-btn:hover {
  background: var(--color-neutral-100);
  color: var(--text-primary);
}

.volume-slider-wrap {
  width: 80px;
}

.volume-slider :deep(.el-slider__runway) {
  height: 4px;
  background: var(--color-neutral-200);
}

.volume-slider :deep(.el-slider__bar) {
  height: 4px;
  background: var(--color-secondary);
}

.volume-slider :deep(.el-slider__button-wrapper) {
  top: -16px;
}

.volume-slider :deep(.el-slider__button) {
  width: 12px;
  height: 12px;
  border-color: var(--color-secondary);
}

/* Speed */
.speed-btn {
  padding: var(--space-1) var(--space-2);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-default);
  background: var(--bg-surface);
  color: var(--text-secondary);
  font-size: var(--text-xs);
  font-weight: var(--font-semibold);
  cursor: pointer;
  transition: all var(--transition-fast);
  flex-shrink: 0;
}

.speed-btn:hover {
  border-color: var(--color-secondary);
  color: var(--color-secondary);
}

@media (max-width: 768px) {
  .audio-player {
    flex-wrap: wrap;
    padding: var(--space-3);
    gap: var(--space-3);
  }

  .progress-area {
    order: 3;
    width: 100%;
    flex-basis: 100%;
  }

  .volume-control {
    order: 2;
  }

  .volume-slider-wrap {
    width: 60px;
  }
}
</style>
