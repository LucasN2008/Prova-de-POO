# Sistema de Reservas da Biblioteca

Projeto desenvolvido para a 2ª Unidade da disciplina de Programação Orientada a Objetos no IFPE.

- **Integrantes:** Lucas Nunes de Oliveira e João Gabriel
- **Domínio:** Biblioteca, com a classe abstrata `Ambiente` e os tipos `SalaDeEstudo`, `CabineIndividual` e `SalaDeReuniao`.

## Propósito

O sistema permite gerenciar ambientes reserváveis de uma biblioteca por meio de uma interface de linha de comando (CLI). É possível cadastrar ambientes, criar e cancelar reservas, consultar a agenda de uma data, calcular o tempo de ocupação dos ambientes e listar os solicitantes distintos.

Além de executar essas operações, o programa valida as informações antes de confirmar uma reserva. São verificadas a validade da data e dos horários, a antecedência mínima exigida para o tipo de ambiente, a duração máxima, o horário de funcionamento e a existência de outra reserva no mesmo período.

O projeto demonstra conceitos de Programação Orientada a Objetos, incluindo abstração, encapsulamento, herança, polimorfismo, interfaces, exceções verificadas, coleções e separação de responsabilidades.

## Tecnologias utilizadas

- **Java 16 ou superior:** linguagem principal. A versão 16 é necessária, entre outros motivos, pelo uso de `record` em `ResumoOcupacao`.
- **`java.time`:** biblioteca padrão usada para datas, horários e durações (`LocalDate`, `LocalTime` e `Duration`).
- **CSV UTF-8:** formato simples usado para persistir os ambientes e as reservas em arquivos locais.
- **Terminal/console:** interface de interação com o usuário.
- **JDK:** ferramentas de compilação e execução Java. O projeto não utiliza Maven nem Gradle.

## Como compilar e executar no PowerShell
 
```bash
New-Item -ItemType Directory -Force out | Out-Null
$arquivos = Get-ChildItem -Path .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d .\out $arquivos
java -cp .\out br.edu.ifpe.reservas.app.App
```

O primeiro comando compila todos os arquivos `.java` encontrados em `src` e grava os arquivos compilados na pasta `out`. O segundo inicia a classe `App`.

Na inicialização, o sistema tenta carregar `dados/ambientes.csv` e `dados/reservas.csv`. Se ainda não houver ambientes cadastrados, ele cria três ambientes padrão. Ao escolher a opção `0` para sair, o programa salva o estado atual nos arquivos CSV. Por isso, execute-o a partir da raiz do projeto para que os caminhos relativos da pasta `dados` apontem para o local esperado.

## Estrutura do projeto

```text
Prova-de-POO/
├── dados/
│   ├── ambientes.csv
│   └── reservas.csv
├── src/br/edu/ifpe/reservas/
│   ├── app/
│   │   └── App.java
│   ├── excecao/
│   │   ├── ConflitoDeHorarioException.java
│   │   └── RegraDeReservaException.java
│   ├── modelo/
│   │   ├── Ambiente.java
│   │   ├── CabineIndividual.java
│   │   ├── Exportavel.java
│   │   ├── Formatos.java
│   │   ├── Reserva.java
│   │   ├── SalaDeEstudo.java
│   │   ├── SalaDeReuniao.java
│   │   └── Validacao.java
│   ├── persistencia/
│   │   └── RepositorioCsv.java
│   └── servico/
│       ├── GerenciadorReservas.java
│       └── ResumoOcupacao.java
├── .gitignore
└── README.md
```

## Fluxo de funcionamento

1. `App.main` inicia a aplicação e chama `carregarDados()`.
2. `RepositorioCsv` lê os arquivos de ambientes e reservas, caso existam.
3. `GerenciadorReservas.restaurar()` coloca os dados lidos nas coleções usadas durante a execução e calcula o próximo número de reserva.
4. Se não houver ambientes carregados, `App.preCadastrar()` cria uma sala de estudo, uma cabine individual e uma sala de reunião.
5. O programa mostra o menu e aguarda uma opção. O `App` lê as informações e encaminha a operação ao `GerenciadorReservas`.
6. Para criar uma reserva, o gerenciador verifica as regras do ambiente, os dados da reserva e possíveis conflitos antes de adicioná-la à lista.
7. Ao sair, `App.salvarDados()` pede ao repositório que grave os objetos nos arquivos CSV.

A separação é intencional: `App` cuida da conversa com o usuário; o serviço aplica as regras; as classes do modelo representam os dados; e o repositório lê e grava arquivos.

## Explicação dos arquivos e das funções

### `app/App.java` — interface de linha de comando

É o ponto de entrada do sistema e conecta as entradas do usuário às outras camadas. A classe não implementa as regras de reserva: ela coleta dados, chama o gerenciador e exibe resultados ou mensagens de erro.

- **Campos `TECLADO`, `GERENCIADOR`, `REPOSITORIO` e `HOJE`:** mantêm, respectivamente, o leitor do terminal, o serviço de reservas, o repositório de CSV e a data atual usada durante a execução.
- **`main(String[] args)`:** carrega os dados, exibe a data, repete o menu até a opção de saída e trata exceções conhecidas para que um erro de operação não encerre imediatamente o programa. Antes de terminar, chama a rotina de salvamento.
- **`carregarDados()`:** lê os ambientes, monta um mapa de ambientes indexado pelo código para que as reservas possam encontrar seus ambientes e restaura os dados no gerenciador. Se não houver ambientes, solicita o cadastro padrão.
- **`salvarDados()`:** obtém as listas atuais do gerenciador e solicita ao repositório que as grave. Trata e informa falhas de entrada/saída (`IOException`).
- **`preCadastrar()`:** cria três ambientes iniciais — sala de estudo, cabine individual e sala de reunião — para que o usuário possa experimentar o programa sem cadastrar tudo manualmente.
- **`mostrarMenu()`:** mostra as opções disponíveis e as quantidades atuais de ambientes e reservas.
- **`executar(int opcao)`:** direciona cada opção do menu à função correspondente. A opção de listar ambientes imprime os ambientes; uma opção desconhecida exibe uma mensagem informativa.
- **`cadastrarAmbiente()`:** pergunta tipo, código, nome e capacidade. Cria a subclass correspondente e pede ao gerenciador que valide e cadastre o objeto.
- **`reservar()`:** lê os dados da reserva, converte data e horários com `Formatos` e chama `GerenciadorReservas.reservar()`. Só mostra a confirmação se o serviço aceitar a solicitação.
- **`cancelar()`:** lê o número da reserva e chama o serviço para removê-la. A reserva removida é exibida como confirmação.
- **`agendaDoDia()`:** lê uma data, solicita ao gerenciador as reservas daquele dia e imprime os resultados em ordem de horário. Se não houver reservas, informa isso ao usuário.
- **`horasPorAmbiente()`:** obtém os resumos de ocupação e mostra o total de horas e a quantidade de reservas por ambiente.
- **`solicitantes()`:** exibe a quantidade e os nomes distintos dos solicitantes registrados nas reservas.
- **`lerTexto(String mensagem)`:** mostra uma pergunta e lê uma linha inteira. É usado para receber textos que podem conter espaços, como nomes e finalidades.
- **`lerInteiro(String mensagem)`:** repete a leitura até receber um número inteiro válido, evitando que uma entrada textual inválida interrompa o menu.

### `modelo/Ambiente.java` — classe abstrata base

Representa as informações que todos os ambientes têm em comum: código, nome e capacidade. É abstrata porque o sistema trabalha com tipos específicos de ambiente, cada um com suas próprias regras.

- **Construtor `Ambiente(...)`:** valida código e nome com `Validacao.texto()`, converte o código para maiúsculas e rejeita capacidade menor ou igual a zero. Os atributos são `final` para não serem alterados depois da criação.
- **`getCodigo()`, `getNome()` e `getCapacidade()`:** permitem consultar os campos privados sem expor acesso direto para modificá-los.
- **`tipo()`, `duracaoMaxima()`, `abertura()`, `fechamento()` e `antecedenciaMinimaDias()`:** métodos abstratos implementados pelas subclasses. Dessa forma, o gerenciador pode aplicar as regras sem precisar testar manualmente o tipo concreto de cada objeto.
- **`paraCsv()`:** transforma os dados comuns e o tipo do ambiente em uma linha separada por ponto e vírgula.
- **`toString()`:** cria uma descrição legível do ambiente para exibição no terminal.

### `modelo/SalaDeEstudo.java` — tipo de ambiente

Herda os campos, validações e métodos comuns de `Ambiente`. Seu construtor encaminha código, nome e capacidade para `super(...)`. Implementa as regras específicas: duração máxima de três horas, funcionamento das 07:00 às 22:00 e antecedência mínima de zero dias. O método `tipo()` identifica o objeto como `SalaDeEstudo`, inclusive para persistência em CSV.

### `modelo/CabineIndividual.java` — tipo de ambiente

Também herda de `Ambiente` e encaminha os dados básicos ao construtor da superclasse. Define duração máxima de duas horas, funcionamento das 08:00 às 20:00 e antecedência mínima de um dia. Seu método `tipo()` fornece a identificação usada pelo sistema e pelo arquivo CSV.

### `modelo/SalaDeReuniao.java` — tipo de ambiente

Herda os dados e validações comuns e define as regras da sala de reunião: duração máxima de quatro horas, funcionamento das 09:00 às 18:00 e antecedência mínima de dois dias. O método `tipo()` identifica essa subclass na aplicação e na persistência.

### `modelo/Reserva.java` — entidade de reserva

Representa uma reserva com número, ambiente, solicitante, data, horário inicial, horário final e finalidade. Seus campos são privados e imutáveis após a criação.

- **Construtor `Reserva(...)`:** verifica número positivo, campos obrigatórios, textos válidos e se o horário final ocorre depois do inicial. Ele protege o modelo para que uma reserva com intervalo impossível não seja criada.
- **Getters `getNumero()`, `getAmbiente()`, `getSolicitante()`, `getData()`, `getInicio()`, `getFim()` e `getFinalidade()`:** disponibilizam os dados necessários a consultas, validações e apresentação sem permitir mudanças diretas nos campos.
- **`duracao()`:** calcula a diferença entre o início e o fim. O serviço usa o resultado para verificar o limite máximo e somar o tempo ocupado.
- **`conflitaCom(Reserva outra)`:** retorna se outra reserva ocupa o mesmo ambiente, no mesmo dia, com intervalo sobreposto. Reservas consecutivas são aceitas: uma terminar às 15:00 e a seguinte começar às 15:00 não é conflito.
- **`paraCsv()`:** converte a reserva em uma linha com número, código do ambiente, solicitante, data, horários e finalidade.
- **`toString()`:** monta uma descrição curta e legível da reserva para o terminal.

### `modelo/Exportavel.java` — contrato de exportação

Define a interface `paraCsv()`. Uma interface especifica uma operação que uma classe deve oferecer, sem dizer como ela será implementada. `Ambiente` e `Reserva` implementam esse contrato, permitindo que o repositório grave ambos sem precisar conhecer todos os detalhes de cada tipo.

### `modelo/Formatos.java` — conversão de datas, horários e durações

Centraliza os padrões de apresentação e conversão para evitar que cada parte do programa interprete datas e horas de um jeito diferente.

- **`DATA`:** formata e interpreta datas no padrão `dd/MM/uuuu`.
- **`HORA`:** formata e interpreta horários no padrão `HH:mm`.
- **`ResolverStyle.STRICT`:** faz a validação rigorosa, recusando datas inexistentes como 31/02.
- **`lerData(String texto)`:** remove espaços externos e converte o texto para `LocalDate`. Se o valor não corresponder a uma data válida, lança `RegraDeReservaException` com uma mensagem compreensível.
- **`lerHora(String texto)`:** converte o texto para `LocalTime` e transforma uma entrada inválida em uma exceção de regra.
- **`formatarDuracao(Duration duracao)`:** transforma uma duração em uma representação textual, como `2h30min`, para apresentar ocupação e limites ao usuário.
- **Construtor privado:** impede que a classe utilitária seja instanciada; seus formatadores e funções são estáticos.

### `modelo/Validacao.java` — validação compartilhada de texto

É uma classe utilitária de acesso interno ao pacote `modelo`. O construtor é privado porque não há estado para guardar em um objeto.

- **`texto(String rotulo, String valor)`:** rejeita valor nulo, vazio ou composto apenas por espaços. Também proíbe `;`, separador utilizado nos arquivos CSV. Se estiver válido, devolve o texto sem espaços no início ou no fim. O rótulo permite que a mensagem de erro indique qual campo está inválido.

### `servico/GerenciadorReservas.java` — regras e operações

Mantém os ambientes em um `Map`, para buscá-los pelo código, e as reservas em uma lista. Essa classe concentra as regras do domínio, mantendo-as fora da interface de terminal e do código de leitura dos CSV.

- **`cadastrar(Ambiente ambiente)`:** impede o cadastro de outro ambiente com o mesmo código e registra o novo objeto.
- **`buscar(String codigo)`:** normaliza o código digitado (remove espaços e usa maiúsculas) e devolve o ambiente encontrado. Se não existir, lança uma exceção de regra.
- **`reservar(...)`:** busca o ambiente, cria a reserva, valida data e antecedência, valida duração e funcionamento, procura sobreposições e, se todas as verificações passarem, adiciona a reserva e avança o contador. A reserva não entra na lista caso alguma regra falhe.
- **`validarData(...)`:** rejeita datas anteriores à data atual e calcula os dias de antecedência para comparar com o mínimo definido pelo tipo de ambiente.
- **`validarLimites(...)`:** compara a duração da reserva com `duracaoMaxima()` e verifica se início e fim ficam dentro do horário de funcionamento. Os limites vêm do ambiente concreto por polimorfismo.
- **`cancelar(int numero)`:** localiza a reserva pelo número, remove e retorna o objeto. Se o número não existir, informa o erro por exceção.
- **`listarPorData(LocalDate data)`:** seleciona as reservas de uma data e ordena o resultado pelo horário inicial.
- **`listarPorData(LocalDate data, String codigo)`:** sobrecarga que primeiro valida o ambiente e depois filtra a agenda do dia para apresentar somente as reservas dele.
- **`totalPorAmbiente()`:** soma as durações das reservas por código de ambiente e retorna um mapa de totais.
- **`resumoOcupacao()`:** combina os ambientes cadastrados com seus totais e contagens de reservas. Ambientes sem reservas recebem duração zero; a lista final é ordenada pelo código.
- **`solicitantesDistintos()`:** coleta os nomes em um `Set`, que evita duplicatas, e devolve o conjunto de solicitantes.
- **`restaurar(...)`:** recebe os objetos carregados pelo repositório, registra os ambientes e as reservas e ajusta o próximo número para ser maior que o maior número já utilizado.
- **`quantidadeAmbientes()` e `quantidadeReservas()`:** informam quantos objetos estão registrados; o menu usa esses valores para mostrar o estado atual.
- **`listarAmbientes()` e `listarReservas()`:** devolvem novas listas em vez de expor diretamente as coleções internas. A lista de ambientes é ordenada por código.

O parâmetro `hoje` do método `reservar()` é fornecido por quem chama o serviço. Isso evita depender diretamente do relógio do sistema dentro da regra e facilita testes com datas controladas.

### `servico/ResumoOcupacao.java` — resultado de consulta

É um `record` imutável que transporta o código e o nome do ambiente, a duração total reservada e a quantidade de reservas. Ele não gerencia reservas; serve como estrutura de resultado para a consulta de ocupação.

- **`codigo()`, `nome()`, `total()` e `quantidadeReservas()`:** são os acessores gerados pelo próprio record.
- **`horasTexto()`:** delega a conversão da duração para `Formatos.formatarDuracao()`, oferecendo à interface um texto pronto para exibição.

### `persistencia/RepositorioCsv.java` — leitura e gravação

Controla os caminhos dos dois arquivos CSV e converte entre linhas de texto e objetos do modelo. Não decide se uma reserva é permitida; essa responsabilidade pertence ao serviço.

- **Construtor `RepositorioCsv(Path pasta)`:** deriva os caminhos `ambientes.csv` e `reservas.csv` a partir da pasta recebida.
- **`salvar(...)`:** cria a pasta, se necessário, e grava as coleções de ambientes e reservas nos arquivos correspondentes.
- **`gravar(...)`:** percorre os objetos exportáveis, chama `paraCsv()` em cada um e escreve as linhas em UTF-8.
- **`carregarAmbientes()`:** retorna uma lista vazia se o arquivo ainda não existir. Caso exista, lê cada linha, ignora linhas vazias, tenta criar o ambiente e ignora registros inválidos para que um registro malformado não impeça a abertura do sistema.
- **`carregarReservas(Map<String, Ambiente> ambientes)`:** lê as linhas das reservas e usa o mapa recebido para associar cada reserva ao objeto ambiente correto. Arquivos inexistentes resultam em lista vazia; linhas inválidas ou ligadas a ambientes desconhecidos são ignoradas.
- **`criarAmbiente(String[] campos)`:** valida a quantidade de campos, converte a capacidade e escolhe a subclass com base no primeiro campo da linha.
- **`criarReserva(String[] campos, Map<String, Ambiente> ambientes)`:** valida a quantidade de campos, localiza o ambiente, converte número, data e horários e constrói o objeto `Reserva`.

Os arquivos usam `;` como separador e codificação UTF-8. O projeto rejeita esse separador nos textos digitados para que os campos não se misturem durante a leitura.

### `excecao/RegraDeReservaException.java` — erros de regras

Exceção verificada usada para indicar que uma regra do sistema foi violada, por exemplo: código inexistente, código duplicado, data passada, antecedência insuficiente, duração acima do limite ou horário fora do funcionamento. A mensagem é repassada ao construtor de `Exception` e depois apresentada pelo `App`.

### `excecao/ConflitoDeHorarioException.java` — conflito entre reservas

Exceção verificada específica para sobreposição de horários. Separá-la de `RegraDeReservaException` permite distinguir uma reserva em horário ocupado de outros problemas, como data inválida ou ambiente inexistente.

## Limites de cada ambiente

| Tipo | Duração máxima | Funcionamento | Antecedência mínima |
|---|---:|---|---:|
| `SalaDeEstudo` | 3 horas | 07:00 às 22:00 | 0 dia |
| `CabineIndividual` | 2 horas | 08:00 às 20:00 | 1 dia |
| `SalaDeReuniao` | 4 horas | 09:00 às 18:00 | 2 dias |

Os horários de funcionamento definem o intervalo permitido para a reserva: o início não pode ser antes da abertura e o término não pode ultrapassar o fechamento.

## Como testar uma reserva pelo menu

1. Compile e execute o programa seguindo os comandos da seção **Como compilar e executar**.
2. Digite `2` para selecionar a opção **Reservar**.
3. Informe o código de um ambiente existente, o nome do solicitante, uma data, os horários e a finalidade.
4. Para usar a sala de estudo padrão, informe o código `SE01`. Escolha uma data não passada e um horário entre 07:00 e 22:00, com duração de até três horas.
5. Se o sistema confirmar a reserva, ela aparece na agenda e nas consultas de ocupação. Digite `0` para sair e salvar os dados.

A reserva será recusada se violar os limites do ambiente ou se coincidir com outra reserva do mesmo ambiente e data. Reservas de ambientes diferentes podem ocorrer no mesmo horário.

## Decisões de projeto e conceitos de POO

- **Abstração:** `Ambiente` define características comuns sem representar um tipo concreto.
- **Herança:** as três classes de ambiente reutilizam campos e validações definidos em `Ambiente`.
- **Polimorfismo:** as subclasses implementam suas próprias regras; o gerenciador chama os métodos abstratos sem precisar conhecer cada tipo por condicionais.
- **Encapsulamento:** os atributos dos objetos são privados e as validações ocorrem nos construtores ou nas operações do serviço.
- **Interface:** `Exportavel` padroniza a conversão para CSV sem acoplar o repositório às classes concretas.
- **Exceções verificadas:** erros esperados são representados por exceções específicas e tratados na interface.
- **Data atual injetada:** `hoje` é um parâmetro de `reservar`, o que facilita testar a regra de antecedência.
- **Datas estritas:** `ResolverStyle.STRICT` rejeita datas inexistentes, como 31/02.
- **Persistência simples:** os dados são guardados em arquivos locais CSV UTF-8, sem dependência de banco de dados.
- **Recuperação de registros:** linhas vazias ou inválidas são ignoradas ao carregar os arquivos.
- **Numeração:** o próximo número de reserva é calculado como o maior número existente mais um.

## Arquivos ignorados pelo Git

O arquivo `.gitignore` exclui `*.class` e a pasta `out/`, que contêm arquivos gerados pela compilação. O código-fonte e os arquivos CSV de dados permanecem no repositório.
