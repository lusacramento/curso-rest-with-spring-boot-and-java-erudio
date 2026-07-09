<template>
  <BForm>
    <BFormLabel visually-hidden>
      Pesquisa por primeiro nome
    </BFormLabel>
    <BInputGroup>
      <BInputGroupText>
        <BIcon icon="bi:search" margin="2" />
      </BInputGroupText>
      <BFormInput v-model="firstName" class="people-header-item" type="text" placeholder="Primeiro Nome..."
        @update:model-value="search" />
    </BInputGroup>
  </BForm>
</template>

<script lang="ts" setup>
const firstName = ref('')

function search() {
  if (firstName.value.length >= 3) {
    console.log(firstName.value)
  }
}
</script>

<style scoped>
.people-header-item {
  height: 45px;
}
</style>