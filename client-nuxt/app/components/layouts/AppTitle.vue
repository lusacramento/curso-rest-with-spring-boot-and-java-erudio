  <template>
    <b-div flex margin="4" justify-content="center">

      <h1 padding="2" level="1" flex text-alignment="center"> {{ getTitle }}</h1>

    </b-div>
  </template>

<script lang="ts" setup>
import { useSettings } from '~/composables/settings'
const { getTitle } = useSettings()

onMounted(() => {
  // title.value = getTitle()
})

</script>