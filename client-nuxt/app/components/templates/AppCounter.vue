<template>
  <Container flex justify-content="around" align-content="center">
    <b-div class="count-items" border padding="5" @click="redirect('people')">
      {{ numPeople }} Pessoas
    </b-div>
    <b-div class="count-items" border padding="5" @click="redirect('books')">
      {{ numBooks }} Livros
    </b-div>
  </Container>
</template>

<script lang="ts" setup>
const props = defineProps<{
  numPeople: number
  numBooks: number
}>()

const { push } = useRouter()
function redirect(page: 'people' | 'books') {
  return page === 'people' ? push('/pessoas') : push('/books')
}
</script>

<style scoped>
.count-items:hover {
  background-color: cadetblue;
  color: aliceblue;
}
</style>