<template>
    <div>
        <BForm>
            <BFormControl margin="b-3">
                <BFormLabel>Nome Completo</BFormLabel>
                <BFormInput v-model="fullname" type="text" placeholder="Digite seu nome completo" />
            </BFormControl>
            <BFormControl margin="b-3">
                <BFormLabel>Nome de usuário</BFormLabel>
                <BFormInput v-model="username" type="text" placeholder="Digite o nome de usuário" />
            </BFormControl>
            <BFormControl margin="b-3">
                <BFormLabel>Senha</BFormLabel>
                <BFormInput v-model="password" type="password" placeholder="Digite a senha" />
            </BFormControl>
            <BFormControl margin="b-3">
                <BFormLabel>Repita sua Senha</BFormLabel>
                <BFormInput v-model="repeatPassword" type="password" placeholder="Digite a senha novamente" />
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

const { fetchRegister } = useMyUserStore()
const router = useRouter()

const { set, show } = useToast()


async function handleSubmit() {
    if (
        !username.value ||
        !fullname.value ||
        !password.value ||
        !repeatPassword.value
    ) {
        await set({ title: Messages.ALERT, content: Messages.ALERT_SOME_BLANK_FIELD, schema: 'alert' })
        show()

        return
    }

    if (password.value !== repeatPassword.value) {
        await set({ title: Messages.ERROR, content: Messages.ERROR_DIFFS_PASSWORDS, schema: 'error' })
        show()

        return
    }

    const credentials = {
        username: username.value,
        password: password.value,
        fullname: fullname.value
    };

    try {
        const response = await fetchRegister(credentials);
        if (response) {
            await set({
                title: Messages.ALERT,
                content: Messages.ALERT_REGISTERED_USER,
                schema: 'alert'
            })

            router.push({
                path: "/entrar",
                query: { username: credentials.username },
            });
        }


    } catch (error) {
        const errorMessage = error.message || "";
        if (errorMessage.includes("Duplicate")) {
            set({
                title: Messages.ERROR,
                content: Messages.ALERT_DUPLICATED_USER,
                schema: "error",
            });
            show();
            return;
        }
        set({
            title: Messages.ERROR,
            content: Messages.ERROR_SERVER,
            schema: "error",
        });
        show();
    }
}
</script>