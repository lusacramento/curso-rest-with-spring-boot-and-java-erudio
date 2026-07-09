<template>
  <Container flex justify-content="center" align-items="center" class="h-100">
    <Row>
      <Col col="12">
      <UserLoginForm />
      </Col>
      <Col col=12 text-alignment="center" margin="y-1">
      <NuxtLink to="/cadastrar">Não é cadastrado?</NuxtLink>
      </Col>
      <Col col="12" text-alignment="center" margin="y-1">
      <NuxtLink to="/#">Esqueceu a senha?</NuxtLink>
      </Col>
    </Row>
    <Row>
      <Col>
      </Col>
    </Row>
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
