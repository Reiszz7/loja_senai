# Sistema de Vendas Online — atividade SENAI

Projeto didatico em **Java 17**, com interface grafica **Swing**, banco de dados
**MySQL**, acesso ao banco com **JDBC** e consulta da API publica **ViaCEP**.

O codigo foi separado em pacotes pequenos (`model`, `dao`, `service`, `view` e
`config`) para ficar facil de estudar e de explicar. Nao foram usados frameworks
como Spring ou Hibernate.

## O que foi atendido

- Cadastro e alteracao de produtos;
- Estoque nunca pode ser negativo;
- Uma venda sem estoque suficiente e recusada;
- Cadastro e listagem de clientes;
- Consulta da API ViaCEP para preencher o endereco do cliente;
- Formas de pagamento: dinheiro, PIX, credito e debito;
- Interface grafica feita com Java Swing;
- Venda com cliente, carrinho, total e baixa de estoque;
- Historico das ultimas 50 vendas;
- Banco MySQL com cinco tabelas e chaves estrangeiras;
- Tela de login e cadastro de novos usuarios;
- Senha com no minimo 13 caracteres;
- Senha armazenada como hash BCrypt, nunca em texto puro;
- Comentarios nas partes mais importantes do codigo.

O **diagrama de casos de uso nao esta pronto de proposito**, conforme solicitado:
ele pode ser feito pela dupla durante a aula.

## Programas necessarios

1. IntelliJ IDEA;
2. JDK 17 ou mais recente configurado no IntelliJ;
3. MySQL Server 8;
4. MySQL Workbench (recomendado para executar o SQL);
5. Internet durante o teste do botao ViaCEP.

## Como abrir no IntelliJ

1. Extraia a pasta do projeto, caso ela esteja em um ZIP.
2. No IntelliJ, clique em **File > Open**.
3. Escolha a pasta `sistema-vendas-senai` (a pasta que contem `pom.xml`).
4. Se o IntelliJ perguntar, selecione **Trust Project** e **Load Maven Project**.
5. Espere o download das bibliotecas terminar.
6. Confira em **File > Project Structure > Project SDK** se o JDK 17 esta escolhido.

## Como preparar o MySQL

### Jeito recomendado para a aula

1. Abra o MySQL Workbench e conecte no servidor local.
2. Abra o arquivo `database/schema.sql`.
3. Execute todo o arquivo no botao do raio.
4. Se quiser dados prontos para a apresentacao, execute depois
   `database/dados_demonstracao.sql` **uma unica vez**.

### Configurar usuario e senha do banco

Abra `src/main/resources/db.properties`. O projeto vem assim:

```properties
db.usuario=root
db.senha=
```

Se voce colocou uma senha no usuario `root` durante a instalacao do MySQL,
escreva essa senha depois do sinal de igual. Exemplo:

```properties
db.senha=MinhaSenhaDoMysql
```

Essa e a senha do banco local, nao a senha da tela de login.

## Como executar

1. No painel esquerdo do IntelliJ, abra
   `src/main/java/br/com/senai/vendas/App.java`.
2. Clique no triangulo verde ao lado do metodo `main`.
3. Na tela de login, use:

```text
Usuario: admin
Senha:   admin12345678
```

A senha inicial possui exatamente 13 caracteres. Tambem e possivel clicar em
**Cadastrar usuario** e criar outro acesso; senhas menores sao recusadas.

## Roteiro rapido para testar e apresentar

1. Entre com `admin` / `admin12345678`.
2. Na aba **Produtos**, cadastre um produto com estoque 2.
3. Tente informar estoque negativo: o campo nem permite esse valor.
4. Na aba **Clientes / ViaCEP**, informe o CEP `01001000` e clique em
   **Buscar na API ViaCEP**. O endereco da Praca da Se deve aparecer.
5. Complete nome e CPF e cadastre o cliente.
6. Na aba **Vendas**, selecione o cliente, o produto e uma forma de pagamento.
7. Venda 1 unidade e mostre que o estoque foi reduzido.
8. Tente vender mais unidades do que ha no estoque e mostre a mensagem de recusa.
9. No MySQL Workbench, execute:

```sql
USE loja_senai;
SELECT * FROM produtos;
SELECT * FROM clientes;
SELECT * FROM vendas;
SELECT * FROM itens_venda;
SELECT id, nome_usuario, senha_hash FROM usuarios;
```

Na ultima consulta, mostre que a coluna contem um hash iniciado por `$2a$`, e
nao a senha original.

## Onde esta cada parte

```text
src/main/java/br/com/senai/vendas/
|-- App.java                  inicia o programa
|-- config/                   conexao e criacao das tabelas
|-- dao/                      comandos SQL de cada cadastro/venda
|-- model/                    objetos Produto, Cliente, Usuario etc.
|-- service/                  chamada da API ViaCEP
`-- view/                     telas Swing

database/
|-- schema.sql                criacao do banco e das tabelas
`-- dados_demonstracao.sql    dados opcionais para a apresentacao
```

## Explicacao da regra de estoque

A tela compara a quantidade pedida com o estoque antes de incluir no carrinho.
Na finalizacao, o `VendaDAO` executa a baixa desta forma:

```sql
UPDATE produtos
SET estoque = estoque - ?
WHERE id = ? AND estoque >= ?;
```

Se nao houver estoque, nenhuma linha e alterada e a venda inteira e cancelada
com `rollback`. A tabela de produtos tambem possui `CHECK (estoque >= 0)`.
Essas tres verificacoes impedem estoque negativo.

## API utilizada

O sistema chama o endpoint JSON do ViaCEP:

```text
https://viacep.com.br/ws/01001000/json/
```

Antes da chamada, o Java remove pontuacao e verifica se sobraram 8 numeros.
Se o ViaCEP devolver `erro: true`, o sistema avisa que o CEP nao existe.

Documentacao oficial: https://viacep.com.br/

## Divisao simples da dupla

- Integrante 1 explica login, senha BCrypt, banco e cadastro de produtos.
- Integrante 2 explica ViaCEP, clientes, carrinho, pagamento e venda.
- Os dois elaboram o diagrama de casos de uso e fazem o teste final.

## Observacoes

- O sistema cria as tabelas e o usuario `admin` automaticamente caso ainda nao
  existam, mas executar o `schema.sql` ajuda a demonstrar a parte de banco.
- `dados_demonstracao.sql` nao deve ser executado duas vezes porque o CPF do
  cliente e unico.
- A palavra tecnica correta para senhas e **hash**, embora a atividade use
  “senha criptografada”. O BCrypt e uma solucao comum e apropriada para senhas.
