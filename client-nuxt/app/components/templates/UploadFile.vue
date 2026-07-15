<template>
  <Col>
  <BFormLabel for="peopleInputFile">
    {{ label }}
  </BFormLabel>
  <BInputGroup margin="b-3">
    <BFormFile id="peopleInputFile" :disabled="loading" :state="inputState" :multiple="isMultipleFiles"
      @change="handleFileChange" />
    <BInputGroupText for="peopleInputFile" @click="!loading && triggerUpload()"
      :style="{ cursor: loading ? 'not-allowed' : 'pointer' }">
      <span v-if="loading" class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>
      <i v-else class="bi bi-file-earmark-fill me-2"></i>
      {{ loading ? 'Enviando...' : 'Enviar' }}
    </BInputGroupText>
  </BInputGroup>
  <p v-if="error" class="text-danger small mt-1">{{ error }}</p>
  </Col>
</template>

<script setup lang="ts">
const props = defineProps<{
  isMultipleFiles: boolean
  loading: boolean // Recebido do componente pai
  error?: string | null // Recebido do componente pai para exibir erros de envio
}>()

const emit = defineEmits<{
  // Emite os arquivos físicos extraídos do input para o pai processar
  (e: 'upload', files: File[] | File): void
}>()

// Estado local apenas para gerenciar o que foi anexado no momento
const localFiles = ref<File[] | File | null>(props.isMultipleFiles ? [] : null)
const localError = ref<string | null>(null)

const label = computed(() => {
  return props.isMultipleFiles ? "Escolha os arquivos (múltiplos arquivos)" : "Escolha o arquivo (único arquivo)"
})

// O erro exibido prioriza o erro de envio do pai, senão mostra o local
const displayError = computed(() => props.error || localError.value)

const inputState = computed(() => {
  if (displayError.value) return false
  if (!localFiles.value) return null

  if (Array.isArray(localFiles.value)) {
    return localFiles.value.length > 0 ? true : null
  }

  return true
})

const handleFileChange = (event: Event) => {
  localError.value = null
  const input = event.target as HTMLInputElement

  if (!input.files || input.files.length === 0) {
    localFiles.value = props.isMultipleFiles ? [] : null
    return
  }

  const fileList = Array.from(input.files)
  // O "fileList[0] || null" remove a possibilidade de 'undefined' detectada pelo TS
  localFiles.value = props.isMultipleFiles ? fileList : (fileList[0] || null)
}

const triggerUpload = () => {
  if (!localFiles.value || (Array.isArray(localFiles.value) && localFiles.value.length === 0)) {
    localError.value = "Nenhum arquivo selecionado para envio."
    return
  }

  // Envia os arquivos capturados diretamente para o pai
  emit('upload', localFiles.value)
}
</script>
