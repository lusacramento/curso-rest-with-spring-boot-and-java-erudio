<template>
  <b-table hover bordered vertical-align="middle" responsive>
    <b-thead>
      <b-tr>
        <b-th scope="col" text-alignment="center">
          #
        </b-th>
        <b-th scope="col" text-alignment="center">
          Autor
        </b-th>
        <b-th scope="col" text-alignment="center">
          Data de Lançamento
        </b-th>
        <b-th scope="col" text-alignment="center">
          Preço
        </b-th>
        <b-th scope="col" text-alignment="center">
          Título
        </b-th>
        <b-th scope="col" text-alignment="center">
          Ações
        </b-th>
      </b-tr>
    </b-thead>
    <b-tbody>
      <b-tr v-for="book in books" :key="book.id">
        <b-th scope="row" text-alignment="center">
          {{ book.id }}
        </b-th>
        <b-td>{{ book.author }}</b-td>
        <b-td>{{ toBrazilDateFormat(book.launchDate) }}</b-td>
        <b-td>{{ book.price }}</b-td>
        <b-td text-alignment="center">{{ book.title }}</b-td>
        <b-td flex justify-content="evenly">
          <b-button color="outline-primary" icon="bi:pencil-square" @click.prevent="book.id && editBook(book.id)">
            Editar
          </b-button>
          <b-button color="outline-danger" icon="bi:trash" @click.prevent="emit('remove', book)"> Apagar
          </b-button>
        </b-td>
      </b-tr>
    </b-tbody>
  </b-table>
</template>

<script lang="ts" setup>
import type { Book } from '~~/types/Book';

const { toBrazilDateFormat } = useMyBooksStore()

const props = defineProps<{
  books: Book[] | undefined
}>()

const { push } = useRouter()
function editBook(id: number) {
  if (!id) return
  push(`/livro/editar/${id}`)
}

const emit = defineEmits<{
  (e: 'remove', book: Book): void,
}>()
</script>
