<template>
  <div>
    Dashboard
  </div>
</template>

<script lang="ts" setup>
definePageMeta({
  title: 'Dashboard',
  meta: [
    { name: 'description', content: 'Página de dashboard do sistema' }
  ],
  middleware: ['auth']
})

useSettings().setTitle("Dashboard");
</script>

<style></style>