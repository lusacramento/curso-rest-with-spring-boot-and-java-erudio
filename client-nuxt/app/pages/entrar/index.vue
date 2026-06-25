<template>
  <Container>
    <UserLoginForm />
    <b-div text-alignment="center">
      <b-div margin="2">
        <NuxtLink to="/cadastrar">Não é cadastrado?</NuxtLink>
      </b-div>
      <b-div margin="2">
        <NuxtLink to="/recuperar-senha">Esqueceu a senha?</NuxtLink>
      </b-div>
    </b-div>
  </Container>
</template>

<script lang="ts" setup>
import { Messages } from '~~/enums/Messages'
definePageMeta({
  title: 'Entrar',
  meta: [
    { name: 'description', content: 'Página de login' }
  ],
  middleware: ['redirect-to-dashboard-if-is-authenticated']
})

const toastService = useToast()


onMounted(async () => {
  const toast = useRoute().meta.toast
  if (toast) {

    await toastService.setToast(toast)
    toastService.show()
  }
})

useSettings().setTitle('ENTRAR')

</script>
