package menu;

import cadastro.Animal;
import gerenciador.GerenciadorAnimais;

import java.text.Normalizer;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class MenuAnimal {

    private static final List<String> RACAS_VALIDAS = List.of(
            "Nelore", "Angus", "Brahman", "Brangus", "Braford",
            "Gir", "Girolando", "Guzerá", "Hereford", "Holandês",
            "Jersey", "Senepol", "Tabapuã", "Charolês", "Limousin",
            "Wagyu", "Mestiço"
    );


    private static int gerarProximoIdRecursivo(List<Animal> lista, int indice, int maiorIdAtual) {
        if (indice >= lista.size()) {
            return maiorIdAtual + 1;
        }
        int idAtual = lista.get(indice).getIdAnimal();
        int novoMaior = Math.max(maiorIdAtual, idAtual);
        return gerarProximoIdRecursivo(lista, indice + 1, novoMaior);
    }


    private static String normalizar(String texto) {
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase();
    }


    private static String buscarRacaValida(String entrada) {
        String entradaNorm = normalizar(entrada);
        for (String raca : RACAS_VALIDAS) {
            if (normalizar(raca).equals(entradaNorm)) {
                return raca;
            }
        }
        return null;
    }

    public static void gerenciar() {
        Scanner sc = new Scanner(System.in);
        sc.useLocale(Locale.US);
        int opcao = -1;

        do {
            System.out.println("\n===================================");
            System.out.println("        GERENCIAR ANIMAIS          ");
            System.out.println("===================================");
            System.out.println("1. Cadastrar Novo Animal");
            System.out.println("2. Listar Animais");
            System.out.println("3. Atualizar Animal (por ID)");
            System.out.println("4. Deletar Animal (por ID)");
            System.out.println("5. DELETAR TUDO (Limpar Arquivo)");
            System.out.println("6. Buscar Animal por ID");
            System.out.println("7. Buscar Animal por Raça");
            System.out.println("0. Voltar ao Menu Principal");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = sc.nextInt();
                sc.nextLine(); // Limpa o buffer

                switch (opcao) {
                    case 1 ->{
                        controllerCadastrarAnimal();
                    }
                    case 2 ->{
                        controllerListarAnimal();
                    }
                    case 3 ->{
                        controllerAtualizar();
                    }
                    case 4 ->{
                        controllerDeletar();
                    }
                    case 5 ->{
                        controllerDeletarTudo();
                    }
                    case 6 ->{
                        controllerBuscarPorIdA();
                    }
                    case 7 ->{
                        controllerBuscarPorRaca();
                    }
                    case 0 -> System.out.println("Voltando ao menu principal...");
                    default -> System.out.println("[Erro] Opção inválida!");
                }

            } catch (InputMismatchException e) {
                System.out.println("[Atenção] Por favor, digite valores válidos (números onde exigido)!");
                sc.nextLine(); // Limpa a entrada incorreta do usuário
                opcao = -1;
            }

        } while (opcao != 0);
    }

    private static void controllerBuscarPorRaca() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Buscar Animal por Raça ---");
        System.out.print("Digite a raça (ou parte dela): ");
        String termoBusca = normalizar(sc.nextLine());

        if (termoBusca.isEmpty()) {
            System.out.println("[Erro] Digite uma raça para buscar.");
            return;
        }

        List<Animal> lista = GerenciadorAnimais.listarAnimais();
        boolean encontrouAlgum = false;

        for (Animal a : lista) {
            if (normalizar(a.getRaca()).contains(termoBusca)) {
                System.out.println("ID: " + a.getIdAnimal() +
                        " | Raça: " + a.getRaca() +
                        " | Peso: " + a.getPeso() + " kg");
                encontrouAlgum = true;
            }
        }

        if (!encontrouAlgum) {
            System.out.println("[Aviso] Nenhum animal encontrado com a raça \"" + termoBusca + "\".");
        }
    }

    private static void controllerBuscarPorIdA() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Buscar Animal por ID ---");
        System.out.print("Digite o ID do animal: ");

        try {
            int idBusca = sc.nextInt();
            sc.nextLine();

            List<Animal> lista = GerenciadorAnimais.listarAnimais();
            Animal encontrado = null;

            for (Animal a : lista) {
                if (a.getIdAnimal() == idBusca) {
                    encontrado = a;
                    break;
                }
            }

            if (encontrado != null) {
                System.out.println("ID: " + encontrado.getIdAnimal() +
                        " | Raça: " + encontrado.getRaca() +
                        " | Peso: " + encontrado.getPeso() + " kg");
            } else {
                System.out.println("[Aviso] Nenhum animal encontrado com o ID " + idBusca + ".");
            }
        } catch (InputMismatchException e) {
            System.out.println("[Erro] Digite um número de ID válido.");
            sc.nextLine();
        }
    }

    private static void controllerDeletarTudo() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- LIMPAR BANCO DE ANIMAIS ---");
        System.out.print("Tem certeza que deseja apagar TODOS os animais? (S/N): ");
        String confirma = sc.nextLine();
        if (confirma.equalsIgnoreCase("S")) {
            GerenciadorAnimais.limparTudo();
        } else {
            System.out.println("Operação cancelada.");
        }
    }

    private static void controllerDeletar() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Deletar Animal ---");
        System.out.print("Digite o ID do animal a remover: ");
        int idBusca = sc.nextInt();
        sc.nextLine();

        List<Animal> lista = GerenciadorAnimais.listarAnimais();
        boolean removido = lista.removeIf(a -> a.getIdAnimal() == idBusca);

        if (removido) {
            GerenciadorAnimais.reescreverArquivo(lista);
            System.out.println("[Sucesso] Animal removido do arquivo!");
        } else {
            System.out.println("[Aviso] ID " + idBusca + " não encontrado.");
        }
    }

    private static void controllerAtualizar() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Atualizar Animal ---");
        System.out.print("Digite o ID do animal que deseja alterar: ");
        int idBusca = sc.nextInt();
        sc.nextLine();

        List<Animal> lista = GerenciadorAnimais.listarAnimais();
        boolean encontrado = false;

        for (Animal a : lista) {
            if (a.getIdAnimal() == idBusca) {
                encontrado = true;

                // Nova Raça (Enter mantém a atual; se digitar inválida, repete)
                while (true) {
                    System.out.print("Nova Raça (atual: " + a.getRaca() + " | Enter para manter): ");
                    String entrada = sc.nextLine().trim();
                    if (entrada.isEmpty()) {
                        break;
                    }
                    String racaValida = buscarRacaValida(entrada);
                    if (racaValida != null) {
                        a.setRaca(racaValida);
                        break;
                    }
                    System.out.println("[Erro] Raça inválida! Raças aceitas:");
                    System.out.println(String.join(", ", RACAS_VALIDAS));
                }

                // Novo Peso (Enter mantém o atual; se digitar errado, repete)
                while (true) {
                    System.out.print("Novo Peso em kg (atual: " + a.getPeso() + " | Enter para manter): ");
                    String entrada = sc.nextLine().trim().replace(",", ".");
                    if (entrada.isEmpty()) {
                        break;
                    }
                    try {
                        double novoPeso = Double.parseDouble(entrada);
                        if (novoPeso > 0) {
                            a.setPeso(novoPeso);
                            break;
                        }
                        System.out.println("[Erro] O peso deve ser maior que zero!");
                    } catch (NumberFormatException e) {
                        System.out.println("[Erro] Digite um número válido (ex: 450.5).");
                    }
                }

                break;
            }
        }

        if (encontrado) {
            GerenciadorAnimais.reescreverArquivo(lista);
            System.out.println("[Sucesso] Dados do animal atualizados!");
        } else {
            System.out.println("[Aviso] Animal com o ID " + idBusca + " não encontrado.");
        }
    }

    private static void controllerCadastrarAnimal() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n--- Cadastro de Animal ---");
        List<Animal> listaAtual = GerenciadorAnimais.listarAnimais();

        // ID gerado via recursividade (atendendo à exigência da professora)
        int id = gerarProximoIdRecursivo(listaAtual, 0, 0);
        System.out.println("ID de Identificação Gerado: " + id);

        // 1. Raça
        String racaFinal;
        System.out.println("Raças aceitas: " + String.join(", ", RACAS_VALIDAS));
        while (true) {
            System.out.print("Raça (ou 0 para cancelar): ");
            String racaDigitada = sc.nextLine().trim();

            if (racaDigitada.equals("0")) {
                System.out.println("Cadastro cancelado.");
                return;
            }
            if (racaDigitada.isEmpty()) {
                System.out.println("[Erro] A raça não pode ficar em branco!");
                continue;
            }

            racaFinal = buscarRacaValida(racaDigitada);
            if (racaFinal != null) {
                break;
            }
            System.out.println("[Erro] Raça não reconhecida! Escolha uma das raças aceitas acima.");
        }

        double peso;
        final double PESO_MAXIMO = 1000.0;

        while (true) {
            System.out.print("Peso em kg (ex: 450.5, até " + PESO_MAXIMO + " | ou 0 para cancelar): ");
            String entrada = sc.nextLine().trim().replace(",", ".");

            try {
                peso = Double.parseDouble(entrada);
                if (peso == 0) {
                    System.out.println("Cadastro cancelado.");
                    return;
                }
                if (peso > 0 && peso <= PESO_MAXIMO) {
                    break;
                }
                System.out.println("[Erro] O peso deve ser maior que zero e até " + PESO_MAXIMO + " kg!");
            } catch (NumberFormatException e) {
                System.out.println("[Erro] Digite um número válido (ex: 450.5).");
            }
        }

        // Salva o animal
        Animal novoAnimal = new Animal(id, racaFinal, peso);
        GerenciadorAnimais.salvarAnimal(novoAnimal);
    }

    private static void controllerListarAnimal() {
        System.out.println("\n--- Lista de Animais ---");
        List<Animal> lista = GerenciadorAnimais.listarAnimais();
        if (lista.isEmpty()) {
            System.out.println("Nenhum animal cadastrado no arquivo.");
        } else {
            for (Animal a : lista) {
                System.out.println("ID: " + a.getIdAnimal() +
                        " | Raça: " + a.getRaca() +
                        " | Peso: " + a.getPeso() + " kg");
            }
        }
    }
}