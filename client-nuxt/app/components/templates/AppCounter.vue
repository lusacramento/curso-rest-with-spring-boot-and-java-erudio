<template>
  <div>
    {{ numPeople }} Pessoas
  </div>
</template>

<script lang="ts" setup>
const props = defineProps<{
  numPeople: number
}>()
</script>

<style></style>