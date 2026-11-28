# 💊 Sistema de Farmácia

Sistema desktop para uma farmácia, desenvolvido em **Java** com banco de dados **MySQL**, com duas visualizações:

- **Administrador:** gerencia os produtos e consulta o relatório de vendas.
- **Totem de vendas:** autoatendimento onde o cliente se identifica pelo CPF, escolhe os medicamentos e finaliza a compra.

> Projeto acadêmico desenvolvido para a disciplina de **[Programação em Java]** do curso de **Análise e Desenvolvimento de Sistemas**, na **[Faculdade Flamingo]**.

---

## 📑 Sumário

- [Funcionalidades](#-funcionalidades)
- [Tecnologias utilizadas](#-tecnologias-utilizadas)
- [Estrutura do projeto](#-estrutura-do-projeto)
- [Banco de dados](#-banco-de-dados)
- [Como executar](#-como-executar)
- [Como utilizar](#-como-utilizar)
- [Regras de negócio](#-regras-de-negócio)
- [Limitações e melhorias futuras](#-limitações-e-melhorias-futuras)
- [Autor](#-autor)

---

## ✅ Funcionalidades

### Visão do administrador

- Login com usuário e senha
- Listagem de produtos com busca por nome
- Cadastro, edição e remoção de produtos
- Relatório de vendas com data, cliente, CPF e total
- Detalhamento dos itens de cada venda
- Resumo com a quantidade de vendas e o faturamento total

### Visão do totem (cliente)

- Identificação por **CPF** (com validação dos dígitos verificadores)
- Cadastro automático no primeiro acesso (CPF + nome)
- Catálogo de medicamentos com busca por nome (exibe apenas produtos em estoque)
- Carrinho de compras: adicionar, somar quantidades e remover itens
- Verificação de estoque antes de adicionar e ao finalizar
- Finalização da compra com número do pedido
- Atualização automática do estoque após a venda

---

## 🛠 Tecnologias utilizadas

| Tecnologia | Uso |
|---|---|
| **Java** (JDK 11 ou superior) | Linguagem principal |
| **Java Swing** | Interface gráfica (telas do administrador e do totem) |
| **JDBC** | Conexão entre o Java e o banco de dados |
| **MySQL 8** | Banco de dados relacional |
| **MySQL Connector/J** | Driver JDBC do MySQL |
| **MySQL Workbench** | Criação e consulta do banco de dados |
| **IntelliJ IDEA** | IDE utilizada no desenvolvimento |

### Padrões e conceitos aplicados

- Orientação a objetos
- Padrão **DAO** (Data Access Object) para o acesso ao banco
- Separação em camadas: `model`, `dao`, `view` e `util`
- `PreparedStatement` em todas as consultas (proteção contra SQL Injection)
- **Transações** (`commit` / `rollback`) na finalização da venda

---

## 📁 Estrutura do projeto

```
SistemaFarmacia/
└── src/
    ├── app/
    │   └── Main.java
    ├── dao/
    │   ├── AdministradorDAO.java
    │   ├── ClienteDAO.java
    │   ├── Conexao.java
    │   ├── ProdutoDAO.java
    │   └── VendaDAO.java
    ├── model/
    │   ├── Cliente.java
    │   ├── ItemCarrinho.java
    │   ├── ItemVendaResumo.java
    │   ├── Produto.java
    │   └── VendaResumo.java
    ├── util/
    │   └── CpfUtil.java
    └── view/
        ├── TelaInicial.java
        ├── TelaLoginAdmin.java
        ├── TelaAdmin.java
        ├── TelaRelatorioVendas.java
        ├── TelaTotemIdentificacao.java
        └── TelaTotemCompra.java
```

| Pacote | Responsabilidade |
|---|---|
| `app` | Ponto de entrada da aplicação (`Main`) |
| `model` | Classes que representam os dados (Produto, Cliente, etc.) |
| `dao` | Comandos SQL e comunicação com o banco de dados |
| `view` | Telas em Swing |
| `util` | Funções auxiliares (validação e formatação de CPF) |

---

## 🗄 Banco de dados

### Modelo entidade-relacionamento

```mermaid
erDiagram
    CLIENTE ||--o{ VENDA : realiza
    VENDA ||--|{ ITEM_VENDA : contem
    PRODUTO ||--o{ ITEM_VENDA : "esta em"

    CLIENTE {
        int id PK
        varchar nome
        char cpf UK
    }
    PRODUTO {
        int id PK
        varchar nome
        varchar fabricante
        decimal preco
        int estoque
    }
    VENDA {
        int id PK
        int id_cliente FK
        datetime data_hora
        decimal total
    }
    ITEM_VENDA {
        int id PK
        int id_venda FK
        int id_produto FK
        int quantidade
        decimal preco_unitario
    }
    ADMINISTRADOR {
        int id PK
        varchar usuario UK
        varchar senha
    }
```

### Script de criação

Execute o script abaixo no **MySQL Workbench** para criar o banco, as tabelas e os dados iniciais de teste.

```sql
-- ============================================
-- Banco de dados: farmacia
-- ============================================
CREATE DATABASE IF NOT EXISTS farmacia;
USE farmacia;

-- Clientes do totem (identificados pelo CPF, somente números)
CREATE TABLE cliente (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(100) NOT NULL,
  cpf CHAR(11) UNIQUE NOT NULL
);

-- Produtos (medicamentos) cadastrados pelo administrador
CREATE TABLE produto (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(100) NOT NULL,
  fabricante VARCHAR(100),
  preco DECIMAL(10,2) NOT NULL,
  estoque INT NOT NULL DEFAULT 0
);

-- Vendas realizadas no totem
CREATE TABLE venda (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_cliente INT NOT NULL,
  data_hora DATETIME NOT NULL,
  total DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (id_cliente) REFERENCES cliente(id)
);

-- Itens de cada venda (guarda o preço do momento da compra)
CREATE TABLE item_venda (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_venda INT NOT NULL,
  id_produto INT NOT NULL,
  quantidade INT NOT NULL,
  preco_unitario DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (id_venda) REFERENCES venda(id),
  FOREIGN KEY (id_produto) REFERENCES produto(id)
);

-- Administradores do sistema
CREATE TABLE administrador (
  id INT AUTO_INCREMENT PRIMARY KEY,
  usuario VARCHAR(50) UNIQUE NOT NULL,
  senha VARCHAR(100) NOT NULL
);

-- ============================================
-- Dados iniciais para teste
-- ============================================
INSERT INTO administrador (usuario, senha) VALUES ('admin', '1234');

INSERT INTO produto (nome, fabricante, preco, estoque) VALUES
('Dipirona 500mg', 'EMS', 8.90, 50),
('Paracetamol 750mg', 'Medley', 12.50, 40),
('Vitamina C 1g', 'Cimed', 19.90, 30);
```

### Consultas úteis para conferência

```sql
-- Produtos e estoque atual
SELECT id, nome, preco, estoque FROM produto;

-- Clientes cadastrados
SELECT * FROM cliente;

-- Vendas com o nome do cliente
SELECT v.id, v.data_hora, c.nome, v.total
FROM venda v
JOIN cliente c ON c.id = v.id_cliente
ORDER BY v.data_hora DESC;

-- Itens de uma venda (troque o 1 pelo número do pedido)
SELECT p.nome, iv.quantidade, iv.preco_unitario
FROM item_venda iv
JOIN produto p ON p.id = iv.id_produto
WHERE iv.id_venda = 1;

-- Faturamento total
SELECT COUNT(*) AS vendas, SUM(total) AS faturamento FROM venda;
```

---

## 🚀 Como executar

### Pré-requisitos

- [JDK 11](https://adoptium.net/) ou superior instalado
- [MySQL 8](https://dev.mysql.com/downloads/mysql/) e [MySQL Workbench](https://dev.mysql.com/downloads/workbench/)
- [IntelliJ IDEA](https://www.jetbrains.com/idea/) (ou outra IDE Java)
- [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (driver JDBC)

### Passo a passo

**1. Clone o repositório**

```bash
git clone [https://github.com/GYOPIVA/Projeto_Farmacia]
cd SistemaFarmacia
```

**2. Crie o banco de dados**

Abra o MySQL Workbench, conecte na sua instância local e execute o [script de criação](#script-de-criação).

**3. Configure a conexão**

Abra o arquivo `src/dao/Conexao.java` e ajuste a URL, o usuário e a senha do seu MySQL:

```java
private static final String URL = "jdbc:mysql://localhost:3306/farmacia";
private static final String USUARIO = "root";
private static final String SENHA = "sua_senha_aqui";
```

**4. Adicione o driver do MySQL**

No IntelliJ:

1. Vá em **File > Project Structure > Libraries**
2. Clique em **+ > Java** e selecione o arquivo `.jar` do MySQL Connector/J
3. Confirme com **OK**

Se o projeto usar Maven, adicione no `pom.xml`:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>26.10.0</version>
</dependency>
```

**5. Execute a aplicação**

Rode a classe `app.Main`. A tela inicial será exibida com as opções **Administrador** e **Totem de vendas**.

---

## 🧭 Como utilizar

### Acessos de teste

| Perfil | Dado | Valor |
|---|---|---|
| Administrador | Usuário | `admin` |
| Administrador | Senha | `1234` |
| Totem | CPF de teste (válido) | `529.982.247-25` |

### Usando a visão do administrador

1. Na tela inicial, clique em **Administrador** e faça login.
2. A tabela exibe os produtos cadastrados. Use o campo **Buscar** para filtrar por nome.
3. Para **adicionar**, preencha nome, fabricante, preço e estoque e clique em **Adicionar**.
4. Para **editar**, clique em uma linha da tabela, altere os campos e clique em **Atualizar**.
5. Para **remover**, selecione o produto e clique em **Remover**.
6. Clique em **Relatório de vendas** para ver as vendas realizadas. Ao selecionar uma venda, os itens dela aparecem na parte de baixo.

### Usando o totem

1. Na tela inicial, clique em **Totem de vendas**.
2. Informe o **CPF**. No primeiro acesso, informe também o **nome**.
3. No catálogo, selecione um medicamento, escolha a quantidade e clique em **Adicionar ao carrinho**.
4. Para tirar um item, selecione-o no carrinho e clique em **Remover item**.
5. Clique em **Finalizar compra** para concluir. O sistema exibe o número do pedido e volta para a tela de identificação.
6. Para desistir, clique em **Cancelar**.

---

## 📐 Regras de negócio

- O CPF é validado pelos dígitos verificadores e armazenado **somente com números**.
- Cada CPF corresponde a um único cliente.
- O totem só exibe produtos com estoque maior que zero.
- Não é possível adicionar ao carrinho mais unidades do que há em estoque.
- Ao finalizar, a venda, os itens e a baixa do estoque são gravados em **uma única transação**: se algo falhar, nada é salvo.
- O preço de cada item é gravado no momento da venda, então alterações futuras de preço não mudam o histórico.
- Um produto que já foi vendido não pode ser removido, por causa da chave estrangeira em `item_venda`.

---

## 🔧 Limitações e melhorias futuras

Este projeto tem finalidade acadêmica. Pontos que seriam tratados em um sistema real:

- [ ] Guardar a senha do administrador com **hash** (por exemplo, BCrypt), e não em texto puro
- [ ] Tirar as credenciais do banco do código (arquivo de configuração ou variáveis de ambiente)
- [ ] Usar `BigDecimal` no lugar de `double` para valores monetários
- [ ] Integrar formas de pagamento e emissão de nota fiscal
- [ ] Controlar lote e validade dos medicamentos
- [ ] Tratar medicamentos controlados e validação de receita
- [ ] Criar perfis de usuário (administrador, farmacêutico, atendente)
- [ ] Adicionar filtro por período no relatório de vendas
- [ ] Atender às exigências da **LGPD** no tratamento dos dados dos clientes
- [ ] Criar testes automatizados

---

## 👤 Autor

**[Giovany Piveta]**
Estudante de Análise e Desenvolvimento de Sistemas — [Faculdade Flamingo]

- GitHub: [github.com/seu-usuario](https://github.com/GYOPIVA)
- LinkedIn: [linkedin.com/in/seu-perfil](https://linkedin.com/in/giovany-piveta)
