<template>
  <!-- O contêiner de Toasts do Bootstrap lida com o empilhamento e fixação na tela -->
  <div class="toast-container position-fixed bottom-0 end-0 p-3" style="z-index: 1080">
    <!-- A classe 'show' dinâmica dita se o bootstrap exibe ou esconde o elemento visualmente -->
    <div :id="id" class="toast" :class="{ 'show': toast.show, [`text-bg-${toast.backgroundColor}`]: true }" role="alert"
      aria-live="assertive" aria-atomic="true">
      <div class="toast-header" :class="{ 'text-dark': toast.backgroundColor === 'warning' }">
        <strong class="me-auto">{{ toast.headerText }}</strong>
        <small>Fecha em {{ countdown }}s</small>
        <button type="button" class="btn-close" @click="closeToast" aria-label="Close"></button>
      </div>
      <div class="toast-body breaked-line" :class="`text-${toast.text}`">
        {{ toast.bodyText }}
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { useToast } from '~/composables/toast'

defineProps<{
  id: string,
}>()

const { toast, countdown, clearActiveTimers, closeToast } = useToast()

onBeforeUnmount(() => {
  clearActiveTimers()
})
</script>
<style scoped>
.breaked-line {
  white-space: pre-line;
}
</style>
