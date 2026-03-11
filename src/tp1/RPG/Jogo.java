package tp1.RPG;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Classe principal do jogo RPG de texto.
 * Gere o menu principal, o sistema de regiões progressivas (Floresta, Deserto, Neve, Trevas Eternas),
 * o desbloqueio de bosses e a navegação entre regiões.
 * Ponto de entrada: {@link #main(String[])}.
 *
 * @author Gabriel Siopa
 * @version 1.0
 */
public class Jogo {

    private Scanner    scanner;
    private Personagem personagem;
    private Random     random;
    private Loja       loja;

    // --- Regioes ---
    private List<Regiao> regioesNormais;   // Floresta, Deserto, Neve (desbloqueadas progressivamente)
    private Regiao       trevas;           // null até o boss da Neve ser derrotado
    private Regiao       regiaoAtual;

    // --- Boss tracking ---
    private int          exploracoes;      // na região atual
    private List<String> bossesDerrotados; // nomes de regiões cujos bosses foram vencidos
    private Inimigo      bossAtual;

    private static final int EXPLORACOES_PARA_BOSS = 10;

    /**
     * Cria uma nova instância do Jogo, inicializando o scanner, a loja,
     * as regiões e o rastreio de bosses.
     */
    public Jogo() {
        this.scanner          = new Scanner(System.in);
        this.random           = new Random();
        this.loja             = new Loja(scanner);
        this.regioesNormais   = new ArrayList<>();
        this.regioesNormais.add(Regiao.criarFloresta());
        this.trevas           = null;
        this.regiaoAtual      = regioesNormais.get(0);
        this.exploracoes      = 0;
        this.bossesDerrotados = new ArrayList<>();
        this.bossAtual        = null;
    }

    // =========================================================
    //  INICIO DO JOGO
    // =========================================================

    /**
     * Inicia o jogo: pede o nome do herói e entra no loop principal do menu.
     */
    public void iniciar() {
        System.out.println("=================================");
        System.out.println("🗡️  Bem-vindo ao RPG de Texto! 🛡️");
        System.out.println("=================================");

        System.out.print("Qual é o nome do teu herói? ");
        String nome = scanner.nextLine().trim();
        if (nome.isEmpty()) nome = "Herói";

        personagem = new Personagem(nome, 100, 15, 8);
        System.out.println("\nOlá, ⚔️  " + nome + "! Boa sorte! 🛡️");

        boolean aJogar = true;
        while (aJogar && personagem.isVivo()) {
            mostrarMenuPrincipal();
            String opcao = scanner.nextLine().trim();
            aJogar = processarOpcao(opcao);
        }

        if (!personagem.isVivo()) {
            System.out.println("\n💀 O teu herói tombou em combate. FIM DE JOGO 💀");
            System.out.println("=================================");
        }
        scanner.close();
    }

    // =========================================================
    //  MENU
    // =========================================================

    /**
     * Mostra o menu principal com as opções disponíveis consoante o estado atual do jogo.
     */
    private void mostrarMenuPrincipal() {
        boolean bossDisponivel = bossDisponivel();

        System.out.println("\n" + regiaoAtual.getEmojiHeader()
                + " --- " + regiaoAtual.getNome() + " --- "
                + regiaoAtual.getEmojiHeader());

        System.out.println("1. " + regiaoAtual.getEmojiExplora()
                + " Explorar  (" + exploracoes + "/" + EXPLORACOES_PARA_BOSS + " para boss)");
        System.out.println("2. 🎒 Inventário");
        System.out.println("3. 👤 Estado (" + personagem.getNome() + " Lv." + personagem.getNivel() + ")");
        System.out.println("4. 🏪 Loja");

        if (bossDisponivel) {
            System.out.println("5. 💀 BOSS: " + bossAtual.getNome() + "  ⚠️ DESAFIAR AGORA");
        }

        if (regioesNormais.size() > 1) {
            System.out.println("6. 🗺️  Mudar Região");
        }

        if (trevas != null) {
            System.out.println("7. 🌑 TREVAS ETERNAS (Nível Secreto)");
        }

        System.out.println("0. ❌ Sair");
        System.out.print("Escolha: ");
    }

    /**
     * Processa a opção do menu escolhida pelo jogador.
     *
     * @param opcao string com a opção inserida
     * @return {@code false} se o jogador escolheu sair, {@code true} caso contrário
     */
    private boolean processarOpcao(String opcao) {
        switch (opcao) {
            case "1": explorar(regiaoAtual, false); break;
            case "2": gerirInventario();            break;
            case "3": personagem.mostrarStatus();   break;
            case "4": loja.entrar(personagem);      break;
            case "5":
                if (bossDisponivel()) desafiarBoss();
                else System.out.println("❌ Opção inválida.");
                break;
            case "6":
                if (regioesNormais.size() > 1) mudarRegiao();
                else System.out.println("❌ Opção inválida.");
                break;
            case "7":
                if (trevas != null) explorarTrevas();
                else System.out.println("❌ Opção inválida.");
                break;
            case "0":
                System.out.println("\nAté à próxima aventura, " + personagem.getNome() + "! 👋");
                return false;
            default:
                System.out.println("❌ Opção inválida.");
        }
        return true;
    }

    // =========================================================
    //  EXPLORAR
    // =========================================================

    /**
     * Explora a região indicada, gerando um inimigo aleatório e iniciando combate.
     * Se o jogador vencer e não for exploração das Trevas, incrementa o contador de explorações.
     *
     * @param regiao             região a explorar
     * @param exploracaoTrevas  {@code true} se for exploração das Trevas (não conta para o boss)
     */
    private void explorar(Regiao regiao, boolean exploracaoTrevas) {
        System.out.println("\n" + regiao.getEmojiExplora()
                + " Estás a explorar: " + regiao.getNome() + "...");
        try { Thread.sleep(700); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        Inimigo inimigo = regiao.gerarInimigoAleatorio(personagem.getNivel(), random);
        boolean ganhou  = new Batalha(personagem, inimigo, scanner, false).iniciar();

        if (!exploracaoTrevas && ganhou) {
            exploracoes++;
            verificarBoss(regiao);
        }
    }

    /**
     * Apresenta o sub-menu das Trevas Eternas, permitindo combate aleatório ou desafiar o boss final.
     */
    private void explorarTrevas() {
        System.out.println("\n🌑 Entras nas Trevas Eternas... Escolhe o teu destino:");
        System.out.println("1. 🔥 Combate aleatório nas Trevas");
        System.out.println("2. 💀 DESAFIAR O DEUS DAS TREVAS (Boss Final)");
        System.out.println("0. Voltar");
        System.out.print("Escolha: ");

        String op = scanner.nextLine().trim();
        if (op.equals("1")) {
            explorar(trevas, true);
        } else if (op.equals("2")) {
            Inimigo bossTrevas = trevas.gerarBoss(personagem.getNivel());
            boolean ganhou = new Batalha(personagem, bossTrevas, scanner, true).iniciar();
            if (ganhou) {
                System.out.println("\n🏆 ============================================= 🏆");
                System.out.println("  PARABÉNS, " + personagem.getNome() + "!");
                System.out.println("  Derrotaste O Deus das Trevas!");
                System.out.println("  Tornaste-te a lenda máxima deste mundo!");
                System.out.println("  O jogo continua... para aqueles que procuram mais.");
                System.out.println("🏆 ============================================= 🏆");
            }
        }
    }

    /**
     * Verifica se o número de explorações atingiu o limite para surgir um boss.
     * Se sim, gera o boss e anuncia-o ao jogador.
     *
     * @param regiao região onde a verificação é feita
     */
    private void verificarBoss(Regiao regiao) {
        if (exploracoes >= EXPLORACOES_PARA_BOSS
                && !bossesDerrotados.contains(regiao.getNome())
                && bossAtual == null) {
            bossAtual = regiao.gerarBoss(personagem.getNivel());
            System.out.println("\n⚠️  ======================================== ⚠️");
            System.out.println("  Um BOSS foi avistado na " + regiao.getNome() + "!");
            System.out.println("  " + bossAtual.getNome());
            System.out.println("  Desafia-o no menu principal!");
            System.out.println("⚠️  ======================================== ⚠️");
        }
    }

    /**
     * Indica se existe um boss disponível para desafiar na região atual.
     *
     * @return {@code true} se há boss por derrotar
     */
    private boolean bossDisponivel() {
        return bossAtual != null && !bossesDerrotados.contains(regiaoAtual.getNome());
    }

    // =========================================================
    //  BOSS
    // =========================================================

    /**
     * Inicia o combate contra o boss da região atual.
     * Em caso de vitória, regista o boss como derrotado e tenta desbloquear a próxima região.
     */
    private void desafiarBoss() {
        if (bossAtual == null) return;

        boolean ganhou = new Batalha(personagem, bossAtual, scanner, true).iniciar();
        if (ganhou) {
            bossesDerrotados.add(regiaoAtual.getNome());
            bossAtual   = null;
            exploracoes = 0;
            desbloquearProximaRegiao();
        }
    }

    /**
     * Desbloqueia a próxima região após derrotar o boss da região atual.
     * A sequência é: Floresta → Deserto → Neve → Trevas Eternas (nível secreto).
     */
    private void desbloquearProximaRegiao() {
        String nome = regiaoAtual.getNome();
        if (Regiao.FLORESTA.equals(nome) && !contemRegiao(Regiao.DESERTO)) {
            regioesNormais.add(Regiao.criarDeserto());
            anunciarRegiao("🏜️ ", Regiao.DESERTO, "Novos inimigos aguardam no calor abrasador!");
        } else if (Regiao.DESERTO.equals(nome) && !contemRegiao(Regiao.NEVE)) {
            regioesNormais.add(Regiao.criarNeve());
            anunciarRegiao("❄️ ", Regiao.NEVE, "O frio glacial aguarda os mais corajosos!");
        } else if (Regiao.NEVE.equals(nome) && trevas == null) {
            trevas = Regiao.criarTrevasEternas();
            System.out.println("\n🌑 ============================================= 🌑");
            System.out.println("  As Trevas Eternas foram desbloqueadas!");
            System.out.println("  Um nível secreto aguarda os mais ousados...");
            System.out.println("  Acede pelo menu principal! 🌑");
            System.out.println("🌑 ============================================= 🌑");
        } else {
            System.out.println("\n🏆 Todos os bosses normais foram derrotados!");
            System.out.println("   Continua a explorar ou enfrenta as Trevas Eternas!");
        }
    }

    /**
     * Verifica se uma determinada região já está desbloqueada na lista de regiões normais.
     *
     * @param nome nome da região a verificar
     * @return {@code true} se a região já existe na lista
     */
    private boolean contemRegiao(String nome) {
        for (Regiao r : regioesNormais) {
            if (r.getNome().equals(nome)) return true;
        }
        return false;
    }

    /**
     * Anuncia o desbloqueio de uma nova região com uma mensagem formatada.
     *
     * @param emoji emoji representativo da região
     * @param nome  nome da região desbloqueada
     * @param msg   mensagem descritiva adicional
     */
    private void anunciarRegiao(String emoji, String nome, String msg) {
        System.out.println("\n" + emoji + " ========================================= " + emoji);
        System.out.println("  Nova região desbloqueada: " + nome + "!");
        System.out.println("  " + msg);
        System.out.println("  Usa 'Mudar Região' no menu para ir para lá!");
        System.out.println(emoji + " ========================================= " + emoji);
    }

    // =========================================================
    //  MUDAR REGIAO
    // =========================================================

    /**
     * Permite ao jogador escolher e viajar para outra região desbloqueada.
     * Ao mudar de região, o contador de explorações e o boss atual são reiniciados.
     */
    private void mudarRegiao() {
        System.out.println("\n🗺️  Regiões disponíveis:");
        for (int i = 0; i < regioesNormais.size(); i++) {
            Regiao r = regioesNormais.get(i);
            String atual = r.getNome().equals(regiaoAtual.getNome()) ? " ← atual" : "";
            System.out.println("  " + (i + 1) + ". " + r.getEmojiHeader() + " " + r.getNome() + atual);
        }
        System.out.println("  0. Cancelar");
        System.out.print("Escolha: ");

        int escolha = lerInt();
        if (escolha == 0) return;
        if (escolha < 1 || escolha > regioesNormais.size()) {
            System.out.println("❌ Número inválido.");
            return;
        }

        Regiao nova = regioesNormais.get(escolha - 1);
        if (nova.getNome().equals(regiaoAtual.getNome())) {
            System.out.println("❌ Já estás nessa região!");
            return;
        }

        regiaoAtual = nova;
        exploracoes = 0;
        bossAtual   = null;
        System.out.println("➡️  Viajaste para: " + regiaoAtual.getEmojiHeader() + " " + regiaoAtual.getNome());
    }

    // =========================================================
    //  INVENTARIO
    // =========================================================

    /**
     * Abre o menu de gestão do inventário, permitindo usar consumíveis e equipar armas/armaduras.
     */
    private void gerirInventario() {
        Inventario inv = personagem.getInventario();
        inv.mostrarInventario();

        List<Item> itens = inv.getItens();
        boolean temArmas = false, temArmaduras = false, temConsumiveis = false;
        for (Item item : itens) {
            if (item.isArma())       temArmas = true;
            if (item.isArmadura())   temArmaduras = true;
            if (item.isConsumivel()) temConsumiveis = true;
        }

        if (itens.isEmpty()) { System.out.println("(Mochila vazia)"); return; }

        System.out.println("\nO que queres fazer?");
        if (temConsumiveis) System.out.println("1. 🧪 Usar consumível");
        if (temArmas)       System.out.println("2. ⚔️  Equipar arma");
        if (temArmaduras)   System.out.println("3. 🛡️  Equipar armadura");
        System.out.println("0. Voltar");
        System.out.print("Escolha: ");

        String acao = scanner.nextLine().trim();
        if      (acao.equals("1") && temConsumiveis) escolherEUsarConsumivel(inv);
        else if (acao.equals("2") && temArmas)       escolherEEquiparArma(inv);
        else if (acao.equals("3") && temArmaduras)   escolherEEquiparArmadura(inv);
        else if (!acao.equals("0"))                  System.out.println("❌ Opção inválida.");
    }

    /**
     * Pede ao jogador que escolha um consumível do inventário e usa-o.
     *
     * @param inv inventário do personagem
     */
    private void escolherEUsarConsumivel(Inventario inv) {
        List<Item> lista = filtrar(inv, Item.CONSUMIVEL);
        System.out.println("Qual consumível? (0 para cancelar)");
        listar(lista);
        int escolha = lerInt();
        if (escolha == 0) return;
        if (escolha < 1 || escolha > lista.size()) { System.out.println("❌ Inválido."); return; }
        Item item = lista.get(escolha - 1);
        inv.removerItem(item);
        personagem.curar(item.getEfeito());
    }

    /**
     * Pede ao jogador que escolha uma arma do inventário e equipa-a.
     *
     * @param inv inventário do personagem
     */
    private void escolherEEquiparArma(Inventario inv) {
        List<Item> lista = filtrar(inv, Item.ARMA);
        System.out.println("Qual arma? (0 para cancelar)");
        listar(lista);
        int escolha = lerInt();
        if (escolha == 0) return;
        if (escolha < 1 || escolha > lista.size()) { System.out.println("❌ Inválido."); return; }
        inv.equiparArma(lista.get(escolha - 1));
    }

    /**
     * Pede ao jogador que escolha uma armadura do inventário e equipa-a.
     *
     * @param inv inventário do personagem
     */
    private void escolherEEquiparArmadura(Inventario inv) {
        List<Item> lista = filtrar(inv, Item.ARMADURA);
        System.out.println("Qual armadura? (0 para cancelar)");
        listar(lista);
        int escolha = lerInt();
        if (escolha == 0) return;
        if (escolha < 1 || escolha > lista.size()) { System.out.println("❌ Inválido."); return; }
        inv.equiparArmadura(lista.get(escolha - 1));
    }

    /**
     * Filtra os itens do inventário por tipo.
     *
     * @param inv  inventário do personagem
     * @param tipo tipo de item a filtrar (ex.: {@link Item#CONSUMIVEL})
     * @return lista de itens do tipo especificado
     */
    private List<Item> filtrar(Inventario inv, String tipo) {
        List<Item> out = new ArrayList<>();
        for (Item i : inv.getItens()) if (i.getTipo().equals(tipo)) out.add(i);
        return out;
    }

    /**
     * Lista os itens numerados na consola e apresenta o prompt de escolha.
     *
     * @param itens lista de itens a apresentar
     */
    private void listar(List<Item> itens) {
        for (int i = 0; i < itens.size(); i++)
            System.out.println("  " + (i + 1) + ". " + itens.get(i));
        System.out.print("Escolha: ");
    }

    /**
     * Lê um número inteiro da consola, devolvendo -1 em caso de entrada inválida.
     *
     * @return inteiro lido ou -1
     */
    private int lerInt() {
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("❌ Entrada inválida."); return -1; }
    }

    /**
     * Ponto de entrada da aplicação.
     *
     * @param args argumentos da linha de comandos (não utilizados)
     */
    public static void main(String[] args) {
        Jogo jogo = new Jogo();
        jogo.iniciar();
    }
}
