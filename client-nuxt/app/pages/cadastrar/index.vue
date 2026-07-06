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
  pageTitle: 'CADASTRAR',

  meta: [
    { name: 'description', content: 'Página de cadastro do usuário' }
  ],

  middleware: ['guest']
})

const title = useState<string>('pageTitle', () => 'CADASTRAR')
title.value = 'CADASTRAR'
</script>
