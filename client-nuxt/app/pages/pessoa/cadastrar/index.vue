<template>
  <Container>
    <Row v-show="person">
      <Col>
      <FormsPersonForm :person="person" @save="fetchSave" />
      </Col>
    </Row>

  </Container>
</template>

<script lang="ts" setup>
import { Messages } from '~~/enums/Messages'

definePageMeta({
  title: 'Cadastrar pessoa',
  pageTitle: 'CADASTRAR PESSOA',
  middleware: ['auth', 'role'],
  roles: ['ADMIN', 'MANAGER']
})

const { resetPersonToDefaultValues, create } = useMyPeopleStore()
const { person } = storeToRefs(useMyPeopleStore())

const { set, show } = useToast()

onBeforeMount(() => {
  resetPersonToDefaultValues()
})

async function fetchSave() {
  try {
    const response = await create()

    if (response) {
      await set({ title: Messages.SUCCESS, content: Messages.SUCCESS_CREATED, schema: 'success' })
      useRouter().push('/pessoas')
    }
  } catch (error) {
    await set({ title: Messages.ERROR, content: Messages.ERROR_SERVER, schema: 'error' })
    show()
  }
}
</script>