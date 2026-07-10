<template>
  <nav aria-label="Page navigation" v-show="isSomeElements">
    <Pagination flex justify-content=center>
      <PageItem>
        <PageLink aria-label="Previous" :disabled="page?.number === 0" @click.prevent="props.getPrevPage()"
          class="cursor-pointer">
          <span aria-hidden="true">&laquo;</span>
        </PageLink>
      </PageItem>
      <PageItem>
        <PageLink>{{ number }} de {{ page?.totalPages }}</PageLink>
      </PageItem>
      <PageItem>
        <PageLink class="cursor-pointer" aria-label="Next" :disabled="page?.number === pages"
          @click.prevent="props.getNextPage()">
          <span aria-hidden="true">&raquo;</span>
        </PageLink>
      </PageItem>
    </Pagination>
    <b-div flex justify-content=center>
      {{ page?.totalElements }} cadastrados
    </b-div>
  </nav>
</template>

<script lang="ts" setup>
import type { Page } from '~~/types/Page';

const props = defineProps<{
  page: Page,
  isSomeElements: boolean
  getPrevPage: Function,
  getNextPage: Function
}>()

const number = computed(() => {
  const currentPage = props.page.number
  return currentPage !== undefined ? currentPage + 1 : 1
})

const pages = computed(() => {
  const totalPages = props.page.totalPages
  return totalPages !== undefined ? totalPages - 1 : 0
})
</script>
<style>
.cursor-pointer {
  cursor: pointer;
}
</style>