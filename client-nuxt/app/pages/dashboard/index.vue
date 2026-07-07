<template>
  <div>
    <TemplatesAppCounter :num-people="numPeople" />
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

const { toast, show } = useToast()
onMounted(() => {
  if (toast.value.content && !toast.value.show) show()
})
const { getCount } = useMyPeopleStore()
const { numPeople } = storeToRefs(useMyPeopleStore())

await useAsyncData('people-count', async () => {
  await getCount()
  return true
})
</script>