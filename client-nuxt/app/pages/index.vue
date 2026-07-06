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

  middleware: ['guest']
})

useSettings().setTitle('PÁGINA INICIAL')
</script>
