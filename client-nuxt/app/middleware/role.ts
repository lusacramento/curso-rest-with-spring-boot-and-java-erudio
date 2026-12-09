export default defineNuxtRouteMiddleware((to) => {
  // 1. Lê as permissões exigidas na página (se não houver restrição, libera o acesso)
  const requiredRoles = to.meta.roles as string[] | undefined;
  if (!requiredRoles || requiredRoles.length === 0) {
    return;
  }

  // 2. Obtém as roles do usuário logado na sua store (ajuste o caminho se necessário)
  const userStore = useMyUserStore();
  const userRoles: string[] = userStore.credentials?.roles ?? [];

  // 3. Verifica se o usuário possui pelo menos uma das permissões exigidas
  const hasPermission = requiredRoles.some((role) => userRoles.includes(role));

  if (!hasPermission) {
    // Dispara aviso visual apenas no cliente antes de redirecionar
    if (import.meta.client) {
      const { set, show } = useToast();
      set({
        title: "Acesso Negado",
        content: "Você não tem permissão para acessar esta página.",
        schema: "error",
      });
      show();
    }

    // Redireciona de volta para a listagem ou página inicial
    return navigateTo("/livros");
  }
});
