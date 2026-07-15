<template>
    <Col>
    <BFormLabel for="peopleInputFile">
        Escolha o arquivo
    </BFormLabel>
    <BInputGroup margin="b-3">
        <BFormFile id="peopleInputFile" :accept="acceptedExtensions" :disabled="isLoading" :state="inputState"
            @change="handleFileChange" />
        <BInputGroupText for="peopleInputFile" @click="!isLoading && uploadFile()"
            :style="{ cursor: isLoading ? 'not-allowed' : 'pointer' }">
            <span v-if="isLoading" class="spinner-border spinner-border-sm me-2" role="status"
                aria-hidden="true"></span>
            <i v-else class="bi bi-file-earmark-excel-fill me-2"></i>
            {{ isLoading ? 'Enviando...' : 'Enviar' }}
        </BInputGroupText>
    </BInputGroup>
    </Col>
</template>

<script setup lang="ts">
const {
    isLoading,
    inputState,
    acceptedExtensions,
    handleFileChange,
    uploadFile
} = usePersonMassCreation();
</script>
