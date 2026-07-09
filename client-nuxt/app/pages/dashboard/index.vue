<template>
  <div class="d-flex justify-content-center align-items-center h-100">
    <TemplatesAppCounter :num-people="numPeople" :num-books="numBooks" />
  </div>
</template>

<script lang="ts" setup>
definePageMeta({
  title: 'Dashboard',
  pageTitle: 'DASHBOARD',

  meta: [
    { name: 'description', content: 'Página de dashboard do sistema' }
  ],

  middleware: ['auth'],
})

const { getCount: getCountPeople } = useMyPeopleStore()
const { getCount: getCountBooks } = useMyBooksStore()


await useAsyncData('dashboard-counters', async () => {
  await Promise.all([
    getCountPeople(),
    getCountBooks()
  ])
  return true
})

const { numPeople } = storeToRefs(useMyPeopleStore())
const { numBooks } = storeToRefs(useMyBooksStore())

const { toast, show } = useToast()
onMounted(() => {
  if (toast.value.content && !toast.value.show) show()
})
</script>