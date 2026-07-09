<template>
  <BForm>
    <BFormControl margin="b-3">
      <BFormLabel>Nome de usuário</BFormLabel>
      <BFormInput v-model="username" type="text" placeholder="Digite o nome de usuário" />
    </BFormControl>
    <BFormControl margin="b-3">
      <BFormLabel>Senha</BFormLabel>
      <BFormInput v-model="password" type="password" placeholder="Digite sua senha" />
    </BFormControl>
    <b-div flex justify-content="center" margin="4">
      <b-button type="button" color="primary" @click="handleSubmit">
        Entrar
      </b-button>
    </b-div>
  </BForm>
</template>

<script setup>
import { Messages } from '~~/enums/Messages';

const username = ref('');
const password = ref('');

onBeforeMount(() => {
  username.value = useRoute().query.username
})

const { fetchLogin } = useMyUserStore();
const { push } = useRouter()

const { set, show } = useToast()

async function handleSubmit() {

  const credentials = {
    username: username.value,
    password: password.value
  };

  try {
    const response = await fetchLogin(credentials);
    if (response) {
      await set({
        title: Messages.SUCCESS,
        content: Messages.SUCCESS_LOGIN,
        schema: 'success'
      })
      push("/dashboard");
    }
  } catch (error) {
    set({
      title: Messages.ERROR,
      content: Messages.BAD_CREDENTIALS,
      schema: "error",
    });
    show();
  }
}
</script>