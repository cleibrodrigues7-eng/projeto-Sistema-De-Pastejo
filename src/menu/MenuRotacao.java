package menu;

import cadastro.Animal;
import cadastro.Piquete;
import cadastro.Rotacao;
import gerenciador.GerenciadorAnimais;
import gerenciador.GerenciadorPiquetes;
import gerenciador.GerenciadorRotacao;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class MenuRotacao {

    private static int gerarProximoIdRecursivo(List<Rotacao> lista, int indice, int maiorIdAtual) {
        if (indice >= lista.size()) {
            return maiorIdAtual + 1;
        }
        int idAtual = lista.get(indice).getIdRotacao();
        int novoMaior = Math.max(maiorIdAtual, idAtual);
        return gerarProximoIdRecursivo(lista, indice + 1, novoMaior);
    }

    private static boolean isDataValida(String data) {
        if (data == null) return false;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

        try {
            LocalDate dataDigitada = LocalDate.parse(data, formatter);
            int ano = dataDigitada.getYear();
            int anoAtual = LocalDate.now().getYear();

            return ano >= 2020 && ano <= anoAtual;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static void gerenciar() {
        Scanner sc = new Scanner(System.in);
        int opcao = -1;

        do {
            System.out.println("\n===================================");
            System.out.println("   CONTROLE DE ROTAÇÃO DE PASTO    ");
            System.out.println("===================================");
            System.out.println("1. Registrar Nova Rotação");
            System.out.println("2. Listar Histórico de Rotações");
            System.out.println("3. Atualizar Rotação (por ID)");
            System.out.println("4. Deletar Rotação (por ID)");
            System.out.println("5. DELETAR TUDO (Limpar Arquivo)");
            System.out.println("6. Buscar Rotação por ID");
            System.out.println("7. Buscar Rotações por ID do Animal");
            System.out.println("0. Voltar ao Menu Principal");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = sc.nextInt();
                sc.nextLine();

                switch (opcao) {
                    case 1 ->{
                        controllerCadastrarRotacao();
                    }
                    case 2 ->{
                        controllerListarRotacao();
                    }
                    case 3 ->{
                        controllerAtualizarRotacao();
                    }
                    case 4 ->{
                        controllerDeletarRotacao();
                    }
                    case 5 ->{
                        controllerDeletarTudoRotacao();
                    }
                    case 6 ->{
                        controllerBuscarPorId();
                    }
                    case 7 ->{
                        controllerBuscarPorIdAnimal();
                    }
                    case 0 -> System.out.println("Voltando ao menu principal...");
                    default -> System.out.println("[Erro] Opção inválida!");
                }

            } catch (InputMismatchException e) {
                System.out.println("[Atenção] Por favor, digite valores numéricos válidos para IDs e Opções!");
                sc.nextLine();
                opcao = -1;
            }

        } while (opcao != 0);
    }

    private static void controllerCadastrarRotacao() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Nova Rotação ---");

        List<Piquete> piquetes = GerenciadorPiquetes.listarPiquetes();
        List<Animal> animais = GerenciadorAnimais.listarAnimais();

        if (piquetes.isEmpty()) {
            System.out.println("[Erro] Não há nenhum piquete cadastrado. Cadastre um piquete primeiro.");
            return;
        }
        if (animais.isEmpty()) {
            System.out.println("[Erro] Não há nenhum animal cadastrado. Cadastre um animal primeiro.");
            return;
        }

        List<Rotacao> listaAtual = GerenciadorRotacao.listarRotacoes();
        int idRotacao = gerarProximoIdRecursivo(listaAtual, 0, 0);
        System.out.println("ID da Rotação Gerado: " + idRotacao);

        // 1. Piquete (repete até acertar ou digitar 0)
        int idPiquete;
        while (true) {
            System.out.print("ID do Piquete de destino (ou 0 para cancelar): ");
            try {
                idPiquete = sc.nextInt();
                sc.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("[Erro] Digite um número válido.");
                sc.nextLine();
                continue;
            }

            if (idPiquete == 0) {
                System.out.println("Cadastro cancelado.");
                return;
            }

            boolean piqueteExiste = false;
            for (Piquete p : piquetes) {
                if (p.getIdPiquete() == idPiquete) {
                    piqueteExiste = true;
                    break;
                }
            }

            if (piqueteExiste) {
                break;
            }
            System.out.println("[Erro] Piquete com ID " + idPiquete + " não encontrado! Tente novamente.");
        }

        // 2. Animal (repete até acertar ou digitar 0)
        int idAnimal;
        while (true) {
            System.out.print("ID do Animal a ser movido (ou 0 para cancelar): ");
            try {
                idAnimal = sc.nextInt();
                sc.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("[Erro] Digite um número válido.");
                sc.nextLine();
                continue;
            }

            if (idAnimal == 0) {
                System.out.println("Cadastro cancelado.");
                return;
            }

            boolean animalExiste = false;
            for (Animal a : animais) {
                if (a.getIdAnimal() == idAnimal) {
                    animalExiste = true;
                    break;
                }
            }

            if (animalExiste) {
                break;
            }
            System.out.println("[Erro] Animal com ID " + idAnimal + " não encontrado! Tente novamente.");
        }

        // 3. Data de Entrada (repete até acertar)
        String dataEntrada;
        while (true) {
            System.out.print("Data de Entrada (DD/MM/AAAA): ");
            dataEntrada = sc.nextLine().trim();

            if (isDataValida(dataEntrada)) {
                break;
            }
            System.out.println("[Erro] Data inválida! Use uma data real entre 2020 e o ano atual (DD/MM/AAAA).");
        }

        // 4. Data de Saída (repete até acertar)
        String dataSaida;
        while (true) {
            System.out.print("Data de Saída (DD/MM/AAAA) ou digite 'Atual' se ainda está no pasto: ");
            dataSaida = sc.nextLine().trim();

            if (dataSaida.equalsIgnoreCase("Atual") || isDataValida(dataSaida)) {
                break;
            }
            System.out.println("[Erro] Data inválida! Use uma data real entre 2020 e o ano atual (DD/MM/AAAA) ou 'Atual'.");
        }

        Rotacao novaRotacao = new Rotacao(idRotacao, idPiquete, idAnimal, dataEntrada, dataSaida);
        GerenciadorRotacao.salvarRotacao(novaRotacao);
    }

    private static void controllerListarRotacao() {
        System.out.println("\n--- Histórico de Rotações ---");
        List<Rotacao> lista = GerenciadorRotacao.listarRotacoes();
        if (lista.isEmpty()) {
            System.out.println("Nenhuma rotação registrada no arquivo.");
        } else {
            for (Rotacao r : lista) {
                System.out.println("ID Rotação: " + r.getIdRotacao() +
                        " | Piquete: " + r.getIdPiquete() +
                        " | Animal: " + r.getIdAnimal() +
                        " | Entrada: " + r.getDataEntrada() +
                        " | Saída: " + r.getDataSaida());
            }
        }
    }

    private static void controllerAtualizarRotacao() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Atualizar Rotação ---");
        System.out.print("Digite o ID da rotação que deseja alterar: ");
        int idBusca = sc.nextInt();
        sc.nextLine();

        List<Rotacao> lista = GerenciadorRotacao.listarRotacoes();
        boolean encontrado = false;

        for (Rotacao r : lista) {
            if (r.getIdRotacao() == idBusca) {
                encontrado = true;

                while (true) {
                    System.out.print("Nova Data de Saída (atual: " + r.getDataSaida() + ") [DD/MM/AAAA ou 'Atual']: ");
                    String novaSaida = sc.nextLine().trim();

                    if (isDataValida(novaSaida) || novaSaida.equalsIgnoreCase("Atual")) {
                        r.setDataSaida(novaSaida);
                        break;
                    }
                    System.out.println("[Erro] Data inválida! Tente novamente.");
                }
                break;
            }
        }

        if (!encontrado) {
            System.out.println("[Aviso] Rotação com o ID " + idBusca + " não encontrada.");
        } else {
            GerenciadorRotacao.reescreverArquivo(lista);
            System.out.println("[Sucesso] Rotação atualizada!");
        }
    }

    private static void controllerDeletarRotacao() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Deletar Rotação ---");
        System.out.print("Digite o ID da rotação a remover: ");
        int idBusca = sc.nextInt();
        sc.nextLine();

        List<Rotacao> lista = GerenciadorRotacao.listarRotacoes();
        boolean removido = lista.removeIf(r -> r.getIdRotacao() == idBusca);

        if (removido) {
            GerenciadorRotacao.reescreverArquivo(lista);
            System.out.println("[Sucesso] Rotação removida do histórico!");
        } else {
            System.out.println("[Aviso] ID " + idBusca + " não encontrado.");
        }
    }

    private static void controllerDeletarTudoRotacao() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- LIMPAR HISTÓRICO DE ROTAÇÕES ---");
        System.out.print("Tem certeza que deseja apagar TODAS as rotações? (S/N): ");
        String confirma = sc.nextLine();
        if (confirma.equalsIgnoreCase("S")) {
            GerenciadorRotacao.limparTudo();
        } else {
            System.out.println("Operação cancelada.");
        }
    }

    private static void controllerBuscarPorId() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Buscar Rotação por ID ---");
        System.out.print("Digite o ID da rotação: ");

        try {
            int idBusca = sc.nextInt();
            sc.nextLine();

            List<Rotacao> lista = GerenciadorRotacao.listarRotacoes();
            Rotacao encontrada = null;

            for (Rotacao r : lista) {
                if (r.getIdRotacao() == idBusca) {
                    encontrada = r;
                    break;
                }
            }

            if (encontrada != null) {
                System.out.println("ID Rotação: " + encontrada.getIdRotacao() +
                        " | Piquete: " + encontrada.getIdPiquete() +
                        " | Animal: " + encontrada.getIdAnimal() +
                        " | Entrada: " + encontrada.getDataEntrada() +
                        " | Saída: " + encontrada.getDataSaida());
            } else {
                System.out.println("[Aviso] Nenhuma rotação encontrada com o ID " + idBusca + ".");
            }
        } catch (InputMismatchException e) {
            System.out.println("[Erro] Digite um número de ID válido.");
            sc.nextLine();
        }
    }

    private static void controllerBuscarPorIdAnimal() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Buscar Rotações por ID do Animal ---");
        System.out.print("Digite o ID do animal: ");

        try {
            int idAnimalBusca = sc.nextInt();
            sc.nextLine();

            List<Rotacao> lista = GerenciadorRotacao.listarRotacoes();
            boolean encontrouAlguma = false;

            for (Rotacao r : lista) {
                if (r.getIdAnimal() == idAnimalBusca) {
                    System.out.println("ID Rotação: " + r.getIdRotacao() +
                            " | Piquete: " + r.getIdPiquete() +
                            " | Animal: " + r.getIdAnimal() +
                            " | Entrada: " + r.getDataEntrada() +
                            " | Saída: " + r.getDataSaida());
                    encontrouAlguma = true;
                }
            }

            if (!encontrouAlguma) {
                System.out.println("[Aviso] Nenhuma rotação encontrada para o Animal ID " + idAnimalBusca + ".");
            }
        } catch (InputMismatchException e) {
            System.out.println("[Erro] Digite um número de ID válido.");
            sc.nextLine();
        }
    }
}