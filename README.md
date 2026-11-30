# Simulador de Investimentos

> API REST em **Java 21 + Spring Boot 4** que simula uma corretora: cada carteira começa com **R$ 10.000 fictícios** e compra e vende ativos reais (ações, FIIs, ETFs e dólar) pelo último preço de mercado. Projeto educativo para aprender a investir sem arriscar dinheiro de verdade.

⚠️ **Simulação educativa.** Nada aqui é recomendação de investimento.

![status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)
![java](https://img.shields.io/badge/Java-21-orange)
![spring](https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen)
![license](https://img.shields.io/badge/licen%C3%A7a-MIT-blue)

## O que o simulador faz

- Cria uma carteira com saldo inicial de R$ 10.000,00
- Compra e vende ativos pela cotação real mais recente (atualizada de hora em hora durante o pregão)
- Calcula preço médio, posição, lucro/prejuízo e patrimônio
- Compara a rentabilidade da carteira com o CDI
- Gera dicas educativas (concentração, diversificação, desempenho vs. CDI), com regras e, depois, com **Spring AI**

## Regras de negócio

1. Toda carteira nasce com R$ 10.000,00.
2. Compra só executa se `quantidade × cotação ≤ saldo`.
3. Venda só executa se a quantidade vendida ≤ quantidade em posição.
4. Preço médio na compra: `(qtdAtual × pmAtual + qtdComprada × preço) ÷ (qtdAtual + qtdComprada)`.
5. Venda não altera o preço médio; gera lucro realizado `(preço de venda − pm) × quantidade`.
6. Patrimônio = saldo + Σ (quantidade × cotação atual).
7. Rentabilidade = (patrimônio − 10.000) ÷ 10.000, comparada ao CDI do período.

## Stack

| Camada | Tecnologia |
| --- | --- |
| Linguagem | Java 21 |
| Framework | Spring Boot 4.1 (Web, Data JPA, Validation, Actuator) |
| Banco | PostgreSQL 17 + Flyway |
| Integrações | brapi (B3), AwesomeAPI (dólar), Banco Central SGS (CDI) via HTTP Service Clients |
| Resiliência | `@Retryable` nativo do Spring Framework 7 |
| IA | Spring AI (dicas educativas) |
| Testes | JUnit 5, Mockito, AssertJ, Testcontainers |
| Docs | springdoc-openapi (Swagger UI) |
| Segurança | Spring Security + JWT |
| Entrega | Docker, GitHub Actions, Render + Neon |

## Arquitetura

Pacotes por funcionalidade (`carteira`, `ativo`, `ordem`, `posicao`, `cotacao`, `dica`, `usuario`), cada um com `domain`, `application`, `infra` e `web`.

- **Domínio rico:** as regras ficam nas entidades (`carteira.debitar()`, `posicao.registrarCompra()`), testáveis sem Spring.
- **Port e adapter nas cotações:** `CotacaoProvider` é a interface; brapi, AwesomeAPI e um provider fake são implementações.
- **O usuário nunca chama API externa:** um job agendado busca as cotações e grava no banco; as ordens leem do banco. Isso respeita o limite gratuito da brapi (~4.000 requisições/mês de 15.000).
- **Dinheiro em `BigDecimal`**, escala 2, `HALF_EVEN`.

## Como rodar

Pré-requisitos: Java 21 e Docker.

```bash
git clone https://github.com/hugosantanadev/Carteira_Investimento.git
cd Carteira_Investimento
./mvnw spring-boot:run
```

O Docker Compose sobe o PostgreSQL automaticamente. No perfil `dev`, as cotações são fictícias: **não precisa de token** para testar.

Para cotações reais, copie `.env.example` para `.env` e preencha `BRAPI_TOKEN`.

- Health check: `http://localhost:8080/actuator/health`
- Swagger: `http://localhost:8080/swagger-ui.html`

## Roadmap

O andamento está nas [Issues](../../issues) e [Milestones](../../milestones):

- [ ] Fase 0 — Setup, Docker e deploy contínuo
- [ ] Fase 1 — Domínio: ativos, carteira, ordens, posição e resumo
- [ ] Fase 2 — Cotações reais, agendamento e resiliência
- [ ] Fase 3 — Qualidade: erros, testes e documentação
- [ ] Fase 4 — Segurança, dicas educativas e produção
- [ ] Fase 5 — Spring AI

## Licença

MIT. Use, estude e adapte à vontade.

---

Feito por [Hugo Santana](https://github.com/hugosantanadev).
