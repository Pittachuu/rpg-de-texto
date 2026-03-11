package tp1.RPG;

/**
 * Representa um item do jogo (consumível, arma ou armadura).
 * Cada item tem um tipo, preço, efeito e nível mínimo de desbloqueio na Loja.
 *
 * @author Gabriel Siopa
 * @version 1.0
 */
public class Item {

    // Tipos
    public static final String CONSUMIVEL = "consumivel";
    public static final String ARMA       = "arma";
    public static final String ARMADURA   = "armadura";

    private String nome;
    private String tipo;
    private int    preco;
    private int    efeito;      // cura / bónus de ataque / bónus de defesa
    private int    nivelMinimo;

    /**
     * Cria um novo Item.
     *
     * @param nome        nome do item
     * @param tipo        tipo do item ({@link #CONSUMIVEL}, {@link #ARMA} ou {@link #ARMADURA})
     * @param preco       custo em ouro
     * @param efeito      valor do efeito (cura, bónus de ataque ou bónus de defesa)
     * @param nivelMinimo nível mínimo do jogador para o item aparecer na Loja
     */
    public Item(String nome, String tipo, int preco, int efeito, int nivelMinimo) {
        this.nome        = nome;
        this.tipo        = tipo;
        this.preco       = preco;
        this.efeito      = efeito;
        this.nivelMinimo = nivelMinimo;
    }

    public String getNome()        { return nome; }
    public String getTipo()        { return tipo; }
    public int    getPreco()       { return preco; }
    public int    getEfeito()      { return efeito; }
    public int    getNivelMinimo() { return nivelMinimo; }

    public boolean isArma()       { return ARMA.equals(tipo); }
    public boolean isConsumivel() { return CONSUMIVEL.equals(tipo); }
    public boolean isArmadura()   { return ARMADURA.equals(tipo); }

    /**
     * Verifica se o item está disponível para o nível indicado.
     *
     * @param nivel nível atual do personagem
     * @return {@code true} se o nível é suficiente para este item
     */
    public boolean disponivelPara(int nivel) {
        return nivel >= nivelMinimo;
    }

    @Override
    public String toString() {
        if (isArma())     return nome + " [Arma     | +" + efeito + " ataque]";
        if (isArmadura()) return nome + " [Armadura | +" + efeito + " defesa]";
        return nome + " [Consumível | +" + efeito + " vida]";
    }
}
