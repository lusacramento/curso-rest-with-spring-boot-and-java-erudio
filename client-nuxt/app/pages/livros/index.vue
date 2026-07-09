<template>
  <div>
    <TemplatesListHeader />
    <b-div text-alignment="center">
      <TablesBooksTable :books="books" @remove="removeBook" />
    </b-div>
  </div>
</template>

<script lang="ts" setup>
import { Messages } from '~~/enums/Messages'
import type { Book } from '~~/types/Book'

definePageMeta({
  pageTitle: 'LIVROS',
  middleware: ['auth']
})

const { findAll, remove } = useMyBooksStore()

const { toast, set, show } = useToast()

await useAsyncData('fetch-books', async () => {
  await findAll()
  return true
})

const { books, isSomeElements, pageable } = storeToRefs(useMyBooksStore())

onMounted(() => {
  if (toast.value.content && !toast.value.show) show()
})

async function removeBook(book: Book) {
  if (!book.id) return

  const isConfirm = confirm(`Deseja realmente apagar a livro "${book.title} de ${book.author}" ?\nApós confirmar, o dado será perdido permanentemente!`)
  if (isConfirm) {
    try {
      const response = await remove(book.id, book._links.delete)
      if (response) {
        await set({ title: Messages.SUCCESS, content: Messages.SUCCESS_DELETED, schema: 'success' })
        show()
      }
    } catch (error: any) {
      const message = error.message as string
      if (message.includes('404')) {
        await set({ title: Messages.ERROR, content: Messages.ERROR_NOT_FOUND, schema: 'error' })
        show()
        return
      }

      await set({ title: Messages.ERROR, content: Messages.ERROR_DELETED, schema: 'error' })
      show()
    }
  }
}

provide('pagination_context', {
  pageable, // Passa a referência reativa da propriedade
  findAll: findAll
})
</script>

<style scoped>
span {
  font-size: larger;
  font-weight: bold;
}
</style>
