<template>
  <b-table hover bordered vertical-align="middle" responsive>
    <b-thead>
      <b-tr><b-th scope="col" text-alignment="center">
          Foto
        </b-th>
        <b-th scope="col" text-alignment="center">
          #
        </b-th>
        <b-th scope="col" text-alignment="center">
          Primeiro Nome
        </b-th>
        <b-th scope="col" text-alignment="center">
          Sobrenome
        </b-th>
        <b-th scope="col" text-alignment="center">
          Endereço
        </b-th>
        <b-th scope="col" text-alignment="center">
          Gênero
        </b-th>
        <b-th scope="col" text-alignment="center">
          Perfil
        </b-th>
        <b-th scope="col" text-alignment="center">
          Ações
        </b-th>
      </b-tr>
    </b-thead>
    <b-tbody>
      <b-tr v-for="person in people" :key="person.id">
        <b-td text-alignment="center"><img :src="person.photoUrl" width="25" height="25" /></b-td>
        <b-th scope="row" text-alignment="center">
          {{ person.id }}
        </b-th>

        <b-td>{{ person.firstName }}</b-td>
        <b-td>{{ person.lastName }}</b-td>
        <b-td>{{ person.address }}</b-td>
        <b-td text-alignment="center">{{ person.gender }}</b-td>
        <b-td text-alignment="center"><a :href="person.profileUrl" target="_blank">Ver</a></b-td>
      </b-tr>
    </b-tbody>
  </b-table>
</template>

<script lang="ts" setup>
import type { Person } from '~~/types/Person';

const props = defineProps<{
  people: Person[] | undefined
}>()
</script>
