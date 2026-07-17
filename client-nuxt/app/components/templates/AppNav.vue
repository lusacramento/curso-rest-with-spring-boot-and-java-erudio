<template>
  <Navbar expand="lg" background-color="body-tertiary">
    <Container type="fluid">
      <NavbarBrand to="/" :disabled="!credentials.authenticated">Navbar</NavbarBrand>
      <NavbarToggler />
      <NavbarCollapse>
        <NavbarNavList margin="e-auto b-2 b-lg-0">
          <NavItemDropdown v-if="credentials.authenticated">
            <NavItemDropdownToggle class="cursor-pointer">PESSOAS</NavItemDropdownToggle>
            <DropdownMenu>
              <DropdownItem to="/pessoas">
                Ver Pessoas
              </DropdownItem>
              <DropdownItemDivider />
              <DropdownItem to="/pessoas/importar">Importar pessoas</DropdownItem>
              <DropdownItemDivider />
              <DropdownItem class="cursor-pointer" @click.prevent="getPeopleReport(FileTypes.PDF)">Exportar em .PDF
              </DropdownItem>
              <DropdownItem class="cursor-pointer" @click.prevent="getPeopleReport(FileTypes.CSV)">Exportar em .CSV
              </DropdownItem>
              <DropdownItem class="cursor-pointer" @click.prevent="getPeopleReport(FileTypes.XLSX)">Exportar em .XLSX
              </DropdownItem>
            </DropdownMenu>
          </NavItemDropdown>
          <NavItemDropdown v-if="credentials.authenticated">
            <NavItemDropdownToggle class="cursor-pointer">LIVROS</NavItemDropdownToggle>
            <DropdownMenu>
              <DropdownItem to="/livros">Ver Livros</DropdownItem>
              <DropdownItemDivider />
              <DropdownItem class="cursor-pointer" @click.prevent="getBooksReport(FileTypes.PDF)">Exportar em .PDF
              </DropdownItem>
              <DropdownItem class="cursor-pointer" @click.prevent="getBooksReport(FileTypes.CSV)">Exportar em .CSV
              </DropdownItem>
              <DropdownItem class="cursor-pointer" @click.prevent="getBooksReport(FileTypes.XLSX)">Exportar em .XLSX
              </DropdownItem>
            </DropdownMenu>
          </NavItemDropdown>

          <NavItem v-if="credentials.authenticated">
            <NavLink to="/arquivos">
              ARQUIVOS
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
import { FileTypes } from '~~/enums/FileTypes';
import { Messages } from '~~/enums/Messages';

const { credentials } = storeToRefs(useMyUserStore())
const { logout } = useMyUserStore();
const { set } = useToast()
const { push } = useRouter();
const { getPeopleReport } = useMyPeopleStore()
const { getBooksReport } = useMyBooksStore()

async function handleLogout() {
  const response = await logout();
  if (response) {
    set({ title: Messages.SUCCESS, content: Messages.SUCCESS_LOGOUT, schema: 'success' })
    return push("/entrar");
  }
}

</script>
<style scoped>
:deep(.cursor-pointer) {
  cursor: pointer !important;
  user-select: none;
}
</style>