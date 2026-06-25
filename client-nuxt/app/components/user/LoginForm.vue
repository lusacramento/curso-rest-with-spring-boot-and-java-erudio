<template>
  <div>
    <BForm>
      <BFormControl margin="b-3">
        <BFormLabel>Nome de usuário</BFormLabel>
        <BFormInput v-model="username" type="text" />
      </BFormControl>
      <BFormControl margin="b-3">
        <BFormLabel>Senha</BFormLabel>
        <BFormInput v-model="password" type="password" />
      </BFormControl>
      <b-div flex justify-content="center" margin="4">
        <b-button type="button" color="primary" @click="handleSubmit">
          Entrar
        </b-button>
      </b-div>
    </BForm>
  </div>
</template>

<script setup>
const username = ref('');
const password = ref('');

const query = useRoute().query

onMounted(() => {
  if (query) username.value = query.username
})

async function handleSubmit() {

  const credentials = {
    username: username.value,
    password: password.value
  };

  const userStore = useMyUserStore();
  await userStore.fetchLogin(credentials);
}
</script>