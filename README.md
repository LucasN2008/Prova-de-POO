# Sistema de Reservas da Biblioteca

Projeto desenvolvido para a 2ª Unidade da disciplina de Programação Orientada a Objetos no IFPE.

- **Integrantes:** Lucas Nunes de Oliveira e João Gabriel
- **Domínio:** Biblioteca — superclasse abstrata `Ambiente` e subclasses `SalaDeEstudo`, `CabineIndividual`, `SalaDeReuniao`.

## Propósito

Este sistema permite gerenciar ambientes de uma biblioteca e suas reservas por meio de uma interface de linha de comando (CLI). O usuário pode cadastrar ambientes, criar e cancelar reservas, consultar a agenda de um dia, calcular a ocupação por ambiente e listar os solicitantes distintos.

O projeto demonstra conceitos de POO, como abstração, herança, polimorfismo, interfaces, exceções verificadas e separação de responsabilidades. Antes de confirmar uma reserva, o sistema valida datas, horários, duração, antecedência mínima, funcionamento do ambiente e conflitos de horário.

## Tecnologias utilizadas

- **Java 16 ou superior** — linguagem principal.
- **Biblioteca `java.time`** — representação e validação de datas e horários.
- **CSV UTF-8** — persistência simples dos ambientes e reservas em arquivos locais.
- **Terminal/console** — interface textual, sem framework gráfico ou web.
- **JDK** — compilação manual com `javac`, sem Maven ou Gradle.

## Como compilar e executar

```bash
javac -d out $(find src -name '*.java')
java -cp out br.edu.ifpe.reservas.app.App
```

Execute os comandos a partir da raiz do repositório. Os dados são armazenados em `dados/ambientes.csv` e `dados/reservas.csv`. Na primeira execução, os arquivos podem não existir; nesse caso, o programa usa os ambientes padrão e cria os arquivos ao sair.

## Estrutura do projeto

```text
Prova-de-POO/
├── dados/
│   ├── ambientes.csv
│   └── reservas.csv
├── src/br/edu/ifpe/reservas/
│   ├── app/
│   ├── excecao/
│   ├── modelo/
│   ├── persistencia/
│   └── servico/
├── .gitignore
└── README.md
```

### Pastas e arquivos principais

| Caminho | Função |
|---|---|
| `src/br/edu/ifpe/reservas/app/App.java` | Ponto de entrada da aplicação (`main`). Exibe o menu, lê os dados digitados, chama o gerenciador e trata os erros apresentados ao usuário. |
| `src/br/edu/ifpe/reservas/modelo/` | Contém as entidades e os contratos do domínio. |
| `Ambiente.java` | Classe abstrata que representa um ambiente; define código, nome, capacidade e os métodos abstratos de regras. |
| `SalaDeEstudo.java`, `CabineIndividual.java`, `SalaDeReuniao.java` | Subclasses de `Ambiente` que fornecem duração máxima, horário de funcionamento e antecedência específicos de cada tipo. |
| `Reserva.java` | Representa uma reserva, incluindo ambiente, solicitante, data, horários e finalidade. Também identifica conflitos de horário. |
| `Exportavel.java` | Interface que exige dos objetos a conversão de seus dados para uma linha CSV. |
| `Validacao.java` | Centraliza validações compartilhadas de textos. |
| `Formatos.java` | Define os formatos rigorosos de data e hora e realiza suas conversões. |
| `src/br/edu/ifpe/reservas/servico/GerenciadorReservas.java` | Implementa as regras de negócio: cadastro, reserva, cancelamento, consultas, ocupação e restauração dos dados. |
| `ResumoOcupacao.java` | `record` usado para informar o total de horas e o número de reservas de um ambiente. |
| `src/br/edu/ifpe/reservas/persistencia/RepositorioCsv.java` | Lê e escreve ambientes e reservas nos arquivos CSV, ignorando linhas vazias ou inválidas. |
| `src/br/edu/ifpe/reservas/excecao/` | Contém as exceções usadas para regras de reserva e conflitos de horário. |
| `dados/` | Mantém os arquivos CSV usados para persistir o estado da aplicação. |
| `.gitignore` | Ignora arquivos `.class` e a pasta de compilação `out/`. |
| `README.md` | Documenta o propósito, uso, estrutura e decisões principais do projeto. |

## Limites de cada ambiente

| Tipo | Duração máx. | Funcionamento | Antecedência mínima |
|---|---|---|---|
| SalaDeEstudo | 3 h | 07:00 às 22:00 | 0 dia |
| CabineIndividual | 2 h | 08:00 às 20:00 | 1 dia |
| SalaDeReuniao | 4 h | 09:00 às 18:00 | 2 dias |

## Decisões de projeto

- Limites por tipo vêm de métodos abstratos sobrescritos (polimorfismo); o gerenciador só conhece `Ambiente`.
- `hoje` é parâmetro de `reservar`, o que deixa a regra testável.
- Datas validadas com `ResolverStyle.STRICT` (31/02 é recusada); datas passadas e antecedência mínima também.
- Exceções verificadas lançadas nas regras e tratadas apenas no menu (`App`).
- `;` é rejeitado em qualquer texto digitado, pois é o separador do CSV.
- Linhas em branco ou inválidas nos CSV são ignoradas ao carregar.
- Próximo número de reserva = maior número existente + 1.

## Uso de IA
"Usei o Claude como apoio para gerar a estrutura inicial do projeto e explicar o código. Li, testei e estudei o código para explicá-lo na arguição."
