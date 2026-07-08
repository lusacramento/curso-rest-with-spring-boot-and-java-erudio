<template>
  <Container>
    <Row v-show="person.id">
      <Col col=12>
      <b-div text-alignment="center">
        <img :src="person.photoUrl" width="150px" height="150px" />
      </b-div>
      </Col>
      <Col>
      <PeopleForm :person="person" @save="fetchEdit" />
      </Col>
    </Row>

  </Container>
</template>

<script lang="ts" setup>
import { Messages } from '~~/enums/Messages'

definePageMeta({
  title: 'Editar pessoa',
  pageTitle: 'EDITAR PESSOA',
  middleware: ['auth']
})

const { params } = useRoute()

const { toast, set, show } = useToast()

const { findOne } = useMyPeopleStore()
await useAsyncData('edit-person', async () => {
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
    const response = await useMyPeopleStore().update()

    if (response) {
      await set({ title: Messages.SUCCESS, content: Messages.SUCCESS_ALTERED, schema: 'success' })
      show()
    }
  } catch (error) {
    await set({ title: Messages.ERROR, content: Messages.ERROR_SERVER, schema: 'error' })
    show()
  }
}

const { person } = useMyPeopleStore()
</script>