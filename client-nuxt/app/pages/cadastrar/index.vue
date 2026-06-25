<template>
  <Container>
    <UserRegisterForm />
    <b-div text-alignment="center">
      <b-div margin="2">
        <NuxtLink to="/entrar">Já é cadastrado?</NuxtLink>
      </b-div>
    </b-div>
  </Container>
</template>

<script lang="ts" setup>
definePageMeta({
  title: 'Cadastrar',
  meta: [
    { name: 'description', content: 'Página de cadastro do usuário' }
  ],

  middleware: ['redirect-to-dashboard-if-is-authenticated']
})
useSettings().setTitle('CADASTRAR')


</script>
