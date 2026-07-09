<template>
  <b-button color="outline-primary" icon="bi:pencil-square" class="people-header-item"
    @click="useRouter().push('/pessoa/cadastrar')">
    Adicionar
  </b-button>
</template>

<style scoped>
.people-header-item {
  height: 45px;
}
</style>