<template>
  <!-- container flex vertical com altura total da tela e sem rolagem externa -->
  <div class="d-flex flex-column vh-100 overflow-hidden">

    <!-- flex-shrink-0 garante que o header não esmague -->
    <TemplatesAppHeader class="flex-shrink-0" />

    <!-- flex-grow-1 ocupa o espaço restante e overflow-y-auto cuida da rolagem -->
    <main class="flex-grow-1 overflow-y-auto" style="min-height: 0;">
      <slot />
    </main>

    <!-- flex-shrink-0 garante que o footer não esmague -->
    <TemplatesAppFooter class="flex-shrink-0" />

  </div>
</template>
