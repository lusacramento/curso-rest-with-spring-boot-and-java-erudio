<template>
  <Container>
    <Row v-show="book.id">
      <Col>
      <FormsBookForm :book="book" @save="fetchEdit" />
      </Col>
    </Row>

  </Container>
</template>

<script lang="ts" setup>
import { Messages } from '~~/enums/Messages'

definePageMeta({
  title: 'Editar Livro',
  pageTitle: 'EDITAR LIVRO',
  middleware: ['auth', 'role'],
  roles: ['ADMIN', 'MANAGER']
})

const { params } = useRoute()

const { toast, set, show } = useToast()

const { findOne } = useMyBooksStore()
await useAsyncData('edit-book', async () => {
  try {
    await findOne(Number(params?.id))
  } catch (error) {
    await set({ title: Messages.ERROR, content: Messages.ERROR_NOT_FOUND, schema: 'error' })
    show()
  }

  return true
})

onMounted(() => {
  if (toast.value.content && !toast.value.show) show()
})

async function fetchEdit() {
  try {
    const response = await update()

    if (response) {
      await set({ title: Messages.SUCCESS, content: Messages.SUCCESS_ALTERED, schema: 'success' })
      show()
    }
  } catch (error) {
    await set({ title: Messages.ERROR, content: Messages.ERROR_SERVER, schema: 'error' })
    show()
  }
}

const { book, update } = useMyBooksStore()
</script>