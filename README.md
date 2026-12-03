 # Resolve Aqui: Gestor de Demandas Municipais

##  Sobre o projeto
É uma **Plataforma Web** que se caracteriza por ser uma maneira objetiva de estruturar as demandas dos moradores com a possibilidade de resolução pela gestão, em que com o recebimento das ocorrências, organização, classificação e acompanhamento das respostas para agendamento de soluções de acordo com a prioridade da demanda citada, oferece soluções adequadas ou encaminhamentos para os órgãos e entidades competentes que possam despachar corretamente.


##  Objetivos

*  Estruturar e registrar as demandas dos moradores de forma organizada e acessível em um sistema web.

*  Permitir a classificação das ocorrências de acordo com o grau de prioridade e complexidade.

*  Facilitar o acompanhamento das respostas e soluções, com possibilidade de agendamento e monitoramento de prazos.

*  Encaminhar demandas para órgãos ou entidades competentes quando necessário, garantindo a correta destinação das solicitações.

* Promover maior transparência e participação cidadã, permitindo que os moradores acompanhem o status de suas solicitações.

*  Integrar tecnologia e administração pública de maneira eficiente, contribuindo para a melhoria da gestão municipal e da comunicação oficial.


## Tecnologias Utilizadas

O projeto utiliza inicialmente as seguintes tecnologias:                     

**HTML5** para estrutura das páginas;            
**CSS3** para estilização e responsividade;     
**JavaScript** para interatividade e funcionalidades;          
**Git** para o controle de versão;               
**GitHub** para hospedagem do código-fonte;     
**Font Awesome** para os ícones da interface; 

##  Projeto Acadêmico

Projeto desenvolvido como parte das atividades do curso **Tecnologia em Sistemas para Internet**.

**Projeto:** Resolve Aqui: gestor de demandas municipais – Projeto Integrador II.


##  Autoria

**Adriana da Silva Santos**

**Caroline da Silva Morais**


##  Status do projeto

🟡 **Em desenvolvimento**


##  Licença
Este projeto possui finalidade **acadêmica e educacional**.

## Backend e Banco de Dados

O projeto possui uma API REST desenvolvida com:

- **Java 17** – linguagem de programação.
- **Spring Boot** – desenvolvimento da API.
- **Spring Security** – controle de autenticação e autorização.
- **JWT** – autenticação por tokens.
- **Spring Data JPA** – persistência de dados.
- **H2 Database** – banco de dados utilizado no ambiente de desenvolvimento.
- **Maven** – gerenciamento de dependências e compilação.

## Como executar o projeto

### 1. Executar o Backend

1. Abra a pasta `backend/resolve-aqui-api/resolve-aqui-api` no terminal.
2. Execute:

```cmd
mvnw.cmd spring-boot:run
```

A API será disponibilizada em:

`http://localhost:8080`

### 2. Executar o Frontend

Abra o projeto no Visual Studio Code e utilize a extensão Live Server para executar a página:

`frontend/html/login.html`

### 3. Cadastro do primeiro Gestor

O primeiro Gestor deve ser cadastrado durante a configuração inicial do sistema.

1. Configure a variável de ambiente `CHAVE_CADASTRO_INICIAL` no terminal utilizado para iniciar o Backend.
2. Execute o Backend.
3. Acesse a página `frontend/html/primeiro-gestor.html` utilizando o Live Server.
4. Informe os dados do Gestor e a chave secreta configurada.
5. Após o cadastro, acesse o sistema pela tela de login.

**Importante:** o cadastro inicial é permitido somente enquanto não existir nenhum usuário com perfil Gestor. Depois do primeiro cadastro, novas tentativas são bloqueadas automaticamente.

A chave secreta não deve ser publicada no GitHub nem compartilhada no README.

### 4. Cadastro de Servidores e Gestores

Depois da criação do primeiro Gestor, os novos usuários internos devem ser cadastrados exclusivamente pelo painel de Gestão, na opção **Servidores e Gestores**.


