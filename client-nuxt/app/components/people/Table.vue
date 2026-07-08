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
        <b-td>
          <b-button color="outline-primary" icon="bi:person-fill"
            @click.prevent="person.id && editPerson(person.id)">Editar
          </b-button>
          <b-button color="outline-danger" icon="bi:trash-fill" @click.prevent="removePerson(person)">Apagar
          </b-button>
        </b-td>
      </b-tr>
    </b-tbody>
  </b-table>
</template>

<script lang="ts" setup>
import { Messages } from '~~/enums/Messages';
import type { LinkProps } from '~~/types/LinkProps';
import type { Person } from '~~/types/Person';

const props = defineProps<{
  people: Person[] | undefined
}>()

const { remove } = useMyPeopleStore()
const { set, show } = useToast()

const { push } = useRouter()
function editPerson(id: number) {
  if (!id) return
  push(`/pessoa/editar/${id}`)
}

async function removePerson(person: Person) {
  const isConfirm = confirm(`Deseja realmente apagar o usuário "${person.firstName} ${person.lastName}" ?\nApós confirmar, o dado será perdido permanentemente!`)
  if (isConfirm) {
    try {
      const response = await remove(person.id, person._links.delete)
      if (response) {
        await set({ title: Messages.SUCCESS, content: Messages.SUCCESS_DELETED, schema: 'success' })
        show()
      }
    } catch (error: any) {
      const message = error.message as string
      if (message.includes('404')) {
        await set({ title: Messages.ERROR, content: Messages.ERROR_NOT_FOUND, schema: 'error' })
        show()
        return
      }

      await set({ title: Messages.ERROR, content: Messages.ERROR_DELETED, schema: 'error' })
      show()
    }
  }
}
</script>
