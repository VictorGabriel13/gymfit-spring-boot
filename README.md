# ⚡ GymFit

> **Disciplina hoje, resultados amanhã.**

Sistema web para academia, com loja, planos, treinos e agendamento de aulas. Projeto da disciplina de Programação para a Internet, do curso Técnico em Informática do **IFRN – Campus Lajes**.

## ✨ Funcionalidades

**👤 Aluno**
- Cadastro e login, com validação no servidor e senha criptografada (BCrypt)
- Assinatura de planos (Básico, Plus e Premium)
- Loja com carrinho, promoções e cupons de desconto
- Perfil com foto, plano, pedidos, treinos e aulas
- Agendamento de aulas com um personal

**🏋️ Personal**
- Lista de alunos com objetivo e plano
- Criação, edição e exclusão de treinos
- Histórico de treinos concluídos
- Aceite ou recusa de aulas

**🛡️ Administrador**
- Confirmação de assinaturas e pedidos
- Controle de estoque, vendas, promoções e fotos dos produtos
- Criação de cupons
- Gestão de cargos e horas dos personais
- Alunos cadastrados na semana

## 🛠️ Tecnologias

- Java 21 e Spring Boot 3.5.6
- Spring Security, Spring Data JPA e Bean Validation
- Thymeleaf e Bootstrap 5
- MySQL
- Maven

## 🚀 Como rodar

**1. Pré-requisitos:** JDK 21 e MySQL em execução.

**2. Clone o projeto:**

```bash
git clone https://github.com/VictorGabriel13/gymfit-spring-boot.git
cd gymfit-spring-boot
```

**3. Crie o banco:**

```sql
CREATE DATABASE gymfit;
```

**4. Configure as variáveis de ambiente.** No IntelliJ, em *Run > Edit Configurations > Environment variables*:

| Variável            | Para que serve                 |
|---------------------|--------------------------------|
| `DB_PASSWORD`       | Senha do MySQL                 |
| `ADMIN_PASSWORD`    | Senha do administrador inicial |
| `NATANAEL_PASSWORD` | Senha do personal Natanael     |
| `SARA_PASSWORD`   | Senha da personal Sara         |
| `LENILSON_PASSWORD`   | Senha do personal Lenilson     |

**5. Execute** a aplicação pela IDE, ou pelo terminal com as variáveis definidas:

```bash
./mvnw spring-boot:run      # Linux e macOS
.\mvnw.cmd spring-boot:run  # Windows
```

**6. Acesse** http://localhost:8080

Na primeira execução são criados os planos, produtos, exercícios, o administrador (`admin@gymfit.com`) e três personais.

## 🔐 Acesso por perfil

| Rotas | Quem acessa |
|---|---|
| Home, login e cadastro | Todos |
| `/api/user/**` | Usuários logados |
| `/api/trainer/**` | Personal e administrador |
| `/api/admin/**` | Administrador |

## 📁 Organização

```
src/main/java/com/ifrn/academia
├── Models/         entidades do banco
├── entities/       enums
├── Repositories/   acesso aos dados
├── Service/        regras de negócio
├── controller/     rotas
├── dto/            dados de formulários
└── WebConfig/      segurança, uploads e dados iniciais
```

As fotos enviadas ficam na pasta `uploads/`, que não vai para o Git.

## 🚧 Próximos passos

- [ ] Recuperação de senha por e-mail (hoje é simulada)
- [ ] Ajustes nos objetivos do aluno (opção e tradução)

## 👨‍💻 Autores

- **Victor Gabriel** – [@VictorGabriel13](https://github.com/VictorGabriel13)
- **Lenilson Barbosa** – [@joselenilson-ux](https://github.com/joselenilson-ux)
- **Natanael Barbosa** – [@natanaelribeiro-ship-it](https://github.com/natanaelribeiro-ship-it)
- **Sara Forte** – [@sarasforte](https://github.com/sarasforte)