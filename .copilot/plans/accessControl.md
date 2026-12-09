# Implementar controle de acesso a usuários e livros, com base em roles e permissões.

Já tenho instalado no backend do Spring o Spring Security.
Já tenho em meu banco de dados as tabelas de usuários, roles e permissões. Porém, ao cadastrar um usuário, não consigo associar as roles e permissões a ele.
A tabela entitulada "permission", contém as rules ADMIN, MANAGER, E COMMON_USER.
A tabela entitulada "user_permission", contém a relação entre id_usr e id_permission.
Estou definindo as roles como:

- ADMIN: Pode tudo. visualizar, criar, editar e deletar pessoas, usuários e livros.
- MANAGER: Pode visualizar,criar, editar e deletar apenas pessoas e livros.
- COMMON_USER: Pode apenas visualizar pessoas e livros.

Ao fazer o cadastro, associar a role "MANAGER" ao usuário, e ao fazer login, o usuário deve ter acesso apenas as funcionalidades permitidas a essa role.

Quero que você me ajude a fazer um plano de implementação disto.
