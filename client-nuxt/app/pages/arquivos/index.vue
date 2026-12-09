<template>
  <Container type="fluid">
    <!-- Seletor de Acesso Unificado (Controla toda a tela) -->
    <Row margin="b-3">
      <Col>
      <BFormCheckLabel class="fw-bold">Tipo de acesso para os envios:</BFormCheckLabel>
      <div class="d-flex gap-3 mt-1">
        <BFormCheck>
          <BFormCheckInput v-model="radioValue" value="private" type="radio" id="accessPrivate" />
          <BFormCheckLabel for="accessPrivate">Privado (Sua pasta pessoal)</BFormCheckLabel>
        </BFormCheck>
        <BFormCheck>
          <BFormCheckInput v-model="radioValue" value="public" type="radio" id="accessPublic" />
          <BFormCheckLabel for="accessPublic">Público (Pasta compartilhada)</BFormCheckLabel>
        </BFormCheck>
      </div>
      <hr>
      </Col>
    </Row>

    <!-- Seção 1: Enviar Arquivo Único -->
    <Row margin="b-3">
      <Col>
      <h2>Enviar um arquivo para o servidor</h2>
      <p>Obs.: <u>Máximo <b>10MB</b> por Arquivo</u></p>
      </Col>
      <Col>
      <TemplatesUploadFile :is-multiple-files="false" :loading="loadingUpload" :error="uploadError"
        @upload="(files) => handleExecuteUpload(files, radioValue)" />
      </Col>
    </Row>
    <hr>

    <!-- Seção 2: Enviar Múltiplos Arquivos -->
    <Row margin="b-3">
      <Col>
      <h2>Enviar múltiplos arquivos para o servidor</h2>
      <p>Obs.: <u>Máximo <b>10MB</b> por Arquivo</u></p>
      </Col>
      <Col>
      <TemplatesUploadFile :is-multiple-files="true" :loading="loadingUpload" :error="uploadError"
        @upload="(files) => handleExecuteUpload(files, radioValue)" />
      </Col>
    </Row>
    <hr>

    <!-- Seção 3: Tabelas de Listagem -->
    <Row margin="b-3">
      <Col>
      <h4>Arquivos Privados</h4>
      <TablesFileTable :files="privateFiles" @download="downloadFile" @remove="removeFile" />
      </Col>
    </Row>
    <Row margin="b-3">
      <Col>
      <h4>Arquivos Públicos</h4>
      <TablesFileTable :files="publicFiles" @download="downloadFile" @remove="removeFile" />
      </Col>
    </Row>
  </Container>
</template>

<script lang="ts" setup>
import { Messages } from '~~/enums/Messages'

definePageMeta({
  title: 'Arquivos',
  pageTitle: 'ARQUIVOS',
  middleware: ['auth', 'role'],
  roles: ['ADMIN', 'MANAGER']
})

// Unificado: Apenas uma variável controla o estado de acesso na tela
const radioValue = ref<'private' | 'public'>('private')

const { set, show } = useToast()

const {
  privateFiles,
  publicFiles,
  loadingUpload,
  uploadError,
  getFiles,
  refreshAllFiles,
  removeFile,
  downloadFile,
  submitFiles
} = useFileManagement()

onBeforeMount(async () => {
  await refreshAllFiles()
})

async function handleExecuteUpload(files: File | File[], accessType: 'private' | 'public') {
  try {
    await submitFiles(files, accessType)

    await set({ title: Messages.SUCCESS, content: 'Upload realizado com sucesso!', schema: 'success' })
    show()

    // Recarrega apenas a lista que foi modificada
    await getFiles(accessType)
  } catch (err) {
    await set({ title: Messages.ERROR, content: uploadError.value || 'Erro ao fazer upload.', schema: 'error' })
    show()
  }
}
</script>
