<template>
  <Navbar expand="lg" background-color="body-tertiary">
    <Container type="fluid">
      <NavbarBrand to="/" :disabled="!credentials.authenticated">Navbar</NavbarBrand>
      <NavbarToggler />
      <NavbarCollapse>
        <NavbarNavList margin="e-auto b-2 b-lg-0">
          <NavItemDropdown v-if="credentials.authenticated">
            <NavItemDropdownToggle>Recursos</NavItemDropdownToggle>
            <DropdownMenu>
              <DropdownItem to="#">
                Pessoas
              </DropdownItem>
              <DropdownItemDivider />
              <DropdownItem to="#">Livros</DropdownItem>
            </DropdownMenu>
          </NavItemDropdown>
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
            <NavLink v-if="credentials.authenticated" @click="logout()" to="#">
              Sair
            </NavLink>
          </NavItem>
        </NavbarNavList>
      </NavbarCollapse>
    </Container>
  </Navbar>
</template>

<script setup lang="ts">
const { credentials } = storeToRefs(useMyUserStore())
const { logout } = useMyUserStore();
</script>