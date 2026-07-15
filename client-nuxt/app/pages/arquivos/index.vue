<template>
  <div>
    <Container>
      <Row margin="b-3">
        <Col>
        <hr>
        <h2>Enviar um arquivo para o servidor</h2>
        </Col>
      </Row>
      <Row>
        <Col>
        <p>Obs.: <u>Máximo <b>10MB</b> por Arquivo</u></p>
        </Col>
        <Col>
        <BFormCheckLabel>Tipo de acesso:</BFormCheckLabel>

        <BFormCheck>
          <BFormCheckInput v-model="radioSingleValue" value="private" type="radio" />
          <BFormCheckLabel>Privado</BFormCheckLabel>
        </BFormCheck>
        <BFormCheck>
          <BFormCheckInput v-model="radioSingleValue" value="public" type="radio" />
          <BFormCheckLabel>Público</BFormCheckLabel>
        </BFormCheck>
        </Col>
        <Col>
        <!-- Corrigido de "-access-type" para "access-type" e adicionado o ouvinte @success -->
        <TemplatesUploadFile :is-multiple-files="false" :access-type="radioSingleValue"
          @success="getFiles(radioSingleValue)" />
        </Col>
      </Row>
      <Row margin="b-3">
        <Col>
        <hr>
        <h2>Enviar múltiplos arquivos para o servidor</h2>
        </Col>
      </Row>
      <Row>
        <Col>
        <p>Tipos aceitos:</p>
        <p>Obs.: <u>Máximo <b>10MB</b> por Arquivo</u></p>
        </Col>
        <Col>
        <BFormCheckLabel>Tipo de acesso:</BFormCheckLabel>
        <BFormCheck>
          <BFormCheckInput v-model="radioMultipleValue" value="private" type="radio" />
          <BFormCheckLabel>Privado</BFormCheckLabel>
        </BFormCheck>
        <BFormCheck>
          <BFormCheckInput v-model="radioMultipleValue" value="public" type="radio" />
          <BFormCheckLabel>Público</BFormCheckLabel>
        </BFormCheck>
        </Col>
        <Col>
        <!-- Corrigido de "-access-type" para "access-type" e adicionado o ouvinte @success -->
        <TemplatesUploadFile :is-multiple-files="true" :access-type="radioMultipleValue"
          @success="getFiles(radioMultipleValue)" />
        </Col>
      </Row>
      <hr>

      <Row>
        <Col>
        <h4>Arquivos Privados</h4>
        <TablesFileTable :files="privateFiles" @download="download" @remove="remove" />
        </Col>
      </Row>
      <Row>
        <Col>
        <h4>Arquivos Públicos</h4>
        <TablesFileTable :files="publicFiles" @download="download" @remove="remove" />
        </Col>
      </Row>
    </Container>
  </div>
</template>

<script lang="ts" setup>
import { FileTypes } from '~~/enums/FileTypes';
import { Messages } from '~~/enums/Messages';
import type { File } from '~~/types/File'

definePageMeta({
  title: 'Arquivos',
  pageTitle: 'ARQUIVOS',
  middleware: ['auth']
})

const privateFiles = ref([]) as Ref<File[]>
const publicFiles = ref([]) as Ref<File[]>

const { set, show } = useToast()

const radioSingleValue = ref<'private' | 'public'>('private')
const radioMultipleValue = ref<'private' | 'public'>('private')

onBeforeMount(async () => {
  await getFiles('public')
  await getFiles('private')
})

async function getFiles(typeAccess: 'private' | 'public') {
  const { credentials } = useMyUserStore()
  if (!credentials.idUser) return

  const { file, getFetchOptions } = useRoutesApi()

  const url = typeAccess === 'private'
    ? `${file.getPrivateFiles(credentials.idUser)}`
    : `${file.getPublicFiles}`

  try {
    const response = await $fetch<File[]>(url, getFetchOptions('GET', undefined, FileTypes.JSON))

    typeAccess === 'private'
      ? privateFiles.value = response
      : publicFiles.value = response
  } catch (error: any) {
    set({ title: Messages.ERROR, content: Messages.ERROR_SERVER, schema: 'error' })
    show()
    console.error("Erro completo do servidor:", error.response?._data || error);
  }
}

async function download(url: string) {
  // --- FUNÇÕES INTERNAS DE SUPORTE ---
  const extractFileName = (targetUrl: string): string => {
    const urlWithoutParams = targetUrl.split('?')[0] ?? '';
    return urlWithoutParams.split('/').pop() || 'arquivo';
  };

  const getExtension = (fileName: string): string => {
    return fileName.split('.').pop()?.toLowerCase() || '';
  };

  const openInNewTab = (blobUrl: string): void => {
    window.open(blobUrl, "_blank");
    setTimeout(() => window.URL.revokeObjectURL(blobUrl), 1000);
  };

  const triggerDownload = (blobUrl: string, fileName: string): void => {
    const link = document.createElement('a');
    link.href = blobUrl;
    link.download = fileName;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    window.URL.revokeObjectURL(blobUrl);
  };

  // --- FLUXO PRINCIPAL ---
  const { getFetchOptions } = useRoutesApi();
  const fileName = extractFileName(url);
  const fileExtension = getExtension(fileName);

  try {
    const fetchOptions = {
      ...getFetchOptions("GET", undefined, FileTypes.ALL),
      responseType: 'blob' as const // <--- CORREÇÃO: Garante o retorno do formato Blob bruto
    };
    const response = await $fetch<Blob>(
      url,
      fetchOptions
    );

    if (!import.meta.client) return;

    const blobUrl = window.URL.createObjectURL(response);

    if (fileExtension === 'pdf') {
      openInNewTab(blobUrl);
      return;
    }

    triggerDownload(blobUrl, fileName);

  } catch (error: any) {
    const errorMessage = error.message || 'Erro ao baixar arquivo.';
    await set({ title: Messages.ERROR, content: errorMessage, schema: 'error' });
    show();
  }
}


async function remove(fileName: string) {
  const isConfirm = confirm(`Deseja realmente apagar o arquivo "${fileName}" ?`)

  if (!isConfirm) return

  const { credentials } = useMyUserStore()
  if (!credentials.idUser) return

  const { file, getFetchOptions } = useRoutesApi()
  const url = file.deleteFiles(credentials.idUser, fileName)

  try {
    await $fetch(url, getFetchOptions('DELETE'))

    await set({ title: Messages.SUCCESS, content: Messages.SUCCESS_DELETED, schema: 'success' })
    show()
  } catch (error: any) {
    const errorMessage = error?.data?.message as string
    if (errorMessage.includes('Acesso negado')) {
      await set({ title: Messages.ERROR, content: errorMessage, schema: 'error' })
      show()
      return
    }

    await set({ title: Messages.ERROR, content: Messages.ERROR_DELETED, schema: 'error' })
    show()
  } finally {
    await getFiles('public')
    await getFiles('private')
  }
}
</script>
