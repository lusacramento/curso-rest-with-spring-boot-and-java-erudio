<template>
  <b-table hover bordered vertical-align="middle" responsive class="m-0">
    <b-thead>
      <b-tr>
        <b-th scope="col" text-alignment="center" style="width: 80px;">
          Vínculo
        </b-th>
        <b-th scope="col" text-alignment="center" style="width: 60px;">
          #
        </b-th>
        <b-th scope="col" text-alignment="center">
          Título
        </b-th>
        <b-th scope="col" text-alignment="center">
          Autor
        </b-th>
      </b-tr>
    </b-thead>
    <b-tbody>
      <b-tr v-for="book in searchResults" :key="book.id"
        :class="{ 'table-success-bg': book.id !== undefined && linkedBookIds.has(book.id) }"
        :checked="book.id !== undefined && linkedBookIds.has(book.id)">
        <!-- Coluna com o Checkbox de Vinculação Reativa -->
        <b-td text-alignment="center">
          <input type="checkbox" :id="`chk-book-${book.id}`"
            :checked="book.id !== undefined && linkedBookIds.has(book.id)"
            @change="handleCheckboxToggle(book, ($event.target as HTMLInputElement).checked)"
            class="form-check-input cursor-pointer shadow-sm" style="transform: scale(1.1);" />
        </b-td>
        <b-th scope="row" text-alignment="center">
          {{ book.id }}
        </b-th>
        <b-td class="font-weight-medium">
          <label :for="`chk-book-${book.id}`" class="cursor-pointer d-block m-0 py-1 w-100">
            {{ book.title }}
          </label>
        </b-td>
        <b-td>
          <label :for="`chk-book-${book.id}`" class="cursor-pointer d-block m-0 py-1 w-100">
            {{ book.author }}
          </label>
        </b-td>
      </b-tr>
    </b-tbody>
  </b-table>
</template>

<script lang="ts" setup>
import type { Book } from '~~/types/Book';

defineProps<{
  searchResults: Book[],
  linkedBookIds: Set<number>
}>()

const emit = defineEmits<{
  (e: 'toggle', payload: { book: Book, isChecked: boolean }): void
}>()

function handleCheckboxToggle(book: Book, isChecked: boolean) {
  emit('toggle', { book, isChecked })
}
</script>

<style scoped>
.table-success-bg {
  background-color: rgba(25, 135, 84, 0.06) !important;
  transition: background-color 0.2s ease;
}

.cursor-pointer {
  cursor: pointer;
}
</style>
