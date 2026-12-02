package menu;

import cadastro.Produtor;
import gerenciador.GerenciadorArquivos;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class MenuProdutor {

    private static String formatarNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) return "";
        String[] palavras = nome.trim().split("\\s+");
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

    private static boolean isNomeValido(String nome) {
        return nome != null && !nome.isEmpty() && nome.matches("[a-zA-ZáàâãéèêíïóôõöúçñÁÀÂÃÉÈÍÏÓÔÕÖÚÇÑ ]+");
    }

    private static boolean isTelefoneValido(String telefone) {
        return telefone != null && telefone.matches("\\d{10,11}");
    }

    private static boolean isCpfValido(String cpf) {
        return cpf != null && cpf.matches("\\d{11}");
    }

    private static int gerarProximoIdRecursivo(List<Produtor> lista, int indice, int maiorIdAtual) {
        if (indice >= lista.size()) {
            return maiorIdAtual + 1;
        }
        int idAtual = lista.get(indice).getIdProdutor();
        int novoMaior = Math.max(maiorIdAtual, idAtual);
        return gerarProximoIdRecursivo(lista, indice + 1, novoMaior);
    }

    public static void gerenciar() {
        Scanner scanner = new Scanner(System.in);
        int opcao = -1;

        do {
            System.out.println("\n===================================");
            System.out.println("       GERENCIAR PRODUTORES        ");
            System.out.println("===================================");
            System.out.println("1. Cadastrar Novo Produtor");
            System.out.println("2. Listar Produtores");
            System.out.println("3. Atualizar Produtor (por ID)");
            System.out.println("4. Deletar Produtor (por ID)");
            System.out.println("5. DELETAR TUDO (Limpar Ficheiro)");
            System.out.println("6. Buscar Produtor por ID");
            System.out.println("7. Buscar Produtor por Nome");
            System.out.println("0. Voltar ao Menu Principal");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = scanner.nextInt();
                scanner.nextLine();

                switch (opcao) {
                    case 1 -> controllerProdutor();
                    case 2 -> controllerListarProdutor();
                    case 3 -> controllerAtualizarProdutor();
                    case 4 -> controllerDeletarProdutor();
                    case 5 -> controllerDeletarTudoProdutor();
                    case 6 -> controllerBuscarPorId();
                    case 7 -> controllerBuscarPorNome();
                    case 0 -> System.out.println("Voltando ao menu principal...");
                    default -> System.out.println("[Erro] Opção inválida!");
                }

            } catch (InputMismatchException e) {
                System.out.println("[Atenção] Digite apenas números válidos.");
                scanner.nextLine();
                opcao = -1;
            }

        } while (opcao != 0);
    }

    private static void controllerBuscarPorNome() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n--- Buscar Produtor por Nome ---");
        System.out.print("Digite o nome (ou parte dele): ");
        String termoBusca = scanner.nextLine().trim().toLowerCase();

        if (termoBusca.isEmpty()) {
            System.out.println("[Erro] Digite um nome para buscar.");
            return;
        }

        List<Produtor> lista = GerenciadorArquivos.listarProdutores();
        boolean encontrouAlgum = false;

        for (Produtor p : lista) {
            if (p.getNome().toLowerCase().contains(termoBusca)) {
                System.out.println("ID: " + p.getIdProdutor() +
                        " | Nome: " + p.getNome() +
                        " | Tel: " + p.getTelefone() +
                        " | CPF: " + p.getCpf());
                encontrouAlgum = true;
            }
        }

        if (!encontrouAlgum) {
            System.out.println("[Aviso] Nenhum produtor encontrado com o termo \"" + termoBusca + "\".");
        }
    }

    private static void controllerBuscarPorId() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n--- Buscar Produtor por ID ---");
        System.out.print("Digite o ID do produtor: ");

        try {
            int idBusca = scanner.nextInt();
            scanner.nextLine();

            List<Produtor> lista = GerenciadorArquivos.listarProdutores();
            Produtor encontrado = null;

            for (Produtor p : lista) {
                if (p.getIdProdutor() == idBusca) {
                    encontrado = p;
                    break;
                }
            }

            if (encontrado != null) {
                System.out.println("ID: " + encontrado.getIdProdutor() +
                        " | Nome: " + encontrado.getNome() +
                        " | Tel: " + encontrado.getTelefone() +
                        " | CPF: " + encontrado.getCpf());
            } else {
                System.out.println("[Aviso] Nenhum produtor encontrado com o ID " + idBusca + ".");
            }
        } catch (InputMismatchException e) {
            System.out.println("[Erro] Digite um número de ID válido.");
            scanner.nextLine();
        }
    }

    private static void controllerDeletarTudoProdutor() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n--- LIMPAR FICHEIRO COMPLETO ---");
        System.out.print("Tem certeza que deseja apagar TODOS os produtores? (S/N): ");
        String confirma = scanner.nextLine();
        if (confirma.equalsIgnoreCase("S")) {
            GerenciadorArquivos.limparTudo();
        } else {
            System.out.println("Operação cancelada.");
        }
    }

    private static void controllerDeletarProdutor() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n--- Deletar Produtor ---");
        System.out.print("Digite o ID do produtor a remover: ");
        int idBusca = scanner.nextInt();
        scanner.nextLine();

        List<Produtor> lista = GerenciadorArquivos.listarProdutores();
        boolean removido = lista.removeIf(p -> p.getIdProdutor() == idBusca);

        if (removido) {
            GerenciadorArquivos.reescreverArquivo(lista);
            System.out.println("[Sucesso] Produtor removido do ficheiro!");
        } else {
            System.out.println("[Aviso] ID " + idBusca + " não encontrado.");
        }
    }

    private static void controllerAtualizarProdutor() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n--- Atualizar Produtor ---");
        System.out.print("Digite o ID do produtor a alterar: ");
        int idBusca = scanner.nextInt();
        scanner.nextLine();

        List<Produtor> lista = GerenciadorArquivos.listarProdutores();
        boolean encontrado = false;

        for (Produtor p : lista) {
            if (p.getIdProdutor() == idBusca) {
                encontrado = true;

                // Novo Nome (Enter mantém o atual; se digitar errado, repete)
                while (true) {
                    System.out.print("Novo Nome (atual: " + p.getNome() + " | Enter para manter): ");
                    String novoNome = scanner.nextLine().trim();
                    if (novoNome.isEmpty()) {
                        break;
                    }
                    if (isNomeValido(novoNome)) {
                        p.setNome(formatarNome(novoNome));
                        break;
                    }
                    System.out.println("[Erro] Nome inválido! Digite apenas letras sem números.");
                }

                // Novo Telefone (Enter mantém o atual; se digitar errado, repete)
                while (true) {
                    System.out.print("Novo Telefone (atual: " + p.getTelefone() + " | Enter para manter): ");
                    String novoTel = scanner.nextLine().trim();
                    if (novoTel.isEmpty()) {
                        break;
                    }
                    if (isTelefoneValido(novoTel)) {
                        p.setTelefone(novoTel);
                        break;
                    }
                    System.out.println("[Erro] Telefone inválido! Deve conter 10 ou 11 dígitos numéricos.");
                }

                break;
            }
        }

        if (encontrado) {
            GerenciadorArquivos.reescreverArquivo(lista);
            System.out.println("[Sucesso] Dados atualizados no ficheiro!");
        } else {
            System.out.println("[Aviso] ID não encontrado.");
        }
    }

    private static void controllerListarProdutor() {
        System.out.println("\n--- Lista de Produtores ---");
        List<Produtor> lista = GerenciadorArquivos.listarProdutores();
        if (lista.isEmpty()) {
            System.out.println("Nenhum produtor cadastrado no ficheiro.");
        } else {
            for (Produtor p : lista) {
                System.out.println("ID: " + p.getIdProdutor() +
                        " | Nome: " + p.getNome() +
                        " | Tel: " + p.getTelefone() +
                        " | CPF: " + p.getCpf());
            }
        }
    }

    private static void controllerProdutor() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n--- Cadastro de Produtor ---");
        List<Produtor> listaAtual = GerenciadorArquivos.listarProdutores();

        int id = gerarProximoIdRecursivo(listaAtual, 0, 0);
        System.out.println("ID Gerado: " + id);

        // 1. Nome
        String nomeFinal;
        while (true) {
            System.out.print("Nome (ou 0 para cancelar): ");
            String nomeDigitado = scanner.nextLine().trim();

            if (nomeDigitado.equals("0")) {
                System.out.println("Cadastro cancelado.");
                return;
            }
            if (isNomeValido(nomeDigitado)) {
                nomeFinal = formatarNome(nomeDigitado);
                break;
            }
            System.out.println("[Erro] Nome inválido! Digite apenas letras sem números.");
        }

        // 2. Telefone
        String telefone;
        while (true) {
            System.out.print("Telefone (somente 10 ou 11 números com DDD, ou 0 para cancelar): ");
            telefone = scanner.nextLine().trim();

            if (telefone.equals("0")) {
                System.out.println("Cadastro cancelado.");
                return;
            }
            if (isTelefoneValido(telefone)) {
                break;
            }
            System.out.println("[Erro] Telefone inválido! Deve conter 10 ou 11 dígitos numéricos.");
        }

        // 3. CPF
        String cpf;
        while (true) {
            System.out.print("CPF (somente 11 números, ou 0 para cancelar): ");
            cpf = scanner.nextLine().trim();

            if (cpf.equals("0")) {
                System.out.println("Cadastro cancelado.");
                return;
            }
            if (!isCpfValido(cpf)) {
                System.out.println("[Erro] CPF inválido! Deve conter exatamente 11 dígitos numéricos.");
                continue;
            }

            boolean cpfExiste = false;
            for (Produtor p : listaAtual) {
                if (p.getCpf().equals(cpf)) {
                    cpfExiste = true;
                    break;
                }
            }

            if (cpfExiste) {
                System.out.println("[Erro] Já existe um produtor com este CPF! Tente outro.");
                continue;
            }

            break;
        }

        Produtor novoProdutor = new Produtor(id, nomeFinal, telefone, cpf);
        GerenciadorArquivos.salvarProdutor(novoProdutor);
    }
}