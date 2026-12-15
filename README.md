# Sistema de Reservas da Biblioteca

Projeto da 2ª Unidade de POO (Java, IFPE).

- **Integrante:** Lucas Nunes de  Oliveira
- **Domínio:** Biblioteca — superclasse abstrata `Ambiente` e subclasses `SalaDeEstudo`, `CabineIndividual`, `SalaDeReuniao`.

## Como compilar e executar
```
javac -d out $(find src -name '*.java')
java -cp out br.edu.ifpe.reservas.app.App
```
Os dados ficam em `dados/ambientes.csv` e `dados/reservas.csv` (UTF-8). Na primeira execução os arquivos não existem e isso não é erro.

## Limites de cada ambiente
| Tipo | Duração máx. | Funcionamento | Antecedência mínima |
|---|---|---|---|
| SalaDeEstudo | 3 h | 07:00 às 22:00 | 0 dia |
| CabineIndividual | 2 h | 08:00 às 20:00 | 1 dia |
| SalaDeReuniao | 4 h | 09:00 às 18:00 | 2 dias |

## Pacotes
`modelo` (Ambiente, subclasses, Reserva, Exportavel, Formatos), `excecao`, `servico` (GerenciadorReservas, ResumoOcupacao), `persistencia` (RepositorioCsv), `app` (App).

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
