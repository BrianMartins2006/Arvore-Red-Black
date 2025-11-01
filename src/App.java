import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class App {

    // === Função para carregar dados de um arquivo CSV ===
    static void carregarArquivo(RedBlackTree<Pessoa> tree, String csvFile) {
        String line;
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            while ((line = br.readLine()) != null) {
                String[] leitura = line.split(",");
                Pessoa p = new Pessoa();
                p.setMatricula(Integer.parseInt(leitura[0].trim()));
                p.setNome(leitura[1].trim());
                tree.add(p);
                System.out.println("Inserido: " + p);
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo: " + e.getMessage());
        }
    }

    // === Menu principal ===
    static int menu() {
        Scanner leia = new Scanner(System.in);
        System.out.println("\n*** Árvore Rubro-Negra ***");
        System.out.println("1 - Inserir");
        System.out.println("2 - Exibir Percursos");
        System.out.println("3 - Buscar");
        System.out.println("4 - Carregar CSV");
        System.out.println("5 - Remover");
        System.out.println("0 - Sair");
        System.out.print("Opção: ");
        return leia.nextInt();
    }

    // === Método principal ===
    public static void main(String[] args) {
        Scanner leia = new Scanner(System.in);
        RedBlackTree<Pessoa> arvore = new RedBlackTree<>();

        int op;
        do {
            op = menu();
            switch (op) {
                case 1:
                    Pessoa novo = new Pessoa();
                    System.out.print("Matrícula: ");
                    novo.setMatricula(leia.nextInt());
                    System.out.print("Nome: ");
                    novo.setNome(leia.next());
                    arvore.add(novo);
                    break;

                case 2:
                    System.out.println("Pré-Ordem:");
                    arvore.preOrder();
                    System.out.println("\nEm Ordem:");
                    arvore.inOrder();
                    System.out.println("\nPós-Ordem:");
                    arvore.postOrder();
                    System.out.println();
                    break;

                case 3:
                    System.out.print("Matrícula para buscar: ");
                    Pessoa busca = new Pessoa();
                    busca.setMatricula(leia.nextInt());
                    Pessoa achou = arvore.search(busca);
                    if (achou != null)
                        System.out.println("Encontrado: " + achou);
                    else
                        System.out.println("Dado não encontrado.");
                    break;

                case 4:
                    System.out.print("Nome do arquivo CSV (ex: dados.csv): ");
                    String arquivo = leia.next();
                    carregarArquivo(arvore, arquivo);
                    break;

                case 5:
                    System.out.print("Matrícula para remover: ");
                    Pessoa remover = new Pessoa();
                    remover.setMatricula(leia.nextInt());
                    arvore.remove(remover);
                    System.out.print("Aluno removido com sucesso 😁");
                    break;

                case 0:
                    System.out.println("Encerrando...");
                    break;

                default:
                    System.out.println("Opção inválida!");
            }

            if (op != 0) {
                System.out.println("\nPressione ENTER para continuar...");
                leia.nextLine(); // pausa
                leia.nextLine();
            }

        } while (op != 0);
    }
}
