<template>
  <div>
    <TemplatesListHeader />
    <b-div v-if="!isSomeElements" text-alignment="center" margin="5">
      <span>Não foram encontrados registros</span>
    </b-div>
    <b-div v-else text-alignment="center">
      <TablesPeopleTable :people="people" @remove="removePerson" @disable="disablePerson" @report="getReport" />
      <TemplatesListPagination v-if="page" :page="page" :is-some-elements="isSomeElements" :get-prev-page="getPrevPage"
        :get-next-page="getNextPage" />
      <TemplatesExportPage margin="y-2" @export="exportPage" />
    </b-div>
  </div>
</template>

<script lang="ts" setup>
definePageMeta({
  pageTitle: 'PESSOAS',
  middleware: ['auth']
})

const { findAll } = useMyPeopleStore()
import { FileTypes } from '~~/enums/FileTypes'
import { Messages } from '~~/enums/Messages'
import type { Person } from '~~/types/Person'

await useAsyncData('fetch-people', async () => {
  await findAll()
  return true
})

const { people, firstNameSearch, isSomeElements, pageable, page } = storeToRefs(useMyPeopleStore())

const { remove, disable, getPrevPage, getNextPage, findByName } = useMyPeopleStore()
const { toast, set, show } = useToast()

onMounted(() => {
  if (toast.value.content && !toast.value.show) show()
})

onBeforeRouteLeave(() => {
  firstNameSearch.value = ''
})

async function removePerson(person: Person) {
  if (!person.id) return

  const isConfirm = confirm(`Deseja realmente apagar a pessoa "${person.firstName} ${person.lastName}" ?\nApós confirmar, o dado será perdido permanentemente!`)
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

async function getReport(person: Person) {
  if (person.id)
    try {
      await useMyPeopleStore().getReport(person.id)
    } catch (error) {
      if (error)
        await set({ title: Messages.ERROR, content: Messages.ERROR_REPORT, schema: 'error' })
      show()
    }
}

async function exportPage() {
  try {
    await useMyPeopleStore().exportPage(FileTypes.PDF)
  } catch (error) {
    if (error)
      await set({ title: Messages.ERROR, content: Messages.ERROR_REPORT, schema: 'error' })
    show()
  }
}

async function disablePerson(person: Person) {
  if (!person.id) return

  const isConfirm = confirm(`Deseja desabilitar a pessoa "${person.firstName} ${person.lastName}" ?\nPara ativar novamente, edite os dados da pessoa`)
  if (!isConfirm) return

  if (person._links.disablePerson) {
    try {
      const response = await disable(person.id, person._links.disablePerson)
      if (response) {
        await set({ title: Messages.SUCCESS, content: Messages.SUCCESS_DISABLED_PERSON, schema: 'success' })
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

provide('search_context', {
  data: firstNameSearch,
  pageable,
  find: findByName,
  placeholder: "Busque por primeiro nome..."
})
</script>

<style scoped>
span {
  font-size: larger;
  font-weight: bold;
}
</style>
