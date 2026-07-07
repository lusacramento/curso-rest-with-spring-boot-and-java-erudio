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

const { toast, show } = useToast()
onMounted(() => {
  if (toast.value.content && !toast.value.show) show()
})
</script>