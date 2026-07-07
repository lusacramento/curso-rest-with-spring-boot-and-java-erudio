<template>
  <div>
    {{ numPeople }} Pessoas
    {{ numBooks }} Pessoas
  </div>
</template>

<script lang="ts" setup>
const props = defineProps<{
  numPeople: number
  numBooks: number
}>()
</script>

<style></style>