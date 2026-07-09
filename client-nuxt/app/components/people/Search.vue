<template>
  <BForm>
    <BFormLabel visually-hidden>
      Pesquisa por primeiro nome
    </BFormLabel>
    <BInputGroup>
      <BInputGroupText>
        <BIcon icon="bi:search" margin="2" />
      </BInputGroupText>
      <BFormInput v-model="firstNameSearch" class="people-header-item" type="text" placeholder="Primeiro Nome..."
        @update:model-value="findByName()" />
    </BInputGroup>
  </BForm>
</template>

<script lang="ts" setup>
const { firstNameSearch } = storeToRefs(useMyPeopleStore())

const { findByName } = useMyPeopleStore()


</script>

<style scoped>
.people-header-item {
  height: 45px;
}
</style>