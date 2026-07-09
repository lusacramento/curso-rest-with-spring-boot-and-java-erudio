<template>
  <b-button icon="bi-download" color="outline-primary" justify-content="center" @click.prevent="emit('export')">
    Exportar Página
  </b-button>
</template>

<script lang="ts" setup>
const emit = defineEmits<{
  (e: 'export'): void,
}>()</script>

<style></style>