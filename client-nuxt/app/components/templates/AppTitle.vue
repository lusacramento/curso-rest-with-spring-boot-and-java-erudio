<template>
  <b-div flex margin="4" justify-content="center">
    <h1 padding="2" level="1" flex text-alignment="center">
      {{ currentTitle }}
    </h1>
  </b-div>
</template>

<script lang="ts" setup>
const route = useRoute()

const currentTitle = computed(() => {
  return route.meta.pageTitle || 'Meu App'
})
</script>