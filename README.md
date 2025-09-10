# Validador de CPF e RG (Autômato Finito)

Este projeto Java é um validador de documentos (CPF e RG) com foco didático, utilizando o conceito de **autômato finito** para a validação do formato de entrada. Ele foi projetado para demonstrar como o processamento de uma string pode ser feito de forma sequencial, estado por estado, imitando a lógica de um compilador para verificar se a entrada está em um formato válido antes de prosseguir com a validação dos dígitos verificadores.

## Funcionalidades

* **Validação de CPF:** Aceita CPFs com e sem formatação (ex: `12345678909` e `123.456.789-09`).
* **Validação de RG:** Aceita RGs no padrão de São Paulo com e sem formatação (ex: `12345678X` e `12.345.678-X`).
* **Feedback Detalhado:** Fornece mensagens de erro específicas para cada falha de validação, seja no formato, em dígitos repetidos, ou nos dígitos verificadores incorretos.
* **Menu Interativo:** Permite que o usuário escolha o tipo de documento a ser validado e insira o valor através do console.

## Como Executar

Este projeto não possui dependências externas e pode ser compilado e executado diretamente com o ambiente Java.

1.  **Pré-requisitos:** Certifique-se de ter o **JDK (Java Development Kit)** instalado em sua máquina.
2.  **Compilação:** Abra um terminal na raiz do projeto e execute o seguinte comando para compilar o arquivo `Main.java`:
    ```bash
    javac src/org/fesa/Main.java -d bin
    ```
3.  **Execução:** Após a compilação, execute o programa com o comando:
    ```bash
    java -cp bin org.fesa.Main
    ```

## Lógica de Validação

A validação de cada documento é dividida em duas partes principais:

### 1. Validação de Formato (Autômato)

A classe `Main` define dois enums (`EstadoCPF` e `EstadoRG`) que representam os estados de um autômato finito. O método de validação de formato (`validarFormatoCPF` e `validarFormatoRG`) processa a string de entrada, caractere por caractere, alterando seu estado com base no caractere atual.

* **Entrada Válida:** A string é considerada válida apenas se o processamento termina em um estado final (por exemplo, `FINAL_SEM_FORMATO` ou `FINAL_COM_FORMATO`).
* **Entrada Inválida:** Se um caractere inesperado é encontrado em qualquer estado, o autômato transita para o estado de `ERRO`, indicando que o formato é inválido.

Essa abordagem é especialmente útil para demonstrar os princípios de **compiladores** e **análise léxica**, onde o "token" (cada caractere) é verificado em relação a uma gramática de estados.

### 2. Validação dos Dígitos Verificadores

Se a validação do formato for bem-sucedida, o programa prossegue para a validação dos dígitos verificadores, que é a regra de negócio para determinar se o documento é autêntico.

* **CPF:** Utiliza um algoritmo de pesos decrescentes para calcular os dois dígitos verificadores e os compara com os dígitos informados na entrada.
* **RG (SP):** Similarmente, calcula o dígito verificador com base nos primeiros 8 dígitos e o compara com o último caractere, que pode ser um número ou a letra 'X'.

## Contribuição

Contribuições são bem-vindas! Se você encontrar um bug ou tiver uma ideia de melhoria, sinta-se à vontade para abrir uma *issue* ou um *pull request*.