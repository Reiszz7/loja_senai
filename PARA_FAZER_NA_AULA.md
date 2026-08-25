# Parte reservada para fazer na aula

## 1. Preencher os nomes da dupla

- Integrante 1: ______________________________________________
- Integrante 2: ______________________________________________
- Turma: ________________________ Data: _______________________

## 2. Fazer o diagrama de casos de uso

O diagrama nao foi desenhado. Usem estes elementos como roteiro, mas montem o
desenho juntos na ferramenta adotada pelo professor.

**Ator principal:** Vendedor/Usuario.

**Casos de uso sugeridos:**

- Fazer login;
- Cadastrar usuario;
- Cadastrar produto;
- Alterar produto;
- Consultar estoque;
- Cadastrar cliente;
- Consultar CEP (API ViaCEP);
- Realizar venda;
- Adicionar produto ao carrinho;
- Escolher forma de pagamento;
- Ver historico de vendas.

Relacionamentos que vale discutir com o professor:

- `Realizar venda` inclui `Fazer login`;
- `Realizar venda` inclui `Adicionar produto ao carrinho`;
- `Realizar venda` inclui `Escolher forma de pagamento`;
- `Cadastrar cliente` pode incluir `Consultar CEP`;
- A regra “nao vender sem estoque” pode ser escrita como uma anotacao ao lado
  de `Realizar venda`.

## 3. Teste final no computador da escola

- Ajustar `db.properties` para a senha do MySQL da escola;
- Executar `database/schema.sql`;
- Abrir pelo `pom.xml` e aguardar o Maven;
- Entrar com o usuario inicial;
- Testar cadastro, ViaCEP e venda;
- Tirar prints se o professor solicitar evidencias.
