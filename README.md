# PetManager

Sistema desktop de gerenciamento de pet shops desenvolvido
como trabalho acadêmico da disciplina de Linguagem de
Programação III do curso de Ciência da Computação do
Instituto Federal do Rio Grande do Sul (IFRS) - Campus Ibirubá.

## Integrantes

- Daniel Diemer Alves
- Julia Daiane Zilio

## 1. Problema

Pequenos pet shops necessitam organizar informações sobre
clientes, animais, serviços e atendimentos. Muitas vezes,
esse controle é realizado manualmente, dificultando a
consulta de informações e a organização dos horários.

## 2. Objetivo

O PetManager tem como objetivo centralizar o gerenciamento
dessas informações em uma aplicação desktop, permitindo
realizar cadastros, organizar agendamentos, acompanhar
atendimentos e visualizar indicadores gerenciais.

## 3. Funcionalidades

### Gerenciamento de clientes

- Cadastro de clientes.
- Consulta e pesquisa de registros.
- Atualização de informações.
- Exclusão de clientes.
- Validação de CPF, telefone e e-mail.
- Verificação de CPF duplicado.

### Gerenciamento de animais

- Cadastro de animais.
- Vinculação do animal ao proprietário.
- Consulta e pesquisa de registros.
- Atualização e exclusão de animais.
- Validação dos campos obrigatórios.

### Gerenciamento de serviços

- Cadastro de serviços.
- Definição de descrição e preço.
- Pesquisa de serviços.
- Atualização e exclusão.
- Validação e formatação de valores monetários.

### Gerenciamento de agendamentos

- Seleção de clientes e seus respectivos animais.
- Seleção do serviço contratado.
- Definição de data e horário.
- Atualização automática do valor.
- Validação de conflitos de horários.
- Consulta, edição e exclusão de agendamentos.
- Cancelamento de atendimentos.
- Controle de status do atendimento.

Os status disponíveis são:

- AGENDADO
- EM_ATENDIMENTO
- CONCLUIDO
- CANCELADO

### Dashboard

- Quantidade de clientes cadastrados.
- Quantidade de animais cadastrados.
- Quantidade de serviços cadastrados.
- Quantidade de atendimentos do dia.
- Total de atendimentos concluídos.
- Valor dos serviços concluídos no mês de agendamento.
- Gráfico de atendimentos por status.
- Consulta da agenda por data.

## 4. Tecnologias utilizadas

| Tecnologia | Finalidade |
|------------|------------|
| Java 21 | Linguagem de programação |
| JavaFX 21 | Interface gráfica desktop |
| FXML | Estrutura das interfaces |
| Scene Builder | Desenvolvimento visual das interfaces |
| CSS | Estilização das telas |
| Maven | Gerenciamento de dependências e compilação |
| Jakarta Persistence (JPA) | Persistência de objetos |
| Hibernate | Implementação da persistência |
| SQLite | Banco de dados relacional |
| Apache NetBeans | Ambiente de desenvolvimento |
| Git | Controle de versão |
| GitHub | Hospedagem do código-fonte |

## 5. Arquitetura do projeto

O sistema utiliza uma arquitetura organizada em camadas,
separando as responsabilidades da aplicação.

- **Model:** entidades e representação dos dados.
- **Repository:** operações de persistência e transações.
- **Service:** regras de negócio e validações.
- **Controller:** integração entre interface e regras de negócio.
- **Persistencia:** gerenciamento do EntityManager.
- **View:** arquivos FXML das interfaces.
- **CSS:** identidade visual da aplicação.

### Estrutura de diretórios

```text
PetManager/
├── src/
│   ├── main/
│   │   ├── java/br/edu/ifrs/petmanager/
│   │   │   ├── controller/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   ├── persistencia/
│   │   │   └── PetManager.java
│   │   └── resources/
│   │       ├── META-INF/
│   │       │   └── persistence.xml
│   │       ├── css/
│   │       └── view/
│   └── test/
│       └── java/
├── docs/
├── .gitignore
├── pom.xml
└── README.md
```

## 6. Modelo de dados

O sistema possui quatro entidades persistentes:

| Entidade | Responsabilidade |
|----------|------------------|
| Cliente | Informações dos proprietários |
| Pet | Informações dos animais |
| Servico | Serviços disponibilizados pelo pet shop |
| Agendamento | Controle dos atendimentos |

### Relacionamentos

- Um cliente pode possuir vários animais.
- Cada animal pertence a um cliente.
- Um animal pode possuir vários agendamentos.
- Um serviço pode estar vinculado a vários agendamentos.
- Cada agendamento está associado a um animal e a um serviço.

Os relacionamentos são implementados utilizando as
anotações da Jakarta Persistence.

## 7. Conceitos de programação utilizados

- Programação Orientada a Objetos.
- Encapsulamento.
- Abstração e separação de responsabilidades.
- Expressões lambda.
- Stream API.
- Tratamento de exceções.
- Enumerações.
- Coleções de objetos.
- ObservableList.
- Bindings.
- Listeners.
- Persistência de objetos.
- Transações com commit e rollback.

## 8. Como executar o projeto

### Pré-requisitos

- Java JDK 21.
- Apache Maven.
- Git, caso o projeto seja obtido por clonagem.

O Apache NetBeans é recomendado, mas não é obrigatório.

### Clonar o repositório

```bash
git clone https://github.com/Daniel-Diemer/PetManager.git
```

### Acessar o diretório

```bash
cd PetManager
```

### Compilar o projeto

```bash
mvn clean package
```

### Executar a aplicação

```bash
mvn javafx:run
```

### Executar pelo NetBeans

1. Abra o Apache NetBeans.
2. Selecione File > Open Project.
3. Localize a pasta PetManager.
4. Abra o projeto Maven.
5. Clique com o botão direito sobre o projeto.
6. Selecione Run Maven > Goals.
7. Informe clean javafx:run.
8. Execute o projeto.

## 9. Banco de dados

O sistema utiliza SQLite como banco de dados local,
integrado ao Hibernate por meio da Jakarta Persistence.

O arquivo petmanager.db é criado automaticamente
durante a inicialização da persistência.

A configuração está localizada em:

```text
src/main/resources/META-INF/persistence.xml
```

Não é necessário instalar um servidor de banco de dados.

O banco de dados local não é versionado no GitHub.
Uma nova instalação inicia com as tabelas criadas
automaticamente e sem os registros cadastrados
em outras instalações.

## 10. Diagrama de classes

O diagrama representa as entidades do sistema, seus atributos, métodos e relacionamentos.

![Diagrama de classes UML](docs/diagrama-classes.png)

## 11. Interfaces do sistema

### Dashboard

![Dashboard](docs/painel.jpg)

### Cadastro de clientes

![Clientes](docs/cadastro_cliente.jpg)

### Cadastro de animais

![Animais](docs/cadastro_animal.jpg)

### Cadastro de serviços

![Serviços](docs/cadastro_servico.jpg)

### Gerenciamento de agendamentos

![Agendamentos](docs/controle_atendimentos.jpg)

## 12. Vídeo de apresentação

O vídeo apresenta as principais funcionalidades do sistema, a navegação entre as telas, as operações de cadastro, a persistência dos dados, os relacionamentos e a arquitetura do código.

[Assistir ao vídeo de apresentação](https://youtu.be/mMg5TroLB0E)

## 13. Informações acadêmicas

- Instituição: Instituto Federal do Rio Grande do Sul.
- Campus: Ibirubá.
- Curso: Ciência da Computação.
- Disciplina: Linguagem de Programação III.
- Ano: 2026.

---

Projeto desenvolvido para fins acadêmicos.