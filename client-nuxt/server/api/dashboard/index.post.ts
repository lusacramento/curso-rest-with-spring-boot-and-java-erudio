export default defineEventHandler(async (event) => {
  const config = useRuntimeConfig(event);
  const baseUrl = config.apiBaseUrl;

  const body = await readBody(event);

  try {
    const numPerson = await $fetch(`${baseUrl}/api/v1/person/count`, {
      method: "GET",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${body.accessToken}`,
      },
    });

    const numBooks = await $fetch(`${baseUrl}/api/book/count`, {
      method: "GET",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${body.accessToken}`,
      },
    });
    return { numPerson: numPerson, numBooks: numBooks };
  } catch (error) {
    return error;
  }
});
