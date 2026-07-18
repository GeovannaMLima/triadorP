# Triador+

Sistema de apoio à priorização de processos judiciais, combinando regras de negócio determinísticas com sugestões geradas por IA , mantendo a decisão final sempre sob controle de uma lógica auditável, nunca da IA sozinha.

![Java](https://img.shields.io/badge/Java-17-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-green) ![Python](https://img.shields.io/badge/Python-FastAPI-blue) ![PHP](https://img.shields.io/badge/PHP-8.3-purple) ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791) ![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)

## Demonstração

![Demonstração do Triador+](docs/demo.gif)


---

## O problema

Instituições públicas e grandes organizações recebem um volume de requerimentos e documentos que cresce mais rápido do que a capacidade humana de triagem manual. No setor jurídico, por exemplo, uma parcela desses processos possui prioridade legal (idosos, doenças graves, urgências), mas identificar isso exige a leitura individual de cada petição, um gargalo operacional crítico.

Este projeto nasceu do meu interesse em explorar como a IA generativa pode apoiar, sem substituir, esse tipo de triagem documental: a IA lê o texto desestruturado e sugere um nível de urgência; mas é uma regra de negócio determinística e auditável que decide o que aquilo significa na prática. Nada de "caixa preta" tomando decisões sensíveis sozinha.

Também construí este projeto como um laboratório prático para integrar sistemas com stacks completamente diferentes, Java, Python e PHP conversando entre si , simulando um cenário muito comum na vida real, onde sistemas legados precisam conviver de forma resiliente com serviços novos e microsserviços de IA.

## O que o sistema faz

1. Um usuário autenticado registra um processo com o texto da petição.
2. Um serviço de IA (Groq/Llama 3.3, com fallback heurístico local) analisa o texto e sugere um score de urgência de 0 a 100, com justificativa.
3. Uma regra determinística decide se o processo é prioritário (`score >= 70`) essa decisão **nunca** é feita pela IA diretamente.
4. Um conector SOAP consulta um sistema legado simulado, enriquecendo o processo com dados de protocolo físico.
5. Tudo fica registrado (inclusive qual modelo de IA gerou qual sugestão), formando uma trilha auditável.
6. Uma interface web mostra a fila já ordenada por prioridade.

## Arquitetura

```mermaid
flowchart TB
    subgraph Cliente
        FE[Frontend<br/>HTML/CSS/JS]
    end

    subgraph API["API Core"]
        JAVA[Java 17 + Spring Boot<br/>Auth JWT · CRUD · Regras de negócio]
    end

    subgraph IA["Serviço de IA"]
        PY[Python + FastAPI<br/>Score via LLM + fallback heurístico]
    end

    subgraph Legado["Sistema Legado Simulado"]
        PHP[PHP + SOAP<br/>Conector de interoperabilidade]
    end

    subgraph Dados
        PG[(PostgreSQL)]
    end

    subgraph Externo["IA Externa"]
        GROQ[Groq API<br/>Llama 3.3 70B]
    end

    FE -->|REST + JWT| JAVA
    JAVA -->|REST| PY
    JAVA -->|SOAP/XML| PHP
    JAVA --> PG
    PY -->|HTTPS| GROQ
    PY -.fallback.-> PY

    style JAVA fill:#f89820,color:#000
    style PY fill:#3776ab,color:#fff
    style PHP fill:#777bb4,color:#fff
    style PG fill:#336791,color:#fff
    style GROQ fill:#f55036,color:#fff
```

Cada serviço roda em seu próprio container Docker, orquestrados por `docker-compose.yml`, comunicando-se por uma rede interna isolada.

## Decisões técnicas que valem explicar

**IA sugere, sistema decide.** O score de urgência vem da IA, mas a regra que transforma esse score em "processo prioritário" é uma classe Java isolada (`PrioridadeCalculator`), testada unitariamente, sem nenhuma dependência de IA. Isso separa claramente responsabilidade e evita que uma alucinação do modelo vire uma decisão automática incontestável.

**Resiliência em camadas.** Se a API de IA falhar (rate limit, timeout, chave inválida), o serviço Python cai automaticamente para um scorer heurístico baseado em palavras-chave. Se o serviço Python inteiro estiver fora do ar, o Java grava um score neutro de contingência e segue o fluxo , a criação de um processo nunca trava por causa da camada de IA. O mesmo princípio se aplica à consulta SOAP: se o sistema legado não responder, o processo é criado do mesmo jeito, com uma situação de "indisponível" sinalizada.

**Por que SOAP, e não só REST.** Sistemas brasileiros de grande porte frequentemente integram via protocolos SOAP legados (como o padrão de interoperabilidade do CNJ). Simulei esse cenário com um serviço PHP para representar como uma arquitetura nova precisa conviver com sistemas legados que não podem simplesmente ser substituídos.

**Autenticação stateless com JWT.** Optei por Spring Security com OAuth2 Resource Server (JWT assinado HS256) em vez de sessão em memória, permitindo que a API escale horizontalmente sem depender de estado compartilhado entre instâncias.

**Auditoria por design.** Toda sugestão de IA é persistida (`auditoria_ia`) com o modelo exato que a gerou , essencial para qualquer sistema que apoie decisões com impacto real sobre pessoas.

## Stack técnica

| Camada | Tecnologia |
|---|---|
| API Core | Java 17, Spring Boot 3.3, Spring Security (JWT/OAuth2 Resource Server), Spring Data JPA |
| Serviço de IA | Python 3.12, FastAPI, httpx, Groq API (Llama 3.3 70B) |
| Sistema legado | PHP 8.3, SOAP nativo |
| Banco de dados | PostgreSQL 16 |
| Frontend | HTML5, CSS3, JavaScript (vanilla, sem framework) |
| Infraestrutura | Docker, Docker Compose |
| Testes | JUnit 5, Mockito, AssertJ, Spring MockMvc |



## Como rodar

### Pré-requisitos
- Docker e Docker Compose
- Uma chave de API da [Groq](https://console.groq.com) (opcional) sem ela, o sistema usa o fallback heurístico automaticamente

### Passos

```bash
git clone <url-do-repositorio>
cd triador-plus
```

Crie o arquivo `.env` na raiz:
```env
POSTGRES_DB=triador
POSTGRES_USER=triador_user
POSTGRES_PASSWORD=troque_esta_senha
JWT_SECRET=troque_esta_chave_por_uma_bem_longa_pelo_menos_32_caracteres
AI_API_KEY=sua_chave_groq_aqui
```

Suba tudo:
```bash
docker compose up --build -d
```

Abra `frontend/index.html` diretamente no navegador.

### Testando a API diretamente

```bash
# Registrar usuário
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"nome":"Seu Nome","email":"voce@exemplo.com","senha":"senha123"}'

# Login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"voce@exemplo.com","senha":"senha123"}'

# Criar processo (use o token retornado no login)
curl -X POST http://localhost:8080/processos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer SEU_TOKEN" \
  -d '{"numeroProcesso":"0001234-56.2026.8.10.0001","classe":"Procedimento Comum","vara":"1a Vara Civel","textoPeticao":"Autor idoso, 68 anos, com doenca grave, requer prioridade urgente."}'
```

## Endpoints principais

| Método | Rota | Descrição | Autenticado |
|---|---|---|---|
| POST | `/auth/register` | Cria um novo usuário | Não |
| POST | `/auth/login` | Autentica e retorna JWT | Não |
| POST | `/processos` | Cria processo, aciona IA e SOAP | Sim |
| GET | `/processos` | Lista fila ordenada por prioridade | Sim |
| GET | `/processos/{id}` | Busca processo por id | Sim |
| GET | `/health` | Health check | Não |

## Rodando os testes

```bash
docker run --rm -v "$(pwd)/java-core:/app" -w /app maven:3.9-eclipse-temurin-17 mvn test
```

## Estrutura do projeto
```text
triador-plus/
├── docker-compose.yml
├── database/
│   └── init.sql
├── java-core/          # API principal (Java/Spring Boot)
│   └── src/main/java/com/triadorplus/core/
│       ├── controller/  # Endpoints REST
│       ├── service/     # Regras de negocio e integracao com IA/SOAP
│       ├── model/       # Entidades JPA
│       ├── repository/  # Acesso a dados
│       ├── dto/          # Contratos de entrada/saida
│       └── config/       # Configuracao de seguranca
├── python-ai/           # Servico de IA (Python/FastAPI)
│   └── app/
│       ├── main.py
│       ├── ai_client.py
│       └── heuristic_scorer.py
├── php-soap/            # Conector SOAP (sistema legado simulado)
│   └── src/
├── frontend/            # Interface web
│   └── index.html
└── docs/
└── demo.gif

```



## Possíveis evoluções

- **Busca Semântica:** Implementação de persistência vetorial (via pgvector) para permitir que o sistema cruze a petição atual com o histórico de processos similares.

- **Integração com Agentes:** Exposição dos endpoints de consulta como ferramentas para agentes externos de IA (utilizando protocolos de contexto, como MCP).

- **Maturidade de Integração:** Evolução do conector SOAP atual (non-WSDL) para um contrato WSDL formal.

- **Observabilidade:** Criação de um dashboard para monitorar a taxa de concordância entre o score sugerido pelo modelo generativo e a regra final aprovada pelo sistema.

## Autor

Desenvolvido por [Geovanna Lima](https://www.linkedin.com/in/geovanna-lima0308)
* [LinkedIn](https://www.linkedin.com/in/geovanna-lima0308)
* [GitHub](https://github.com/GeovannaMLima)

