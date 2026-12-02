# DataShield — Data Protection & Security Audit Engine

O **DataShield** é um projeto de portfólio que demonstra uma solução de proteção, validação e auditoria de dados, reunindo mecanismos de segurança e monitoramento em uma aplicação.

A proposta é simular um ambiente de processamento de dados no qual informações sensíveis são verificadas, protegidas e monitoradas, permitindo identificar operações suspeitas e registrar incidentes de segurança.

## Objetivos do projeto

- Validar CPFs utilizando o algoritmo matemático dos dígitos verificadores.
- Bloquear CPFs inválidos.
- Aplicar mascaramento em dados sensíveis.
- Demonstrar práticas relacionadas à proteção de dados e à LGPD.
- Identificar padrões suspeitos de SQL Injection e Prompt Injection.
- Registrar eventos e incidentes de segurança.
- Apresentar métricas em um dashboard com gráficos.

## Funcionalidades

### 1. Validação de CPF
Verifica a estrutura e os dígitos verificadores do CPF, identificando documentos inválidos e registrando bloqueios.

### 2. Mascaramento de dados
Aplica técnicas de ocultação de informações sensíveis, como CPF, e-mail, telefone, cartão de crédito e nome.

### 3. Análise de segurança
Analisa entradas para identificar padrões associados a SQL Injection e Prompt Injection, classificando possíveis ameaças e registrando ocorrências.

### 4. Auditoria de eventos
Mantém registros das operações realizadas, incluindo tipo de evento, status, regra acionada e data de execução.

### 5. Monitoramento de incidentes
Registra incidentes identificados durante o processamento, incluindo tipo, severidade e status.

### 6. Dashboard
Apresenta indicadores de processamento, dados protegidos, CPFs bloqueados e ataques isolados, além de gráficos para acompanhamento das ocorrências.

### 7. Simulação de eventos
Disponibiliza uma simulação de lote de eventos para demonstrar o funcionamento dos mecanismos de proteção e atualização das métricas.

## Tecnologias utilizadas

**Backend**
- Java 21
- Spring Boot 3.5.7
- Spring Web
- Spring Data JPA
- Bean Validation
- Maven
- H2 Database
- JUnit 5

**Frontend**
- HTML5
- CSS3
- JavaScript
- Chart.js

**Ferramentas e ambiente**
- Git e GitHub
- GitHub Pages
- API REST
- Banco de dados H2

## Arquitetura

A aplicação foi organizada em camadas para separar responsabilidades:

- **Controller:** recebe e direciona as requisições HTTP.
- **Service:** concentra as regras de negócio e os mecanismos de proteção.
- **Repository:** realiza a comunicação com o banco de dados.
- **Entity:** representa as estruturas persistidas.
- **DTO:** organiza os dados de entrada e saída da API.
- **Exception:** centraliza o tratamento de erros.

## Endpoints da API

| Método | Endpoint | Finalidade |
|---|---|---|
| POST | `/api/validate/cpf` | Validar CPF |
| POST | `/api/protection/mask` | Mascarar dados |
| POST | `/api/security/scan` | Analisar entradas suspeitas |
| GET | `/api/events` | Consultar eventos |
| GET | `/api/incidents` | Consultar incidentes |
| GET | `/api/dashboard/metrics` | Consultar métricas |

## Execução local

### Pré-requisitos
- Java 21
- Maven

### Iniciar o backend

```bash
mvn spring-boot:run
```

A API ficará disponível em:

```text
http://localhost:8080
```

O banco H2 utiliza persistência em arquivo, conforme a configuração da aplicação.

### Acessar o frontend

Abra o arquivo `index.html` no navegador ou publique os arquivos estáticos no GitHub Pages.

Quando o backend local estiver disponível, o frontend poderá consumir a API. Sem a conexão com o backend, a interface utiliza o modo de demonstração no navegador.

## Demonstração

**Frontend publicado:**

https://thamyres127.github.io/datashield/

## Observações

Este projeto possui finalidade educacional e demonstrativa. As verificações de segurança são baseadas em padrões e regras implementados para simulação, não substituindo ferramentas especializadas de segurança, validações completas de produção ou uma solução corporativa de prevenção a ataques.

## Autoria

Projeto independente desenvolvido para demonstrar conceitos de desenvolvimento backend com Java, APIs REST, persistência de dados, proteção de informações e auditoria de eventos.
