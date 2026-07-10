<template>
  <Container flex justify-content="around" text-alignment="center">
    <b-div class="count-items" border align-content="center" @click="redirect('people')">
      <b>{{ numPeople }}</b><br>Pessoas
    </b-div>
    <b-div class="count-items" border align-content="center" @click="redirect('books')">
      <b>{{ numBooks }}</b><br>Livros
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
  return page === 'people' ? push('/pessoas') : push('/livros')
}
</script>

<style scoped>
.count-items {
  width: 400px !important;
  height: 400px !important;
  font-size: 2.5rem
}

.count-items:hover {
  background-color: cadetblue;
  color: aliceblue;
  cursor: pointer;
}
</style>