# Sistema de Reservas da Biblioteca (POO - IFPE)

Domínio: **Biblioteca** — superclasse `Ambiente` e subclasses `SalaDeEstudo`, `CabineIndividual`, `SalaDeReuniao`.

Estado atual: regras de negócio, coleções, consultas e menu funcionando (dados só em memória).

## Compilar e executar
```
javac -d out $(find src -name '*.java')
java -cp out br.edu.ifpe.reservas.app.App
```
