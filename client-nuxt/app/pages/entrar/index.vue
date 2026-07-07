<template>
  <Container>
    <UserLoginForm />
    <b-div text-alignment="center">
      <b-div margin="2">
        <NuxtLink to="/cadastrar">Não é cadastrado?</NuxtLink>
      </b-div>
      <b-div margin="2">
        <NuxtLink to="/#">Esqueceu a senha?</NuxtLink>
      </b-div>
    </b-div>
  </Container>
</template>

<script lang="ts" setup>
definePageMeta({
  title: 'Entrar',
  pageTitle: 'ENTRAR',

  meta: [
    { name: 'description', content: 'Página de login' }
  ],
  middleware: ['guest']
})

const { toast, show } = useToast()

onMounted(() => {
  if (toast.value.content && !toast.value.show) show()
})
</script>
