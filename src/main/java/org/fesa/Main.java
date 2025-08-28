package org.fesa;

import java.util.Scanner;

/**
 * Validador de CPF e RG com uma abordagem de autômato para a validação do formato,
 * ideal para demonstrar conceitos de compiladores.
 *
 * O validador processa a string de entrada caractere por caractere, aceita
 * entrada interativa do usuário e fornece feedback de erro específico.
 */
public class Main {

    // Adicionamos uma constante para a mensagem de sucesso para evitar erros de digitação.
    public static final String MENSAGEM_VALIDO = "VALIDO";

    // ===================================================================================
    // ============ ENUMS DE ESTADOS DO AUTÔMATO =========================================
    // ===================================================================================

    private enum EstadoCPF {
        INICIAL,
        // Caminho para CPF sem formatação: XXXXXXXXXXX
        D1, D2, D3, D4, D5, D6, D7, D8, D9, D10, FINAL_SEM_FORMATO,
        // Caminho para CPF com formatação: XXX.XXX.XXX-XX
        F_D1, F_D2, F_D3, PONTO1, F_D4, F_D5, F_D6, PONTO2, F_D7, F_D8, F_D9, HIFEN, F_D10, FINAL_COM_FORMATO,
        ERRO
    }

    private enum EstadoRG {
        INICIAL,
        // Caminho para RG sem formatação: XXXXXXXXX
        D1, D2, D3, D4, D5, D6, D7, D8, FINAL_SEM_FORMATO,
        // Caminho para RG com formatação: XX.XXX.XXX-D
        F_D1, F_D2, PONTO1, F_D3, F_D4, F_D5, PONTO2, F_D6, F_D7, F_D8, HIFEN, FINAL_COM_FORMATO,
        ERRO
    }

    // ===================================================================================
    // ============ MÉTODOS PÚBLICOS DE VALIDAÇÃO (MODIFICADOS) ==========================
    // ===================================================================================

    /**
     * Valida um CPF em várias etapas e retorna uma string com o resultado.
     * @param cpf O CPF a ser validado.
     * @return Uma string "VALIDO" ou uma mensagem de erro específica.
     */
    public static String validarCPF(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            return "Erro: O CPF não pode ser nulo ou vazio.";
        }

        // 1. Validação de Formato e Tamanho (O Autômato)
        if (!validarFormatoCPF(cpf)) {
            return "Erro: Formato ou tamanho inválido. Formatos aceitos: XXXXXXXXXXX ou XXX.XXX.XXX-XX.";
        }

        // Remove caracteres de formatação para o cálculo
        String cpfNumerico = cpf.replaceAll("[^0-9]", "");

        // 2. Validação de Regra de Negócio (dígitos iguais)
        if (todosCaracteresIguais(cpfNumerico)) {
            return "Erro: CPFs com todos os dígitos iguais são inválidos (ex: 111.111.111-11).";
        }

        // 3. Validação dos Dígitos Verificadores
        try {
            String baseCpf = cpfNumerico.substring(0, 9);
            int primeiroDigitoVerificador = Integer.parseInt(cpfNumerico.substring(9, 10));
            int segundoDigitoVerificador = Integer.parseInt(cpfNumerico.substring(10, 11));

            int primeiroDigitoCalculado = calcularDigitoVerificadorCPF(baseCpf);
            if (primeiroDigitoCalculado != primeiroDigitoVerificador) {
                return String.format("Erro: O primeiro dígito verificador está incorreto. Esperado: %d, Recebido: %d.",
                        primeiroDigitoCalculado, primeiroDigitoVerificador);
            }

            int segundoDigitoCalculado = calcularDigitoVerificadorCPF(baseCpf + primeiroDigitoCalculado);
            if (segundoDigitoCalculado != segundoDigitoVerificador) {
                return String.format("Erro: O segundo dígito verificador está incorreto. Esperado: %d, Recebido: %d.",
                        segundoDigitoCalculado, segundoDigitoVerificador);
            }

            return MENSAGEM_VALIDO;

        } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
            // Este erro não deve acontecer se o autômato estiver correto, mas é uma boa proteção.
            return "Erro: Ocorreu um problema inesperado ao processar os dígitos do CPF.";
        }
    }

    /**
     * Valida um RG (padrão SP) e retorna uma string com o resultado.
     * @param rg O RG a ser validado.
     * @return Uma string "VALIDO" ou uma mensagem de erro específica.
     */
    public static String validarRG(String rg) {
        if (rg == null || rg.trim().isEmpty()) {
            return "Erro: O RG não pode ser nulo ou vazio.";
        }

        // 1. Validação de Formato e Tamanho (O Autômato)
        if (!validarFormatoRG(rg)) {
            return "Erro: Formato ou tamanho inválido. Formatos aceitos para SP: XXXXXXXXX ou XX.XXX.XXX-D.";
        }

        // Remove caracteres de formatação para o cálculo
        String rgNumerico = rg.replaceAll("[^0-9xX]", "").toUpperCase();

        // 2. Validação do Dígito Verificador
        try {
            String baseRg = rgNumerico.substring(0, 8);
            char digitoVerificador = rgNumerico.charAt(8);
            char digitoCalculado = calcularDigitoVerificadorRG(baseRg);

            if (digitoCalculado != digitoVerificador) {
                return String.format("Erro: O dígito verificador do RG está incorreto. Esperado: %c, Recebido: %c.",
                        digitoCalculado, digitoVerificador);
            }

            return MENSAGEM_VALIDO;

        } catch (Exception e) {
            return "Erro: Ocorreu um problema inesperado ao processar os dígitos do RG.";
        }
    }

    // ===================================================================================
    // ============ AUTÔMATOS (Inalterados) ==============================================
    // ===================================================================================

    private static boolean validarFormatoCPF(String cpf) {
        EstadoCPF estado = EstadoCPF.INICIAL;
        for (char c : cpf.toCharArray()) {
            if (estado == EstadoCPF.ERRO) break;
            switch (estado) {
                case INICIAL: if (Character.isDigit(c)) estado = EstadoCPF.D1; else estado = EstadoCPF.ERRO; break;
                case D1: if (Character.isDigit(c)) estado = EstadoCPF.D2; else estado = EstadoCPF.ERRO; break;
                case D2: if (Character.isDigit(c)) estado = EstadoCPF.D3; else estado = EstadoCPF.ERRO; break;
                case D3: if (Character.isDigit(c)) estado = EstadoCPF.D4; else if (c == '.') estado = EstadoCPF.PONTO1; else estado = EstadoCPF.ERRO; break;
                case D4: if (Character.isDigit(c)) estado = EstadoCPF.D5; else estado = EstadoCPF.ERRO; break;
                case D5: if (Character.isDigit(c)) estado = EstadoCPF.D6; else estado = EstadoCPF.ERRO; break;
                case D6: if (Character.isDigit(c)) estado = EstadoCPF.D7; else estado = EstadoCPF.ERRO; break;
                case D7: if (Character.isDigit(c)) estado = EstadoCPF.D8; else estado = EstadoCPF.ERRO; break;
                case D8: if (Character.isDigit(c)) estado = EstadoCPF.D9; else estado = EstadoCPF.ERRO; break;
                case D9: if (Character.isDigit(c)) estado = EstadoCPF.D10; else estado = EstadoCPF.ERRO; break;
                case D10: if (Character.isDigit(c)) estado = EstadoCPF.FINAL_SEM_FORMATO; else estado = EstadoCPF.ERRO; break;
                case PONTO1: if (Character.isDigit(c)) estado = EstadoCPF.F_D4; else estado = EstadoCPF.ERRO; break;
                case F_D4:   if (Character.isDigit(c)) estado = EstadoCPF.F_D5; else estado = EstadoCPF.ERRO; break;
                case F_D5:   if (Character.isDigit(c)) estado = EstadoCPF.F_D6; else estado = EstadoCPF.ERRO; break;
                case F_D6:   if (c == '.') estado = EstadoCPF.PONTO2; else estado = EstadoCPF.ERRO; break;
                case PONTO2: if (Character.isDigit(c)) estado = EstadoCPF.F_D7; else estado = EstadoCPF.ERRO; break;
                case F_D7:   if (Character.isDigit(c)) estado = EstadoCPF.F_D8; else estado = EstadoCPF.ERRO; break;
                case F_D8:   if (Character.isDigit(c)) estado = EstadoCPF.F_D9; else estado = EstadoCPF.ERRO; break;
                case F_D9:   if (c == '-') estado = EstadoCPF.HIFEN; else estado = EstadoCPF.ERRO; break;
                case HIFEN:  if (Character.isDigit(c)) estado = EstadoCPF.F_D10; else estado = EstadoCPF.ERRO; break;
                case F_D10:  if (Character.isDigit(c)) estado = EstadoCPF.FINAL_COM_FORMATO; else estado = EstadoCPF.ERRO; break;
                case FINAL_SEM_FORMATO: case FINAL_COM_FORMATO: estado = EstadoCPF.ERRO; break;
            }
        }
        return estado == EstadoCPF.FINAL_SEM_FORMATO || estado == EstadoCPF.FINAL_COM_FORMATO;
    }

    private static boolean validarFormatoRG(String rg) {
        EstadoRG estado = EstadoRG.INICIAL;
        for (char c : rg.toCharArray()) {
            if (estado == EstadoRG.ERRO) break;
            switch (estado) {
                case INICIAL: if (Character.isDigit(c)) estado = EstadoRG.D1; else estado = EstadoRG.ERRO; break;
                case D1: if (Character.isDigit(c)) estado = EstadoRG.D2; else estado = EstadoRG.ERRO; break;
                case D2: if (Character.isDigit(c)) estado = EstadoRG.D3; else if (c == '.') estado = EstadoRG.PONTO1; else estado = EstadoRG.ERRO; break;
                case D3: if (Character.isDigit(c)) estado = EstadoRG.D4; else estado = EstadoRG.ERRO; break;
                case D4: if (Character.isDigit(c)) estado = EstadoRG.D5; else estado = EstadoRG.ERRO; break;
                case D5: if (Character.isDigit(c)) estado = EstadoRG.D6; else estado = EstadoRG.ERRO; break;
                case D6: if (Character.isDigit(c)) estado = EstadoRG.D7; else estado = EstadoRG.ERRO; break;
                case D7: if (Character.isDigit(c)) estado = EstadoRG.D8; else estado = EstadoRG.ERRO; break;
                case D8: if (Character.isDigit(c) || Character.toUpperCase(c) == 'X') estado = EstadoRG.FINAL_SEM_FORMATO; else estado = EstadoRG.ERRO; break;
                case PONTO1: if (Character.isDigit(c)) estado = EstadoRG.F_D3; else estado = EstadoRG.ERRO; break;
                case F_D3:   if (Character.isDigit(c)) estado = EstadoRG.F_D4; else estado = EstadoRG.ERRO; break;
                case F_D4:   if (Character.isDigit(c)) estado = EstadoRG.F_D5; else estado = EstadoRG.ERRO; break;
                case F_D5:   if (c == '.') estado = EstadoRG.PONTO2; else estado = EstadoRG.ERRO; break;
                case PONTO2: if (Character.isDigit(c)) estado = EstadoRG.F_D6; else estado = EstadoRG.ERRO; break;
                case F_D6:   if (Character.isDigit(c)) estado = EstadoRG.F_D7; else estado = EstadoRG.ERRO; break;
                case F_D7:   if (Character.isDigit(c)) estado = EstadoRG.F_D8; else estado = EstadoRG.ERRO; break;
                case F_D8:   if (c == '-') estado = EstadoRG.HIFEN; else estado = EstadoRG.ERRO; break;
                case HIFEN:  if (Character.isDigit(c) || Character.toUpperCase(c) == 'X') estado = EstadoRG.FINAL_COM_FORMATO; else estado = EstadoRG.ERRO; break;
                case FINAL_SEM_FORMATO: case FINAL_COM_FORMATO: estado = EstadoRG.ERRO; break;
            }
        }
        return estado == EstadoRG.FINAL_SEM_FORMATO || estado == EstadoRG.FINAL_COM_FORMATO;
    }


    // ===================================================================================
    // ============ MÉTODOS DE CÁLCULO (Inalterados) =====================================
    // ===================================================================================

    private static int calcularDigitoVerificadorCPF(String base) {
        int soma = 0;
        int peso = base.length() + 1;
        for (int i = 0; i < base.length(); i++) {
            soma += Integer.parseInt(base.substring(i, i + 1)) * peso--;
        }
        int resto = soma % 11;
        return (resto < 2) ? 0 : 11 - resto;
    }

    private static char calcularDigitoVerificadorRG(String base) {
        int soma = 0;
        int[] pesos = {2, 3, 4, 5, 6, 7, 8, 9};
        for (int i = 0; i < base.length(); i++) {
            soma += Integer.parseInt(String.valueOf(base.charAt(i))) * pesos[i];
        }
        int resto = soma % 11;
        if (resto == 0) return '0';
        else if (resto == 1) return 'X';
        else return (char) ('0' + (11 - resto));
    }

    // ===================================================================================
    // ============ MÉTODOS AUXILIARES ===================================================
    // ===================================================================================

    private static boolean todosCaracteresIguais(String s) {
        if (s == null || s.length() <= 1) return true;
        char primeiro = s.charAt(0);
        for (int i = 1; i < s.length(); i++) {
            if (s.charAt(i) != primeiro) return false;
        }
        return true;
    }

    // ===================================================================================
    // ============ MÉTODO MAIN (MODIFICADO) =============================================
    // ===================================================================================

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n╔═════════════════════════════════╗");
            System.out.println("║    VALIDADOR DE DOCUMENTOS      ║");
            System.out.println("╠═════════════════════════════════╣");
            System.out.println("║ 1 - Validar CPF                 ║");
            System.out.println("║ 2 - Validar RG                  ║");
            System.out.println("║ 3 - Sair                        ║");
            System.out.println("╚═════════════════════════════════╝");
            System.out.print("Escolha uma opção: ");

            String opcao = scanner.nextLine();

            switch (opcao) {
                case "1":
                    System.out.print("Digite o CPF (com ou sem formatação): ");
                    String cpf = scanner.nextLine();
                    String resultadoCpf = validarCPF(cpf);

                    if (resultadoCpf.equals(MENSAGEM_VALIDO)) {
                        System.out.println("✅ RESULTADO: O CPF '" + cpf + "' é VÁLIDO.");
                    } else {
                        System.out.println("❌ RESULTADO: O CPF '" + cpf + "' é INVÁLIDO.");
                        System.out.println("   MOTIVO: " + resultadoCpf);
                    }
                    break;

                case "2":
                    System.out.print("Digite o RG (com ou sem formatação, padrão SP): ");
                    String rg = scanner.nextLine();
                    String resultadoRg = validarRG(rg);

                    if (resultadoRg.equals(MENSAGEM_VALIDO)) {
                        System.out.println("✅ RESULTADO: O RG '" + rg + "' é VÁLIDO.");
                    } else {
                        System.out.println("❌ RESULTADO: O RG '" + rg + "' é INVÁLIDO.");
                        System.out.println("   MOTIVO: " + resultadoRg);
                    }
                    break;

                case "3":
                    System.out.println("Encerrando o programa...");
                    scanner.close();
                    return;

                default:
                    System.out.println("Opção inválida! Por favor, escolha 1, 2 ou 3.");
                    break;
            }

            System.out.println("\nPressione Enter para continuar...");
            scanner.nextLine();
        }
    }
}