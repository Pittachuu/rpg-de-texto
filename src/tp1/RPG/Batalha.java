package tp1.RPG;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Gere o fluxo de combate por turnos entre o personagem e um inimigo.
 * Suporta ações de atacar, fugir e usar itens.
 * O resultado da batalha determina recompensas (XP e ouro).
 *
 * @author Gabriel Siopa
 * @version 1.0
 */
public class Batalha {

    private Personagem personagem;
    private Inimigo    inimigo;
    private Scanner    scanner;
    private boolean    combateBoss;

    /**
     * Cria uma nova instância de Batalha.
     *
     * @param personagem personagem jogável
     * @param inimigo    inimigo a combater
     * @param scanner    scanner para leitura de input do utilizador
     * @param combateBoss {@code true} se o inimigo for um boss (sem fuga possível)
     */
    public Batalha(Personagem personagem, Inimigo inimigo, Scanner scanner, boolean combateBoss) {
        this.personagem  = personagem;
        this.inimigo     = inimigo;
        this.scanner     = scanner;
        this.combateBoss = combateBoss;
    }

    /**
     * Inicia a batalha e executa o loop de turnos até um dos combatentes ser derrotado ou o jogador fugir.
     *
     * @return {@code true} se o personagem venceu; {@code false} se fugiu ou foi derrotado
     */
    public boolean iniciar() {
        if (combateBoss) {
            System.out.println("\n💥 ===================== 💥");
            System.out.println("      BATALHA DE BOSS!");
            System.out.println("  " + inimigo.getNome());
            System.out.println("💥 ===================== 💥");
        } else {
            System.out.println("\n⚠️  Um " + inimigo.getNome() + " selvagem apareceu! ⚠️");
        }

        while (personagem.isVivo() && inimigo.isVivo()) {
            // --- Estado ---
            System.out.println("\n--- ⚔️  Batalha ⚔️ ---");
            System.out.println(personagem.getNome() + ": ❤️  "
                    + personagem.getVida() + "/" + personagem.getVidaMaxima());
            System.out.println(inimigo.getNome() + ":  ❤️  "
                    + inimigo.getVida() + "/" + inimigo.getVidaMaxima());

            // --- Opções ---
            System.out.println("1. ⚔️  Atacar");
            System.out.println("2. 🏃 Fugir" + (combateBoss ? " (Boss — impossível!)" : ""));
            System.out.println("3. 🎒 Usar item");
            System.out.print("Escolha: ");
            String acao = scanner.nextLine().trim();
            System.out.println();

            boolean inimigoAtacaDepois = false;

            if (acao.equals("1")) {
                personagem.atacar(inimigo);
                inimigoAtacaDepois = true;

            } else if (acao.equals("2")) {
                if (combateBoss) {
                    System.out.println("❌ Não podes fugir de um Boss!");
                } else if (Math.random() < 0.6) {
                    System.out.println("🏃 Fugiste com sucesso!");
                    return false;
                } else {
                    System.out.println("❌ Fuga falhou! " + inimigo.getNome() + " bloqueou a saída!");
                    inimigoAtacaDepois = true;
                }

            } else if (acao.equals("3")) {
                if (usarItemEmBatalha()) inimigoAtacaDepois = true;

            } else {
                System.out.println("❌ Opção inválida!");
            }

            if (inimigoAtacaDepois && inimigo.isVivo()) {
                inimigo.atacar(personagem);
            }
        }

        // --- Resultado ---
        if (personagem.isVivo()) {
            System.out.println("\n🏆 Derrotaste o " + inimigo.getNome() + "! 🏆");
            personagem.ganharExperiencia(inimigo.getExpRecompensa());
            System.out.println("🪙 Ganhaste " + inimigo.getOuroRecompensa() + " moedas de ouro!");
            personagem.getInventario().adicionarOuro(inimigo.getOuroRecompensa());

            if (!combateBoss && Math.random() < 0.4) {
                Item pocao = new Item("Poção de Vida", Item.CONSUMIVEL, 10, 30, 1);
                System.out.println("🧪 Encontraste uma Poção de Vida!");
                personagem.getInventario().adicionarItem(pocao);
            }
            return true;
        } else {
            System.out.println("\n💀 Foste derrotado pelo " + inimigo.getNome() + "... 💀");
            return false;
        }
    }

    // ---------- Usar item em batalha ----------

    /**
     * Apresenta a lista de consumíveis do inventário e aplica o eleito.
     * O inimigo atacará depois se um item for usado.
     *
     * @return {@code true} se um item foi efetivamente usado
     */
    private boolean usarItemEmBatalha() {
        List<Item> consumiveis = new ArrayList<>();
        for (Item item : personagem.getInventario().getItens())
            if (item.isConsumivel()) consumiveis.add(item);

        if (consumiveis.isEmpty()) {
            System.out.println("❌ Não tens consumíveis!");
            return false;
        }

        System.out.println("🎒 Qual item? (0 para cancelar)");
        for (int i = 0; i < consumiveis.size(); i++)
            System.out.println("  " + (i + 1) + ". " + consumiveis.get(i));
        System.out.print("Escolha: ");

        int escolha = lerInt();
        if (escolha == 0) return false;
        if (escolha < 1 || escolha > consumiveis.size()) {
            System.out.println("❌ Número inválido.");
            return false;
        }

        Item item = consumiveis.get(escolha - 1);
        personagem.getInventario().removerItem(item);
        personagem.curar(item.getEfeito());
        return true;
    }

    /**
     * Lê um número inteiro da consola, devolvendo -1 em caso de entrada inválida.
     *
     * @return inteiro lido ou -1
     */
    private int lerInt() {
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
