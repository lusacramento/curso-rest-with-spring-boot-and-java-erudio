<template>
  <b-div v-if="context">
    <Row flex text-alignment="center">
      <Col>
      <BFormLabel>Tamanho</BFormLabel>
      <BFormSelect class="people-header-item size-item" v-model="stringSize" @change="updateData">
        <option value="12">12</option>
        <option value="25">25</option>
        <option value="50">50</option>
        <option value="100">100</option>
      </BFormSelect>
      </Col>
      <Col>
      <BFormLabel>Direção</BFormLabel>
      <BFormSelect class="people-header-item direction-item" v-model="context.pageable.value.direction"
        @change="updateData">
        <option :value="Direction.ASC">Ascendente</option>
        <option :value="Direction.DESC">Descendente</option>
      </BFormSelect>
      </Col>
    </Row>
  </b-div>
</template>

<script lang="ts" setup>
import { Direction } from '~~/enums/Direction'
import type { Pageable } from '~~/types/Pageable'

interface PaginationContext {
  pageable: Ref<Pageable>
  findAll: () => void
}

const context = inject<PaginationContext>('pagination_context')

const stringSize = computed({
  get() {
    return context?.pageable.value.size.toString() || '12'
  },
  set(newValue: string) {
    if (context) {
      context.pageable.value.size = Number(newValue)
    }
  }
})

function updateData() {
  if (!context) return

  context.findAll()
}
</script>

<style scoped>
.people-header-item {
  height: 45px;
}

.direction-item {
  width: 150px;
}

.size-item {
  width: 70px;
}
</style>
