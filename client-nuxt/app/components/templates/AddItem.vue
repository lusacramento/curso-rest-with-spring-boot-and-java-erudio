<template>
  <b-button color="outline-primary" icon="bi:plus" class="people-header-item"
    @click="useRouter().push('/pessoa/cadastrar')">
    Adicionar
  </b-button>
</template>

<style scoped>
.people-header-item {
  height: 45px;
}
</style>