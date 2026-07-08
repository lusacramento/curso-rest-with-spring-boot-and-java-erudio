<template>
  <Container>
    <Row justify-content="center">
      <Col>
      <b-button color="outline-primary" icon="bi:pencil-square"
        @click="useRouter().push('/pessoa/cadastrar')">Adicionar</b-button>
      </Col>
      <Col>
      <PeoplePagable />
      </Col>
    </Row>
  </Container>
</template>

<script lang="ts" setup>

</script>

<style></style>