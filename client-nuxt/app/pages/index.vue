<template>
  <div>
    <p>Página inicial</p>
  </div>
</template>

<script lang="ts" setup>
definePageMeta({
  title: 'Home',
  meta: [
    { name: 'description', content: 'Página inicial do sistema' }
  ],

  middleware: ['redirect-to-dashboard-if-is-authenticated']
})

useSettings().setTitle('PÁGINA INICIAL')
</script>
