<template>
  <Container>
    <Row v-show="person.id" class="g-4">
      <!-- Coluna Esquerda: Cadastro da Pessoa -->
      <Col col="12" md="5">
      <b-div text-alignment="center" class="mb-3">
        <img :src="person.photoUrl" width="120px" height="120px" class="rounded-circle shadow-sm" />
      </b-div>
      <FormsPersonForm :person="person" @save="fetchEdit" />
      </Col>
      <Col col="12" md="7">
      <b-div class="card p-3 shadow-sm mb-4">
        <b-div class="d-flex justify-content-between align-items-center mb-3">
          <h5 class="m-0 font-weight-bold text-secondary">Livros Vinculados</h5>
          <span class="badge bg-primary rounded-pill">
            {{ person.books?.length ?? 0 }} Livro(s)
          </span>
        </b-div>
        <TablesBooksTable :books="person.books" @remove="handleRemoveBookLink" />

        <b-div v-if="!person.books || person.books.length === 0" text-alignment="center" class="text-muted my-4 italic">
          Nenhum livro associado a este cadastro.
        </b-div>
      </b-div>
      <b-div class="books-search-header">
        <Row flex align-items="end" class="mb-3">
          <Col col="8">
          <TemplatesSearchItem />
          </Col>
          <Col col="4">
          <TemplatesPagable />
          </Col>
        </Row>
      </b-div>
      <b-div class="card p-3 shadow-sm mb-3">
        <b-div class="mb-3">
          <h6 class="m-0 font-weight-bold text-secondary">Acervo de Livros Disponíveis</h6>
        </b-div>

        <TablesSearchBooksTable :search-results="(booksList as any)" :linked-book-ids="linkedBookIds"
          @toggle="handleToggleBookRelationship" />

        <b-div v-if="!booksList || booksList.length === 0" text-alignment="center" class="text-muted my-4">
          Nenhum livro encontrado para os critérios informados.
        </b-div>
      </b-div>
      <TemplatesListPagination v-if="booksPage" :page="(booksPage as any)" :isSomeElements="isSomeBooks"
        :getPrevPage="getPrevBooksPage" :getNextPage="getNextBooksPage" />

      </Col>
    </Row>
  </Container>
</template>

<script lang="ts" setup>
import { Messages } from '~~/enums/Messages'
import type { Book } from '~~/types/Book'

definePageMeta({
  title: 'Editar pessoa',
  pageTitle: 'EDITAR PESSOA',
  middleware: ['auth', 'role'],
  roles: ['ADMIN', 'MANAGER']
})

const route = useRoute()
const personId = Number(route.params?.id)
const { toast, set, show } = useToast()

const peopleStore = useMyPeopleStore()
const { person, linkedBookIds } = storeToRefs(peopleStore)
const { findOne, getBooks, addBookToPerson, removeBookFromPerson, update } = peopleStore

const booksStore = useMyBooksStore()
const { books: booksList, page: booksPage, isSomeElements: isSomeBooks } = storeToRefs(booksStore)
const { pageable } = storeToRefs(booksStore)

// 3. Métodos que controlam o fluxo de paginação da Store de Livros de forma isolada
const getPrevBooksPage = () => {
  booksStore.getPrevPage()
}
const getNextBooksPage = () => {
  booksStore.getNextPage()
}

// Disparador centralizador de busca usado pelos contextos providos
async function executeBooksSearch() {
  if (booksStore.authorOrTitleSearch === "") {
    await booksStore.findAll()
  } else {
    await booksStore.findByAuthorOrTitle()
  }
}

provide('search_context', {
  data: computed({
    get: () => booksStore.authorOrTitleSearch,
    set: (val) => { booksStore.authorOrTitleSearch = val }
  }),
  pageable: pageable,
  find: executeBooksSearch,
  placeholder: 'Pesquise livros por título ou autor...'
})

provide('pagination_context', {
  pageable: pageable,
  findAll: executeBooksSearch
})

await useAsyncData('edit-person-catalogs', async () => {
  try {
    await findOne(personId)
    await getBooks(personId)

    booksStore.pageable.page = 0
    await booksStore.findAll()
  } catch (error) {
    if (import.meta.client) {
      await set({ title: Messages.ERROR, content: Messages.ERROR_NOT_FOUND, schema: 'error' })
      show()
    }
  }
  return true
})

onMounted(() => {
  if (toast.value.content && !toast.value.show) show()
})

async function handleToggleBookRelationship(payload: { book: Book, isChecked: boolean }) {
  const { book, isChecked } = payload
  if (!book?.id) return

  try {
    if (isChecked) {
      await addBookToPerson(personId, book)
      if (import.meta.client) {
        await set({ title: Messages.SUCCESS, content: `Livro vinculado com sucesso.`, schema: 'success' })
      }
    } else {
      await removeBookFromPerson(personId, book.id)
      if (import.meta.client) {
        await set({ title: Messages.SUCCESS, content: `Vínculo removido com sucesso.`, schema: 'success' })
      }
    }
    show()
  } catch (error) {
    if (import.meta.client) {
      await set({ title: Messages.ERROR, content: Messages.ERROR_SERVER, schema: 'error' })
      show()
    }
  }
}

async function handleRemoveBookLink(book: Book) {
  const bookId = book?.id;
  if (!bookId) return;

  const isRemove = confirm(`Deseja realmente remover este livro?\nTítulo: "${book.title.toUpperCase()}"`)
  if (!isRemove) return

  try {
    await removeBookFromPerson(personId, bookId);
    if (import.meta.client) {
      await set({ title: Messages.SUCCESS, content: 'Vínculo do livro removido.', schema: 'success' })
      show();
    }
  } catch (error) {
    if (import.meta.client) {
      await set({ title: Messages.ERROR, content: Messages.ERROR_SERVER, schema: 'error' })
      show();
    }
  }
}

async function fetchEdit() {
  try {
    const response = await update()
    if (response && import.meta.client) {
      await set({ title: Messages.SUCCESS, content: Messages.SUCCESS_ALTERED, schema: 'success' })
      show()
    }
  } catch (error) {
    if (import.meta.client) {
      await set({ title: Messages.ERROR, content: Messages.ERROR_SERVER, schema: 'error' })
      show()
    }
  }
}
</script>