<template>
  <div>
    <PeopleTable :people="people" />
  </div>
</template>

<script lang="ts" setup>
definePageMeta({
  pageTitle: 'PESSOAS',
  middleware: ['auth']
})

const { findAll } = useMyPeopleStore()

await useAsyncData('fetch-people', async () => {
  await findAll()
  return true
})

const { people } = storeToRefs(useMyPeopleStore())

</script>
