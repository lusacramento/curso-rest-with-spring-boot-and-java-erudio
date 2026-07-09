<template>
  <div>
    <p>Página inicial</p>
  </div>
</template>

<script lang="ts" setup>
definePageMeta({
  title: 'Home',
  pageTitle: 'PÁGINA INICIAL',

  meta: [
    { name: 'description', content: 'Página inicial do sistema' }
  ],

  middleware: ['guest'],
})

const title = useState<string>('pageTitle', () => 'PÁGINA INICIAL')
title.value = 'PÁGINA INICIAL'

</script>
