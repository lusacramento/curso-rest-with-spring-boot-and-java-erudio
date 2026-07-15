<template>
  <Navbar expand="lg" background-color="body-tertiary">
    <Container type="fluid">
      <NavbarBrand to="/" :disabled="!credentials.authenticated">Navbar</NavbarBrand>
      <NavbarToggler />
      <NavbarCollapse>
        <NavbarNavList margin="e-auto b-2 b-lg-0">
          <NavItemDropdown v-if="credentials.authenticated">
            <NavItemDropdownToggle class="cursor-pointer">Recursos</NavItemDropdownToggle>
            <DropdownMenu>
              <DropdownItem to="/pessoas">
                Pessoas
              </DropdownItem>
              <DropdownItemDivider />
              <DropdownItem to="/livros">Livros</DropdownItem>
            </DropdownMenu>
          </NavItemDropdown>
          <NavItem v-if="credentials.authenticated">
            <NavLink to="/configuracoes">
              Configurações
            </NavLink>
          </NavItem>
        </NavbarNavList>
        <NavbarNavList margin="e-2">
          <NavItem v-if="!credentials.authenticated">
            <NavLink to="/cadastrar">
              Cadastrar
            </NavLink>
          </NavItem>
          <NavItem>
            <NavLink v-if="!credentials.authenticated" to="/entrar">
              Entrar
            </NavLink>
          </NavItem>
          <NavItem>
            <NavLink v-if="credentials.authenticated" class="nav-link cursor-pointer" @click.prevent="handleLogout">
              Sair
            </NavLink>
          </NavItem>
        </NavbarNavList>
      </NavbarCollapse>
    </Container>
  </Navbar>
</template>

<script setup lang="ts">
import { Messages } from '~~/enums/Messages';

const { credentials } = storeToRefs(useMyUserStore())
const { logout } = useMyUserStore();
const { set } = useToast()
const { push } = useRouter();

async function handleLogout() {
  const response = await logout();
  if (response) {
    set({ title: Messages.SUCCESS, content: Messages.SUCCESS_LOGOUT, schema: 'success' })
    return push("/entrar");
  }
}
</script>
<style scoped>
.cursor-pointer {
  cursor: pointer;
  user-select: none;
  display: block;
}
</style>