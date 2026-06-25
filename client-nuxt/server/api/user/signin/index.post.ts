export default defineEventHandler(async (event) => {
  const config = useRuntimeConfig(event);
  const baseUrl = config.apiBaseUrl;

  const body = await readBody(event);

  try {
    const data = await $fetch(`${baseUrl}/auth/signin`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: body,
    });

    return data;
  } catch (error: any) {
    const errorMessage = "Erro interno no servidor de autenticação";
    const statusCode = error.response?.status || 500;
    const message = error.response?._data?.message || errorMessage;

    throw createError({
      statusCode: statusCode,
      statusMessage: message,
    });
  }
});
