-- Rode este arquivo somente se quiser deixar produtos e clientes prontos
-- para demonstrar. Execute primeiro o schema.sql e depois este arquivo.

USE loja_senai;

INSERT INTO produtos (nome, descricao, preco, estoque) VALUES
('Caderno', 'Caderno universitario de 10 materias', 24.90, 20),
('Caneta azul', 'Caneta esferografica azul', 3.50, 50),
('Mochila', 'Mochila escolar preta', 89.90, 8);

INSERT INTO clientes
(nome, cpf, telefone, email, cep, logradouro, numero, bairro, cidade, uf)
VALUES
('Cliente de Teste', '000.000.000-00', '(11) 99999-9999',
 'cliente@teste.com', '01001-000', 'Praca da Se', '1', 'Se', 'Sao Paulo', 'SP');
