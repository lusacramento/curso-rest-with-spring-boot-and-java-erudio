<template>
  <Col>
  <BFormLabel for="peopleInputFile">
    {{ label }}
  </BFormLabel>
  <BInputGroup margin="b-3">
    <BFormFile id="peopleInputFile" :disabled="loading" :state="inputState" :multiple="isMultipleFiles"
      @change="handleUpload" />
    <BInputGroupText for="peopleInputFile" @click="!loading && uploadFile()"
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
import { computed } from 'vue'
import { Messages } from '~~/enums/Messages';

const props = defineProps<{
  isMultipleFiles: boolean
  accessType: 'private' | 'public'
}>()

const emit = defineEmits<{
  (e: 'success'): void
}>()

const label = computed(() => {
  return props.isMultipleFiles ? "Escolha os arquivos" : "Escolha o arquivo"
})

const { set, show } = useToast()

const {
  files,
  loading,
  error,
  handleUpload,
  submitFiles
} = useFileUpload({
  multiple: () => props.isMultipleFiles,
  accessType: () => props.accessType
})

// Computada que substitui a expressão complexa do template e resolve o erro do TS
const inputState = computed(() => {
  if (error.value) return false;
  if (!files.value) return null;

  if (Array.isArray(files.value)) {
    return files.value.length > 0 ? true : null;
  }

  return true;
});

async function uploadFile() {
  try {
    await submitFiles()

    await set({ title: Messages.SUCCESS, content: 'Upload realizado com sucesso!', schema: 'success' })
    show()

    emit('success')
  } catch (err) {
    await set({ title: Messages.ERROR, content: error.value || 'Erro ao fazer upload.', schema: 'error' })
    show()
  }
}
</script>
