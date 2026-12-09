<template>
  <Container class="mt-3">
    <Row justify-content="center" align-items="center">
      <Col>
      <p>Tipos de arquivos suportados:</p>
      <ul>
        <li>.json</li>
        <li>.xml</li>
        <li>.yaml</li>
      </ul>
      <p>Obs.: Tamanho máximo: <b>10 MegaBytes</b>.</p>
      <p>Para arquivos do tipo <i>.yml</i>, favor renomear a extensão para <b>.yaml</b>.</p>
      </Col>
      <Col flex justify-content="center" align-content="center">
      <TemplatesImportPeople />
      </Col>
    </Row>
  </Container>
</template>

<script lang="ts" setup>
definePageMeta({
  pageTitle: 'IMPORTAÇÃO EM LOTE',
  middleware: ['auth', 'role'],
  roles: ['ADMIN', 'MANAGER']
})
</script>

<style></style>