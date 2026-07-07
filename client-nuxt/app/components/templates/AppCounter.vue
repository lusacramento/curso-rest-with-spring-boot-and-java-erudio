<template>
  <Container flex justify-content="around" align-content="center">
    <b-div class="count-items" border padding="5">
      {{ numPeople }} Pessoas
    </b-div>
    <b-div class="count-items" border padding="5">
      {{ numBooks }} Pessoas
    </b-div>
  </Container>
</template>

<script lang="ts" setup>
const props = defineProps<{
  numPeople: number
  numBooks: number
}>()
</script>

<style scoped>
.count-items:hover {
  background-color: cadetblue;
  color: aliceblue
}
</style>