<template>
  <b-div>
    <Row flex text-alignment="center">
      <Col>
      <BFormLabel>Tamanho</BFormLabel>
      <BFormSelect class="people-header-item size-item" v-model="size" @change="updateSize()">
        <option value="12">
          12
        </option>
        <option value="25">
          25
        </option>
        <option value="50">
          50
        </option>
        <option value="100">
          100
        </option>
      </BFormSelect>
      </Col>
      <Col>
      <BFormLabel>Direção</BFormLabel>
      <BFormSelect class="people-header-item direction-item" v-model="direction" @change="updateDirection()">
        <option :value="Direction.ASC">
          Ascendente
        </option>
        <option :value="Direction.DESC">
          Descendente
        </option>
      </BFormSelect>
      </Col>
    </Row>
  </b-div>
</template>

<script lang="ts" setup>
import { Direction } from '~~/enums/Direction'

const size = ref('12')
const direction = ref(Direction.ASC) as Ref<Direction>

const { pageable } = storeToRefs(useMyPeopleStore())
const { findAll } = useMyPeopleStore()


async function updateSize() {
  pageable.value.size = await Number(size.value)
  findAll()
}

function updateDirection() {
  pageable.value.direction = direction.value
  findAll()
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