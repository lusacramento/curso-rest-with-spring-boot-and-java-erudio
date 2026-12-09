<template>
  <b-table hover bordered vertical-align="middle" responsive>
    <b-thead>
      <b-tr>
        <b-th scope="col" text-alignment="center">
          Nome
        </b-th>
        <b-th scope="col" text-alignment="center">
          Link
        </b-th>
        <b-th scope="col" text-alignment="center">
          Tipo
        </b-th>
        <b-th scope="col" text-alignment="center">
          Tamanho
        </b-th>
        <b-th scope="col" text-alignment="center">
          Ações
        </b-th>
      </b-tr>
    </b-thead>
    <b-tbody>
      <b-tr v-for="file in files" :key="file.id">
        <b-th scope="row" text-alignment="center" class="download-item"
          @click.prevent="emit('download', file.fileDownloadUri)">
          {{ file.fileName }}
        </b-th>
        <b-td class="download-item" @click.prevent="emit('download', file.fileDownloadUri)">{{ file.fileDownloadUri
          }}</b-td>
        <b-td>{{ file.fileType }}</b-td>
        <b-td text-alignment="center">{{ file.size }} Bytes</b-td>
        <b-td flex justify-content="evenly">
          <b-button color="outline-danger" icon="bi:trash" @click.prevent="emit('remove', file.fileName)"> Apagar
          </b-button>
        </b-td>
      </b-tr>
    </b-tbody>
  </b-table>
</template>

<script lang="ts" setup>
import type { File } from '~~/types/File';

// const { toBrazilDateFormat } = useMyBooksStore()

const props = defineProps<{
  files: File[] | undefined
}>()

const { push } = useRouter()

const emit = defineEmits<{
  (e: 'download', uri: string): void
  (e: 'remove', fileName: string): void,
}>()
</script>

<style scoped>
.download-item {
  cursor: pointer;
}
</style>
