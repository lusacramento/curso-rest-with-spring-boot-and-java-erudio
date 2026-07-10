<template>
  <BForm>
    <BFormControl margin="b-3">
      <BFormLabel>ID</BFormLabel>
      <BFormInput v-model="id" type="text" disabled />
    </BFormControl>
    <BFormControl margin="b-3">
      <BFormLabel>Autor</BFormLabel>
      <BFormInput v-model="book.author" type="text" placeholder="Digite o nome do autor" />
    </BFormControl>
    <BFormControl margin="b-3">
      <BFormLabel>Preço</BFormLabel>
      <BFormInput v-model="priceString" type="number" step="0.01" min="0" placeholder="Digite o preço do livro" />
    </BFormControl>
    <BFormControl margin="b-3">
      <BFormLabel>Título</BFormLabel>
      <BFormInput v-model="book.title" type="text" placeholder="Digite o título do livro" />
    </BFormControl>
    <BFormControl margin="b-3">
      <b-div flex justify-content="center">
        <BFormLabel>Data de lançamento</BFormLabel>
      </b-div>
      <b-div flex justify-content="center">
        <DatePicker v-model="book.launchDate" mode="date" />
      </b-div>
    </BFormControl>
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
import type { Book } from '~~/types/Book';

const id = ref('')

const props = defineProps<{
  book: Partial<Book>
}>()

if (props.book.id) id.value = props.book.id.toString()

const priceString = computed<string>({
  get() {
    return props.book.price !== undefined ? props.book.price.toFixed(2) : ''
  },
  set(newValue) {
    const parsed = parseFloat(newValue)
    props.book.price = !isNaN(parsed) ? parsed : 0
  }
})

const emit = defineEmits<{
  (e: 'save'): void
}>()

</script>