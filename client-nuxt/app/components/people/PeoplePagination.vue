<template>
  <nav aria-label="Page navigation" v-show="isSomeElements">
    <Pagination flex justify-content=center>
      <PageItem>
        <PageLink aria-label="Previous" :disabled="page?.number === 0" @click.prevent="getPrevPage()"
          class="cursor-pointer">
          <span aria-hidden="true">&laquo;</span>
        </PageLink>
      </PageItem>
      <PageItem>
        <PageLink>{{ number }} de {{ page?.totalPages }}</PageLink>
      </PageItem>
      <PageItem>
        <PageLink class="cursor-pointer" aria-label="Next" :disabled="page?.number === pages"
          @click.prevent="getNextPage()">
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
const { page, isSomeElements } = storeToRefs(useMyPeopleStore())
const { getPrevPage, getNextPage } = useMyPeopleStore()

const number = computed(() => {
  const currentPage = page.value?.number
  return currentPage !== undefined ? currentPage + 1 : 1
})

const pages = computed(() => {
  const totalPages = page.value?.totalPages
  return totalPages !== undefined ? totalPages - 1 : 0
})

// const isSomeElements = computed(() => {
//   const elements = page.value?.totalElements
//   return (elements !== undefined && elements > 0) ? true : false
// })
</script>
<style>
.cursor-pointer {
  cursor: pointer;
}
</style>