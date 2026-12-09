<template>
  <Container>
    <Row v-show="book">
      <Col>
      <FormsBookForm :book="book" @save="fetchSave" />
      </Col>
    </Row>

  </Container>
</template>

<script lang="ts" setup>
import { Messages } from '~~/enums/Messages'

definePageMeta({
  title: 'Cadastrar livro',
  pageTitle: 'CADASTRAR LIVRO',
  middleware: ['auth', 'role'],
  roles: ['ADMIN', 'MANAGER']
})

const { resetBookToDefaultValues, create } = useMyBooksStore()
const { book } = storeToRefs(useMyBooksStore())

const { set, show } = useToast()

onBeforeMount(() => {
  resetBookToDefaultValues()
})

async function fetchSave() {
  try {
    const response = await create()

    if (response) {
      await set({ title: Messages.SUCCESS, content: Messages.SUCCESS_CREATED, schema: 'success' })
      useRouter().push('/livros')
    }
  } catch (error) {
    await set({ title: Messages.ERROR, content: Messages.ERROR_SERVER, schema: 'error' })
    show()
  }
}
</script>