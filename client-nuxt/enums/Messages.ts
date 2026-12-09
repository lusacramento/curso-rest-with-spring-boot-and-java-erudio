export const enum Messages {
  // Success messages
  SUCCESS = "Sucesso",
  SUCCESS_LOGOUT = "Para voltar a acessar, faça login novamente",
  SUCCESS_LOGIN = "A partir de agora já está logado",
  SUCCESS_DELETED = "Dado apagado com sucesso!",
  SUCCESS_ALTERED = "Dados alterados com sucesso",
  SUCCESS_CREATED = "Dados cadastrados com sucesso",
  SUCCESS_DISABLED_PERSON = "Pessoa desabilitada com sucesso",
  SUCCESS_PROCESS_COMPLETED = "Processamento concluído com sucesso.",

  // Alert messages
  ALERT = "Atenção",
  ALERT_REGISTERED_USER = "Usuário Cadastrado com sucesso.\nFaça o login",
  ALERT_DUPLICATED_USER = "Nome de Usuário já cadastrado.\nEscolha outro nome",
  ALERT_SOME_BLANK_FIELD = "Todos os campos devem ser preenchidos",

  // Error messages
  ERROR = "Erro",
  BAD_CREDENTIALS = "Por favor, verifique seu nome de usuário e senha",
  ERROR_DIFFS_PASSWORDS = "As duas senhas tem que ser idênticas",
  ERROR_SERVER = "Houve um erro no servidor",
  ERROR_DELETED = "Houve um erro ao tentar apagar o dado",
  ERROR_NOT_FOUND = "Dados não encontrados",
  ERROR_REPORT = "Não foi possível gerar o relatório",
  ERROR_SIZE_EXCEEDED = "Tamanho de arquivo excedido.",
  ERROR_INVALID_EXTENSION = "Extensão de arquivo inválida.",
  ERROR_FILE_REQUIRED = "Arquivo é obrigatório.",
  ERROR_PROCESS_FAILED = "Erro ao processar arquivo.",
  ERROR_PROCESS_STORE = "Erro ao processar na store:",
  ERROR_FORBIDDEN = "Você não tem acesso para esta operação.",
}
