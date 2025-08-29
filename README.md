# API Autorizadora de Transação

## Descrição

O presente projeto é a resolução da dinâmica em grupo do programa de estágio da Nubank. 
Desafio encontrado no [GitHub](https://github.com/fbarreto05/Estagio-Nubank?tab=readme-ov-file) com o seguinte enunciado.

![Enunciado](/enunciado.png)


## Tecnologias Utilizadas

- Java 17
- Spring Boot
- Intellij
- Linux
- Swagger

## Como executar

- Baixar código fonte
- compile o projeto
```bash
     mvn clean install
```
- Abrir terminal no Intellij e executar
```bash
    mvn spring-boot:run -Dspring-boot.run.jvmArguments="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005
```
- No Navegador
```bash
    http://localhost:8080/swagger-ui/index.html
```

## Como habilitar o debug
No intellij:

 run >> debug 'remote debug'

## Como configurar o debug
No intellij
 
 run >> edit configurations >> add new configurations >> remote JVM Debug >> nomear: name (remote debug), host (localhost), port (5005) >> apply >> Ok
