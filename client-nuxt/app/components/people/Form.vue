<template>
  <BForm>
    <BFormControl margin="b-3">
      <BFormLabel>ID</BFormLabel>
      <BFormInput v-model="id" type="text" disabled />
    </BFormControl>
    <BFormControl margin="b-3">
      <BFormLabel>Primeiro Nome</BFormLabel>
      <BFormInput v-model="person.firstName" type="text" placeholder="Digite o primeiro nome" />
    </BFormControl>
    <BFormControl margin="b-3">
      <BFormLabel>Sobrenome</BFormLabel>
      <BFormInput v-model="person.lastName" type="text" placeholder="Digite o sobrenome" />
    </BFormControl>
    <BFormControl margin="b-3">
      <BFormLabel>Endereço</BFormLabel>
      <BFormInput v-model="person.address" type="text" placeholder="Digite o endereço" />
    </BFormControl>
    <BFormLabel>Gênero</BFormLabel>
    <BFormSelect v-model="person.gender" aria-label="select gender" margin="b-3">
      <option :value="Gender.MALE">
        Masculino
      </option>
      <option :value="Gender.FEMALE">
        Feminino
      </option>
    </BFormSelect>
    <BFormControl margin="b-3">
      <BFormLabel>Url de Perfil</BFormLabel>
      <BFormInput v-model="person.profileUrl" type="text" placeholder="Digite uma url do seu perfil" />
    </BFormControl>
    <BFormControl margin="b-3">
      <BFormLabel>Url de foto</BFormLabel>
      <BFormInput v-model="person.photoUrl" type="text" placeholder="Digite uma url de sua foto" />
    </BFormControl>
    <BFormCheck switch>
      <BFormCheckInput v-model="person.enabled" />
      <BFormCheckLabel>Usuário habilitado?</BFormCheckLabel>
    </BFormCheck>
    <b-div flex justify-content="center">
      <b-button type="button" color="secondary" margin="2" @click="useRouter().back">
        Cancelar
      </b-button>
      <b-button type="button" color="primary" margin="2" @click.prevent="emit('save')">
        Salvar
      </b-button>
    </b-div>
  </BForm>
</template>

<script setup lang="ts">
import { Gender } from '~~/enums/Gender';
import type { Person } from '~~/types/Person';

const id = ref('')

const props = defineProps<{
  person: Partial<Person>
}>()

if (props.person.id) id.value = props.person.id.toString()

const emit = defineEmits<{
  (e: 'save'): void
}>()
</script>