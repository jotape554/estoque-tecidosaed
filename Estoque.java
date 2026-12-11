import java.io.File;
import java.io.FileNotFoundException;
import java.util.Formatter;
import java.util.FormatterClosedException;
import java.util.NoSuchElementException;
import java.util.Scanner;
public class Estoque {
    private static Formatter arqSaida;
    private static Scanner arqEnt;
    private static Scanner teclado = new Scanner(System.in);
    private static String[] tiposTecido = {"Malibu", "Microfibra", "Blackout"};
    private static double limiteBaixo = 100;
    private static int max = 100;
    private static int[] codigos = new int[max];
    private static String[] tipos = new String[max];
    private static double[] metros = new double[max];
    private static double[] precos = new double[max];
    private static int total = 0;
    public static void main(String[] args) {
        abreArqLeitura();
        leRegistros();
        fechaArqLeit();
        menu();
        abreArqEscrita();
        gravaRegistros();
        fechaArqEsc();
        teclado.close();
    }
    public static void abreArqEscrita() {
        try {
            arqSaida = new Formatter("estoque.txt");
        }
        catch (SecurityException securityException) {
            System.err.println("Sem permissao para escrever no arquivo.");
            System.exit(1);
        }
        catch (FileNotFoundException fileNotFoundException) {
            System.err.println("Erro ao abrir o arquivo.");
            System.exit(1);
        }
    }
    public static void abreArqLeitura() {
        try {
            arqEnt = new Scanner(new File("estoque.txt"));
        }
        catch (FileNotFoundException fileNotFoundException) {
            System.out.println("Arquivo estoque.txt nao existe. Estoque vazio.");
        }
    }
    public static void leRegistros() {
        if (arqEnt != null) {
            try {
                while (arqEnt.hasNext() && total < max) {
                    codigos[total] = arqEnt.nextInt();
                    tipos[total] = arqEnt.next();
                    metros[total] = arqEnt.nextDouble();
                    precos[total] = arqEnt.nextDouble();
                    total++;
                }
            }
            catch (NoSuchElementException elementException) {
                System.err.println("Arquivo com erro.");
                arqEnt.close();
                System.exit(1);
            }
            catch (IllegalStateException stateException) {
                System.err.println("Erro ao ler o arquivo.");
                System.exit(1);
            }
        }
    }
    public static void gravaRegistros() {
        try {
            for (int i = 0; i < total; i++) {
                arqSaida.format("%d %s %.2f %.2f\n", codigos[i], tipos[i], metros[i], precos[i]);
            }
        }
        catch (FormatterClosedException formatterClosedException) {
            System.err.println("Erro ao gravar no arquivo.");
        }
    }
    public static void fechaArqEsc() {
        if (arqSaida != null)
            arqSaida.close();
    }
    public static void fechaArqLeit() {
        if (arqEnt != null) {
            arqEnt.close();
        }
    }
    public static void menu() {
        int opcao = -1;
        do {
            System.out.println();
            System.out.println("Estoque de tecidos");
            System.out.println("1. Cadastrar tecido");
            System.out.println("2. Listar estoque");
            System.out.println("3. Buscar por tipo");
            System.out.println("4. Remover tecido");
            System.out.println("0. Sair");
            System.out.print("Opcao: ");
            try {
                opcao = teclado.nextInt();
                teclado.nextLine();
                switch (opcao) {
                    case 1:
                        cadastraTecido();
                        break;
                    case 2:
                        listaEstoque();
                        break;
                    case 3:
                        buscaTecido();
                        break;
                    case 4:
                        removeTecido();
                        break;
                    case 0:
                        System.out.println("Salvando e saindo.");
                        break;
                    default:
                        System.out.println("Opcao invalida. Digite de 0 a 4.");
                }
            }
            catch (NoSuchElementException elementException) {
                System.err.println("Entrada invalida. Digite novamente.");
                teclado.nextLine();
            }
        } while (opcao != 0);
    }
    public static int procuraCodigo(int codigo) {
        int posicao = -1;
        for (int i = 0; i < total; i++) {
            if (codigos[i] == codigo) {
                posicao = i;
            }
        }
        return posicao;
    }
    public static void mostraTipos() {
        for (int i = 0; i < tiposTecido.length; i++) {
            System.out.println((i + 1) + ". " + tiposTecido[i]);
        }
    }
    public static void cadastraTecido() {
        if (total == max) {
            System.out.println("Estoque cheio.");
        } else {
            System.out.print("Codigo do tecido: ");
            int codigo = teclado.nextInt();

            if (procuraCodigo(codigo) != -1) {
                teclado.nextLine();
                System.out.println("Ja existe um tecido com esse codigo.");
            } else {
                mostraTipos();
                System.out.print("Tipo do tecido: ");
                int escolha = teclado.nextInt();

                if (escolha < 1 || escolha > tiposTecido.length) {
                    teclado.nextLine();
                    System.out.println("Tipo invalido. Digite de 1 a " + tiposTecido.length + ".");
                } else {
                    System.out.print("Metros em estoque: ");
                    double qtdMetros = teclado.nextDouble();
                    System.out.print("Preco por metro: ");
                    double preco = teclado.nextDouble();
                    teclado.nextLine();

                    if (qtdMetros < 0 || preco < 0) {
                        System.out.println("Metros e preco nao podem ser negativos.");
                    } else {
                        codigos[total] = codigo;
                        tipos[total] = tiposTecido[escolha - 1];
                        metros[total] = qtdMetros;
                        precos[total] = preco;
                        total++;
                        System.out.println("Tecido cadastrado.");
                        if (qtdMetros < limiteBaixo) {
                            System.out.println("Esse tecido ja entrou com estoque baixo.");
                        }
                    }
                }
            }
        }
    }
    public static void listaEstoque() {
        if (total == 0) {
            System.out.println("Nenhum tecido cadastrado.");
        } else {
            double valorTotal = 0;
            int qtdBaixo = 0;
            System.out.printf("%-8s %-10s %10s %14s  %s\n", "Codigo", "Tipo", "Metros", "Preco/metro", "Situacao");
            for (int i = 0; i < total; i++) {
                String situacao;
                if (metros[i] < limiteBaixo) {
                    situacao = "estoque baixo";
                    qtdBaixo++;
                } else {
                    situacao = "ok";
                }
                System.out.printf("%-8d %-10s %10.2f %14.2f  %s\n", codigos[i], tipos[i], metros[i], precos[i], situacao);
                valorTotal = valorTotal + metros[i] * precos[i];
            }
            System.out.printf("Valor total do estoque: R$ %.2f\n", valorTotal);
            if (qtdBaixo > 0) {
                System.out.printf("%d tecido(s) com menos de %.0f metros.\n", qtdBaixo, limiteBaixo);
            }
        }
    }
    public static void buscaTecido() {
        mostraTipos();
        System.out.print("Tipo que deseja buscar: ");
        int escolha = teclado.nextInt();
        teclado.nextLine();
        if (escolha < 1 || escolha > tiposTecido.length) {
            System.out.println("Tipo invalido. Digite de 1 a " + tiposTecido.length + ".");
        } else {
            String tipoBuscado = tiposTecido[escolha - 1];
            double somaMetros = 0;
            boolean achou = false;
            for (int i = 0; i < total; i++) {
                if (tipos[i].equals(tipoBuscado)) {
                    if (!achou) {
                        System.out.printf("%-8s %-10s %10s %14s\n", "Codigo", "Tipo", "Metros", "Preco/metro");
                    }
                    System.out.printf("%-8d %-10s %10.2f %14.2f\n", codigos[i], tipos[i], metros[i], precos[i]);
                    somaMetros = somaMetros + metros[i];
                    achou = true;
                }
            }
            if (!achou) {
                System.out.println("Nenhum tecido desse tipo no estoque.");
            } else {
                System.out.printf("Total de %s em estoque: %.2f metros\n", tipoBuscado, somaMetros);
            }
        }
    }
    public static void removeTecido() {
        System.out.print("Codigo do tecido que deseja remover: ");
        int codigo = teclado.nextInt();
        teclado.nextLine();
        int posicao = procuraCodigo(codigo);
        if (posicao == -1) {
            System.out.println("Tecido nao encontrado.");
        } else {
            for (int i = posicao; i < total - 1; i++) {
                codigos[i] = codigos[i + 1];
                tipos[i] = tipos[i + 1];
                metros[i] = metros[i + 1];
                precos[i] = precos[i + 1];
            }
            total--;
            System.out.println("Tecido removido.");
        }
    }
}