<template>
    <div>
        <BForm>
            <BFormControl margin="b-3">
                <BFormLabel>Nome Completo</BFormLabel>
                <BFormInput v-model="fullname" type="text" />
            </BFormControl>
            <BFormControl margin="b-3">
                <BFormLabel>Nome de usuário</BFormLabel>
                <BFormInput v-model="username" type="text" />
            </BFormControl>
            <BFormControl margin="b-3">
                <BFormLabel>Senha</BFormLabel>
                <BFormInput v-model="password" type="password" />
            </BFormControl>
            <BFormControl margin="b-3">
                <BFormLabel>Repita sua Senha</BFormLabel>
                <BFormInput v-model="repeatPassword" type="password" />
            </BFormControl>
            <b-div flex justify-content="center" margin="4">
                <b-button type="button" color="primary" @click="handleSubmit">
                    Registrar
                </b-button>
            </b-div>
        </BForm>
    </div>
</template>

<script setup>
import { Messages } from '~~/enums/Messages';

const username = ref('');
const fullname = ref('');
const password = ref('');
const repeatPassword = ref('');

async function handleSubmit() {
    if (
        !username.value ||
        !fullname.value ||
        !password.value ||
        !repeatPassword.value
    ) {
        await useToast().setToast({ headerText: Messages.ALERT_TITLE, bodyText: Messages.ALERT_SOME_BLANK_FIELD_TEXT, schema: 'alert' })
        useToast().show()

        return
    }

    if (password.value !== repeatPassword.value) {
        await useToast().setToast({ headerText: Messages.ERROR_DIFFS_PASSWORDS_TITLE, bodyText: Messages.ERROR_DIFFS_PASSWORDS_TEXT, schema: 'error' })
        useToast().show()

        return
    }

    const credentials = {
        username: username.value,
        password: password.value,
        fullname: fullname.value

    };

    const userStore = useMyUserStore();
    await userStore.fetchRegister(credentials);
}
</script>