<template>
  <BForm>
    <BFormLabel visually-hidden>
      Pesquisa
    </BFormLabel>
    <BInputGroup>
      <BInputGroupText>
        <BIcon icon="bi:search" margin="2" />
      </BInputGroupText>
      <!-- Agora usamos a propriedade computada segura -->
      <BFormInput v-model="searchData" class="people-header-item" type="text" :placeholder="placeholder" />
    </BInputGroup>
  </BForm>
</template>

<script lang="ts" setup>
import type { Pageable } from '~~/types/Pageable'

interface SearchContext {
  data: Ref<string>
  pageable: Ref<Pageable>
  find: () => void
  placeholder: string
}

const context = inject<SearchContext>('search_context')


const placeholder = computed(() => context?.placeholder)
const searchData = computed({
  get() {
    return context?.data.value ?? ''
  },
  set(newValue) {
    if (context) {
      context.data.value = newValue

      context.pageable.value.page = 0
      debounceFind()
    }
  }
})

const debounceFind = useDebounceFn(() => {
  context?.find()
}, 1000)
</script>

<style scoped>
.people-header-item {
  height: 45px;
}
</style>
