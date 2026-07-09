<template>
  <Container type="fluid" margin="b-3">
    <Row flex justify-content="center" align-items="end">
      <Col col="2" flex justify-content="center">
      <TemplatesAddItem />
      </Col>
      <Col col="7" v-show="isShow">
      <TemplatesSearchItem />
      </Col>
      <Col col="3" flex justify-content="center">
      <TemplatesPagable />
      </Col>
    </Row>
  </Container>
</template>

<script setup lang="ts">
const isShow = computed(() => {
  return useRoute().path === '/pessoas' ? true : false
})
</script>