# Sistema de Reservas da Biblioteca (POO - IFPE)

Domínio: **Biblioteca** — superclasse `Ambiente` e subclasses `SalaDeEstudo`, `CabineIndividual`, `SalaDeReuniao`.

Estado atual: modelo e exceções prontos; `App` tem um `main` provisório que testa `conflitaCom`.

## Compilar e executar
```
javac -d out $(find src -name '*.java')
java -cp out br.edu.ifpe.reservas.app.App
```
