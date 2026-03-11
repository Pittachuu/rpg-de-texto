package tp1.RPG;

import java.util.ArrayList;
import java.util.List;

/**
 * Gere o inventário do personagem: lista de itens, ouro, arma equipada e armadura equipada.
 * Fornece métodos para adicionar/remover itens e gerir os slots de equipamento.
 *
 * @author Gabriel Siopa
 * @version 1.0
 */
public class Inventario {

    private List<Item> itens;
    private int        ouro;
    private Item       armaEquipada;    // null se nenhuma
    private Item       armaduraEquipada; // null se nenhuma

    /**
     * Cria um novo Inventário vazio, sem ouro nem equipamento.
     */
    public Inventario() {
        this.itens             = new ArrayList<>();
        this.ouro              = 0;
        this.armaEquipada      = null;
        this.armaduraEquipada  = null;
    }

    // ---------- Itens ----------

    /**
     * Adiciona um item a lista de itens do inventario.
     *
     * @param item item a adicionar
     */
    public void adicionarItem(Item item) { itens.add(item); }

    /**
     * Remove um item da lista de itens do inventário.
     *
     * @param item item a remover
     * @return {@code true} se o item foi encontrado e removido
     */
    public boolean removerItem(Item item) { return itens.remove(item); }

    public List<Item> getItens() { return itens; }

    // ---------- Ouro ----------

    /**
     * Adiciona ouro ao inventário.
     *
     * @param qtd quantidade de ouro a adicionar
     */
    public void adicionarOuro(int qtd) { ouro += qtd; }

    /**
     * Gasta ouro do inventário se o saldo for suficiente.
     *
     * @param qtd quantidade de ouro a gastar
     * @return {@code true} se havia ouro suficiente e foi descontado
     */
    public boolean gastarOuro(int qtd) {
        if (ouro < qtd) return false;
        ouro -= qtd;
        return true;
    }

    public int getOuro() { return ouro; }

    // ---------- Arma ----------

    public Item getArmaEquipada() { return armaEquipada; }

    public int getBonusAtaque() {
        return armaEquipada != null ? armaEquipada.getEfeito() : 0;
    }

    /**
     * Equipa uma arma, devolvendo a anterior ao inventario (se existir).
     *
     * @param arma arma a equipar (deve estar na lista de itens)
     */
    public void equiparArma(Item arma) {
        if (armaEquipada != null) {
            itens.add(armaEquipada);
            System.out.println("  Desequipaste: " + armaEquipada.getNome());
        }
        armaEquipada = arma;
        itens.remove(arma);
        System.out.println("⚔️  Equipaste: " + arma.getNome() + " (+" + arma.getEfeito() + " ataque)");
    }

    // ---------- Armadura ----------

    public Item getArmaduraEquipada() { return armaduraEquipada; }

    public int getBonusDefesa() {
        return armaduraEquipada != null ? armaduraEquipada.getEfeito() : 0;
    }

    /**
     * Equipa uma armadura, devolvendo a anterior ao inventario (se existir).
     *
     * @param armadura armadura a equipar (deve estar na lista de itens)
     */
    public void equiparArmadura(Item armadura) {
        if (armaduraEquipada != null) {
            itens.add(armaduraEquipada);
            System.out.println("  Desequipaste: " + armaduraEquipada.getNome());
        }
        armaduraEquipada = armadura;
        itens.remove(armadura);
        System.out.println("🛡️  Equipaste: " + armadura.getNome() + " (+" + armadura.getEfeito() + " defesa)");
    }

    // ---------- Display ----------

    /**
     * Imprime o estado completo do inventário: ouro, equipamento e itens na mochila.
     */
    public void mostrarInventario() {
        System.out.println("\n🎒 --- Inventário --- 🎒");
        System.out.println("🪙 Ouro: " + ouro);

        if (armaEquipada != null)
            System.out.println("⚔️  Arma:     " + armaEquipada.getNome() + " (+" + armaEquipada.getEfeito() + " ataque)");
        else
            System.out.println("⚔️  Arma:     nenhuma");

        if (armaduraEquipada != null)
            System.out.println("🛡️  Armadura: " + armaduraEquipada.getNome() + " (+" + armaduraEquipada.getEfeito() + " defesa)");
        else
            System.out.println("🛡️  Armadura: nenhuma");

        if (itens.isEmpty()) {
            System.out.println("  Mochila vazia.");
        } else {
            System.out.println("  Itens na mochila:");
            for (int i = 0; i < itens.size(); i++)
                System.out.println("    " + (i + 1) + ". " + itens.get(i));
        }
        System.out.println("----------------------");
    }
}
