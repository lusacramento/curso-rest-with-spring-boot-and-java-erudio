<template>
  <div>
    <b-div text-alignment="center">
      <TablesBooksTable :books="books" />
    </b-div>
  </div>
</template>

<script lang="ts" setup>
definePageMeta({
  pageTitle: 'LIVROS',
  middleware: ['auth']
})

const { findAll } = useMyBooksStore()

await useAsyncData('fetch-books', async () => {
  await findAll()
  return true
})

const { books, isSomeElements } = storeToRefs(useMyBooksStore())
const { toast, show } = useToast()

onMounted(() => {
  if (toast.value.content && !toast.value.show) show()
})

</script>

<style scoped>
span {
  font-size: larger;
  font-weight: bold;
}
</style>
