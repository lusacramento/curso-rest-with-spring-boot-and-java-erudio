<template>
  <Container flex justify-content="center" align-items="center" class="h-100">
    <Row>
      <Col col=12>
      <UserRegisterForm />
      </Col>
      <Col col="12" text-alignment="center" margin="y-1">
      <NuxtLink to="/entrar">Já é cadastrado?</NuxtLink>
      </Col>
    </Row>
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
