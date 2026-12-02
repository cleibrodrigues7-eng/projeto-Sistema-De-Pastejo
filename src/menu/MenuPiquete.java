package menu;

import cadastro.Piquete;
import gerenciador.GerenciadorPiquetes;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class MenuPiquete {

    private static int gerarProximoIdRecursivo(List<Piquete> lista, int indice, int maiorIdAtual) {
        if (indice >= lista.size()) {
            return maiorIdAtual + 1;
        }
        int idAtual = lista.get(indice).getIdPiquete();
        int novoMaior = Math.max(maiorIdAtual, idAtual);
        return gerarProximoIdRecursivo(lista, indice + 1, novoMaior);
    }

    private static String formatarIdentificacao(String texto) {
        if (texto == null || texto.trim().isEmpty()) return "";
        String[] palavras = texto.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : palavras) {
            if (!p.isEmpty()) {
                sb.append(Character.toUpperCase(p.charAt(0)))
                        .append(p.substring(1).toLowerCase())
                        .append(" ");
            }
        }
        return sb.toString().trim();
    }

    public static void gerenciar() {
        Scanner sc = new Scanner(System.in);
        sc.useLocale(Locale.US);
        int opcao = -1;

        do {
            System.out.println("\n===================================");
            System.out.println("        GERENCIAR PIQUETE          ");
            System.out.println("===================================");
            System.out.println("1. Cadastrar Novo Piquete");
            System.out.println("2. Listar Piquetes");
            System.out.println("3. Atualizar Piquete (por ID)");
            System.out.println("4. Deletar Piquete (por ID)");
            System.out.println("5. DELETAR TUDO (Limpar Arquivo)");
            System.out.println("6. Buscar Piquete por ID");
            System.out.println("7. Buscar Piquete por Identificação");
            System.out.println("0. Voltar ao Menu Principal");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = sc.nextInt();
                sc.nextLine();

                switch (opcao) {
                    case 1 ->{
                        controllerPiquete();
                    }
                    case 2 ->{
                        controllerListarPiquete();
                    }
                    case 3 ->{
                        controllerAtualizarPiquete();
                    }
                    case 4 ->{
                        controllerDeletarPiquete();
                    }
                    case 5 ->{
                        controllerDeletarTudoPiquete();
                    }
                    case 6 ->{
                        controllerBuscarPorIdP();
                    }
                    case 7 ->{
                        controllerBuscarPorIdentificacao();
                    }
                    case 0 -> System.out.println("Voltando ao menu principal...");
                    default -> System.out.println("[Erro] Opção inválida!");
                }

            } catch (InputMismatchException e) {
                System.out.println("[Atenção] Por favor, digite valores válidos!");
                sc.nextLine();
                opcao = -1;
            }

        } while (opcao != 0);
    }

    private static void controllerBuscarPorIdentificacao() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Buscar Piquete por Identificação ---");
        System.out.print("Digite a identificação (ou parte dela): ");
        String termoBusca = sc.nextLine().trim().toLowerCase();

        if (termoBusca.isEmpty()) {
            System.out.println("[Erro] Digite uma identificação para buscar.");
            return;
        }

        List<Piquete> lista = GerenciadorPiquetes.listarPiquetes();
        boolean encontrouAlgum = false;

        for (Piquete p : lista) {
            if (p.getIdentificacao().toLowerCase().contains(termoBusca)) {
                System.out.println("ID: " + p.getIdPiquete() +
                        " | Nome: " + p.getIdentificacao() +
                        " | Área: " + p.getAreaHectares() + " ha" +
                        " | Cap: " + p.getCapacidadeAnimais() + " animais");
                encontrouAlgum = true;
            }
        }

        if (!encontrouAlgum) {
            System.out.println("[Aviso] Nenhum piquete encontrado com o termo \"" + termoBusca + "\".");
        }
    }

    private static void controllerBuscarPorIdP() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Buscar Piquete por ID ---");
        System.out.print("Digite o ID do piquete: ");

        try {
            int idBusca = sc.nextInt();
            sc.nextLine();

            List<Piquete> lista = GerenciadorPiquetes.listarPiquetes();
            Piquete encontrado = null;

            for (Piquete p : lista) {
                if (p.getIdPiquete() == idBusca) {
                    encontrado = p;
                    break;
                }
            }

            if (encontrado != null) {
                System.out.println("ID: " + encontrado.getIdPiquete() +
                        " | Nome: " + encontrado.getIdentificacao() +
                        " | Área: " + encontrado.getAreaHectares() + " ha" +
                        " | Cap: " + encontrado.getCapacidadeAnimais() + " animais");
            } else {
                System.out.println("[Aviso] Nenhum piquete encontrado com o ID " + idBusca + ".");
            }
        } catch (InputMismatchException e) {
            System.out.println("[Erro] Digite um número de ID válido.");
            sc.nextLine();
        }
    }

    private static void controllerDeletarTudoPiquete() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- LIMPAR BANCO DE PIQUETES ---");
        System.out.print("Tem certeza que deseja apagar TODOS os piquetes? (S/N): ");
        String confirma = sc.nextLine();
        if (confirma.equalsIgnoreCase("S")) {
            GerenciadorPiquetes.limparTudo();
        } else {
            System.out.println("Operação cancelada.");
        }
    }

    private static void controllerDeletarPiquete() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Deletar Piquete ---");
        System.out.print("Digite o ID do piquete a remover: ");
        int idBusca = sc.nextInt();
        sc.nextLine();

        List<Piquete> lista = GerenciadorPiquetes.listarPiquetes();
        boolean removido = lista.removeIf(p -> p.getIdPiquete() == idBusca);

        if (removido) {
            GerenciadorPiquetes.reescreverArquivo(lista);
            System.out.println("[Sucesso] Piquete removido do arquivo!");
        } else {
            System.out.println("[Aviso] ID " + idBusca + " não encontrado.");
        }
    }

    private static void controllerAtualizarPiquete() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Atualizar Piquete ---");
        System.out.print("Digite o ID do piquete que deseja alterar: ");
        int idBusca = sc.nextInt();
        sc.nextLine();

        List<Piquete> lista = GerenciadorPiquetes.listarPiquetes();
        boolean encontrado = false;

        for (Piquete p : lista) {
            if (p.getIdPiquete() == idBusca) {
                encontrado = true;

                // Nova Identificação (Enter mantém a atual)
                System.out.print("Nova Identificação (atual: " + p.getIdentificacao() + " | Enter para manter): ");
                String novaIdent = sc.nextLine().trim();
                if (!novaIdent.isEmpty()) {
                    p.setIdentificacao(formatarIdentificacao(novaIdent));
                }

                // Nova Área (Enter mantém a atual; se digitar errado, repete)
                while (true) {
                    System.out.print("Nova Área em hectares (atual: " + p.getAreaHectares() + " | Enter para manter): ");
                    String entrada = sc.nextLine().trim().replace(",", ".");
                    if (entrada.isEmpty()) {
                        break;
                    }
                    try {
                        double novaArea = Double.parseDouble(entrada);
                        if (novaArea > 0) {
                            p.setAreaHectares(novaArea);
                            break;
                        }
                        System.out.println("[Erro] A área deve ser maior que zero!");
                    } catch (NumberFormatException e) {
                        System.out.println("[Erro] Digite um número válido (ex: 2.5).");
                    }
                }

                // Nova Capacidade (Enter mantém a atual; se digitar errado, repete)
                while (true) {
                    System.out.print("Nova Capacidade (atual: " + p.getCapacidadeAnimais() + " | Enter para manter): ");
                    String entrada = sc.nextLine().trim();
                    if (entrada.isEmpty()) {
                        break;
                    }
                    try {
                        int novaCap = Integer.parseInt(entrada);
                        if (novaCap > 0) {
                            p.setCapacidadeAnimais(novaCap);
                            break;
                        }
                        System.out.println("[Erro] A capacidade deve ser maior que zero!");
                    } catch (NumberFormatException e) {
                        System.out.println("[Erro] Digite um número inteiro válido.");
                    }
                }

                break;
            }
        }

        if (encontrado) {
            GerenciadorPiquetes.reescreverArquivo(lista);
            System.out.println("[Sucesso] Piquete atualizado no arquivo!");
        } else {
            System.out.println("[Aviso] Piquete com o ID " + idBusca + " não foi encontrado.");
        }
    }

    private static void controllerListarPiquete() {
        System.out.println("\n--- Lista de Piquetes ---");
        List<Piquete> lista = GerenciadorPiquetes.listarPiquetes();
        if (lista.isEmpty()) {
            System.out.println("Nenhum piquete cadastrado no arquivo.");
        } else {
            for (Piquete p : lista) {
                System.out.println("ID: " + p.getIdPiquete() +
                        " | Nome: " + p.getIdentificacao() +
                        " | Área: " + p.getAreaHectares() + " ha" +
                        " | Cap: " + p.getCapacidadeAnimais() + " animais");
            }
        }
    }

    private static void controllerPiquete() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Cadastro de Piquete ---");
        List<Piquete> listaAtual = GerenciadorPiquetes.listarPiquetes();

        int id = gerarProximoIdRecursivo(listaAtual, 0, 0);
        System.out.println("ID Gerado: " + id);

        // 1. Identificação
        String identFinal;
        while (true) {
            System.out.print("Identificação (ex: Piquete 01, ou 0 para cancelar): ");
            String identDigitada = sc.nextLine().trim();

            if (identDigitada.equals("0")) {
                System.out.println("Cadastro cancelado.");
                return;
            }
            if (!identDigitada.isEmpty()) {
                identFinal = formatarIdentificacao(identDigitada);
                break;
            }
            System.out.println("[Erro] A identificação do piquete não pode ficar em branco!");
        }

        // 2. Área
        double area;
        while (true) {
            System.out.print("Área do piquete (em hectares, ex: 2.5 | ou 0 para cancelar): ");
            String entrada = sc.nextLine().trim().replace(",", ".");

            try {
                area = Double.parseDouble(entrada);
                if (area == 0) {
                    System.out.println("Cadastro cancelado.");
                    return;
                }
                if (area > 0) {
                    break;
                }
                System.out.println("[Erro] A área deve ser maior que zero!");
            } catch (NumberFormatException e) {
                System.out.println("[Erro] Digite um número válido (ex: 2.5).");
            }
        }

        // 3. Lotação por hectare
        double lotacaoPorHectare;
        while (true) {
            System.out.print("Lotação máxima suportada (cabeças por hectare, ex: 2 | ou 0 para cancelar): ");
            String entrada = sc.nextLine().trim().replace(",", ".");

            try {
                lotacaoPorHectare = Double.parseDouble(entrada);
                if (lotacaoPorHectare == 0) {
                    System.out.println("Cadastro cancelado.");
                    return;
                }
                if (lotacaoPorHectare > 0) {
                    break;
                }
                System.out.println("[Erro] A lotação deve ser maior que zero!");
            } catch (NumberFormatException e) {
                System.out.println("[Erro] Digite um número válido (ex: 2).");
            }
        }

        int capacidadeTotal = (int) Math.round(area * lotacaoPorHectare);

        System.out.println("\n-------------------------------------------");
        System.out.println("-> Capacidade Calculada: " + capacidadeTotal + " cabeças de gado ("
                + area + " ha x " + lotacaoPorHectare + " cab/ha)");
        System.out.println("-------------------------------------------");

        Piquete novoPiquete = new Piquete(id, identFinal, area, capacidadeTotal);
        GerenciadorPiquetes.salvarPiquete(novoPiquete);
    }
}