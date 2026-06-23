<template>
  <Navbar expand="lg" background-color="body-tertiary">
    <Container type="fluid">
      <NavbarBrand>Navbar</NavbarBrand>
      <NavbarToggler />
      <NavbarCollapse>
        <NavbarNavList margin="e-auto b-2 b-lg-0">
          <NavItem>
            <NavLink active>
              Home
            </NavLink>
          </NavItem>
          <NavItemDropdown v-if="islogged">
            <NavItemDropdownToggle>Recursos</NavItemDropdownToggle>
            <DropdownMenu>
              <DropdownItem to="/lang-en/components/navbar/">
                Pessoas
              </DropdownItem>
              <DropdownItemDivider />
              <DropdownItem>Livros</DropdownItem>
            </DropdownMenu>
          </NavItemDropdown>
        </NavbarNavList>
        <NavbarNavList margin="e-2">
          <NavItem v-if="!islogged">
            <NavLink to="/cadastrar">
              Cadastrar
            </NavLink>
          </NavItem>
          <NavItem>
            <NavLink v-if="!islogged" to="/entrar">
              Entrar
            </NavLink>
          </NavItem>
          <NavItem>
            <NavLink v-if="islogged">
              Sair
            </NavLink>
          </NavItem>
        </NavbarNavList>
      </NavbarCollapse>
    </Container>
  </Navbar>
</template>

<script setup lang="ts">
  const islogged = false;
</script>