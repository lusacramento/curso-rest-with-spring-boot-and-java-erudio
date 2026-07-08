<template>
  <div>
    <PeopleTable :people="people" @remove="removePerson" />
  </div>
</template>

<script lang="ts" setup>
definePageMeta({
  pageTitle: 'PESSOAS',
  middleware: ['auth']
})

const { findAll } = useMyPeopleStore()
import { Messages } from '~~/enums/Messages'
import type { Person } from '~~/types/Person'

await useAsyncData('fetch-people', async () => {
  await findAll()
  return true
})

const { people } = storeToRefs(useMyPeopleStore())

const { remove } = useMyPeopleStore()
const { set, show } = useToast()

async function removePerson(person: Person) {
  if (!person.id) return

  const isConfirm = confirm(`Deseja realmente apagar o usuário "${person.firstName} ${person.lastName}" ?\nApós confirmar, o dado será perdido permanentemente!`)
  if (isConfirm) {
    try {
      const response = await remove(person.id, person._links.delete)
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
</script>
