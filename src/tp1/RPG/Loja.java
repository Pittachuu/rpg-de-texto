package tp1.RPG;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Representa a loja do jogo onde o personagem pode comprar itens com ouro.
 * O catálogo é filtrado pelo nível do personagem.
 * Itens não-consumíveis desaparecem após compra para evitar duplicados.
 *
 * @author Gabriel Siopa
 * @version 1.0
 */
public class Loja {

    private Scanner    scanner;
    private List<Item> catalogo;

    /**
     * Cria uma nova instância da Loja.
     *
     * @param scanner scanner para leitura de input
     */
    public Loja(Scanner scanner) {
        this.scanner  = scanner;
        this.catalogo = new ArrayList<>();
        inicializarCatalogo();
    }

    private void inicializarCatalogo() {
        // Consumíveis (sempre disponíveis)
        catalogo.add(new Item("Poção de Vida",      Item.CONSUMIVEL,  10, 30, 1));
        catalogo.add(new Item("Poção Grande",        Item.CONSUMIVEL,  25, 70, 3));
        catalogo.add(new Item("Elixir de Cura",      Item.CONSUMIVEL,  50, 150, 6));

        // Armas
        catalogo.add(new Item("Espada Curta",        Item.ARMA,        25,  5, 1));
        catalogo.add(new Item("Machado de Ferro",    Item.ARMA,        50, 12, 3));
        catalogo.add(new Item("Espada de Aço",       Item.ARMA,       100, 22, 5));
        catalogo.add(new Item("Espada Lendária",     Item.ARMA,       200, 40, 8));

        // Armaduras
        catalogo.add(new Item("Escudo de Madeira",   Item.ARMADURA,    20,  3, 1));
        catalogo.add(new Item("Armadura de Couro",   Item.ARMADURA,    55,  8, 3));
        catalogo.add(new Item("Peitoral de Ferro",   Item.ARMADURA,   110, 16, 5));
        catalogo.add(new Item("Armadura Lendária",   Item.ARMADURA,   220, 30, 8));
    }

    /**
     * Abre o menu interativo da loja para o personagem.
     * Mostra os itens disponíveis com base no nível e permite a compra.
     *
     * @param personagem personagem que acede à loja
     */
    public void entrar(Personagem personagem) {
        System.out.println("\n🏪 --- Bem-vindo a Loja! --- 🏪");
        System.out.println("💰 Ouro: " + personagem.getInventario().getOuro());

        // Filtra: nível suficiente e (consumível OU não possui ainda)
        List<Item> disponiveis = new ArrayList<>();
        for (Item item : catalogo) {
            if (!item.disponivelPara(personagem.getNivel())) continue;
            if (!item.isConsumivel() && personagemTemItem(personagem, item)) continue;
            disponiveis.add(item);
        }

        if (disponiveis.isEmpty()) {
            System.out.println("❌ Sem itens disponíveis.");
            return;
        }

        System.out.println("\nItens disponíveis:");
        for (int i = 0; i < disponiveis.size(); i++) {
            Item it = disponiveis.get(i);
            System.out.printf("  %d. %-25s %3d moedas%n", i + 1, it, it.getPreco());
        }
        System.out.println("  0. Sair da loja");
        System.out.print("Escolha: ");

        int escolha;
        try { escolha = Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { escolha = 0; }

        if (escolha == 0) return;
        if (escolha < 1 || escolha > disponiveis.size()) {
            System.out.println("❌ Opção inválida.");
            return;
        }

        Item item = disponiveis.get(escolha - 1);
        if (personagem.getInventario().gastarOuro(item.getPreco())) {
            personagem.getInventario().adicionarItem(item);
            if (!item.isConsumivel()) catalogo.remove(item);
            System.out.println("✅ Compraste: " + item.getNome()
                    + "! Ouro restante: " + personagem.getInventario().getOuro());
        } else {
            System.out.println("❌ Ouro insuficiente!");
        }
    }

    private boolean personagemTemItem(Personagem p, Item item) {
        for (Item i : p.getInventario().getItens())
            if (i.getNome().equals(item.getNome())) return true;
        Item arma     = p.getInventario().getArmaEquipada();
        Item armadura = p.getInventario().getArmaduraEquipada();
        if (arma     != null && arma.getNome().equals(item.getNome()))     return true;
        if (armadura != null && armadura.getNome().equals(item.getNome())) return true;
        return false;
    }
}
