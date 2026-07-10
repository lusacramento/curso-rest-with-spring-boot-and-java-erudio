<template>
  <b-button color="outline-primary" icon="bi:plus" class="people-header-item" @click="redirect">
    Adicionar
  </b-button>
</template>
<script setup lang="ts">
const { push } = useRouter()
const { path } = useRoute()
function redirect() {
  switch (path) {
    case "/pessoas":
      push("/pessoa/cadastrar")
      break;
    case "/livros":
      push("/livro/cadastrar")
      break;
  }
}
</script>
<style scoped>
.people-header-item {
  height: 45px;
}
</style>