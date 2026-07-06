<template>
  <div>
    Dashboard
  </div>
</template>

<script lang="ts" setup>
definePageMeta({
  title: 'Dashboard',
  pageTitle: 'DASHBOARD',

  meta: [
    { name: 'description', content: 'Página de dashboard do sistema' }
  ],

  middleware: ['auth'],
})
</script>

<style></style>