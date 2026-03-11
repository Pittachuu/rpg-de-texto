package tp1.RPG;

/**
 * Representa o personagem jogável do RPG.
 * Contém atributos de combate (vida, ataque, defesa), progressão (nível, experiência)
 * e inventário.
 *
 * @author Gabriel Siopa
 * @version 1.0
 */
public class Personagem {

    private String nome;
    private int    vida;
    private int    vidaMaxima;
    private int    ataque;
    private int    defesa;
    private int    experiencia;
    private int    nivel;
    private Inventario inventario;

    /**
     * Cria um novo Personagem com os atributos fornecidos.
     *
     * @param nome       nome do herói
     * @param vidaMaxima pontos de vida máximos iniciais
     * @param ataque     valor de ataque base
     * @param defesa     valor de defesa base
     */
    public Personagem(String nome, int vidaMaxima, int ataque, int defesa) {
        this.nome        = nome;
        this.vidaMaxima  = vidaMaxima;
        this.vida        = vidaMaxima;
        this.ataque      = ataque;
        this.defesa      = defesa;
        this.experiencia = 0;
        this.nivel       = 1;
        this.inventario  = new Inventario();
    }

    // ---------- Getters ----------
    public String     getNome()       { return nome; }
    public int        getVida()       { return vida; }
    public int        getVidaMaxima() { return vidaMaxima; }
    public int        getAtaque()     { return ataque; }
    public int        getDefesa()     { return defesa; }
    public int        getNivel()      { return nivel; }
    public Inventario getInventario() { return inventario; }

    public boolean isVivo() { return vida > 0; }

    // ---------- Combate ----------

    /**
     * Aplica dano físico ao personagem, subtraindo defesa total (base + armadura).
     *
     * @param dano dano bruto recebido
     * @return dano real aplicado (mínimo 1)
     */
    public int receberDano(int dano) {
        int defesaTotal = defesa + inventario.getBonusDefesa();
        int danoReal    = Math.max(1, dano - defesaTotal);
        vida -= danoReal;
        if (vida < 0) vida = 0;
        return danoReal;
    }

    /**
     * Executa um ataque físico contra o inimigo usando o ataque total (base + arma).
     *
     * @param inimigo inimigo a atacar
     */
    public void atacar(Inimigo inimigo) {
        int ataqueTotal = ataque + inventario.getBonusAtaque();
        int danoCausado = inimigo.receberDano(ataqueTotal);
        System.out.println("Atacaste o " + inimigo.getNome() + " por " + danoCausado + " de dano!");
    }

    /**
     * Cura o personagem pelo valor indicado, sem ultrapassar a vida máxima.
     *
     * @param cura quantidade de vida a recuperar
     */
    public void curar(int cura) {
        vida += cura;
        if (vida > vidaMaxima) vida = vidaMaxima;
        System.out.println("💚 " + nome + " recuperou " + cura + " vida. Vida: " + vida + "/" + vidaMaxima);
    }

    // ---------- Progressão ----------

    /**
     * Concede experiência ao personagem e sobe de nível se atingir o limite.
     *
     * @param exp experiência a ganhar
     */
    public void ganharExperiencia(int exp) {
        experiencia += exp;
        System.out.println("🌟 Ganhaste " + exp + " de experiência!");
        int expNecessaria = 22 + nivel * 8;
        if (experiencia >= expNecessaria) {
            subirNivel();
        }
    }

    private void subirNivel() {
        int expNecessaria = 22 + nivel * 8;
        experiencia -= expNecessaria;
        nivel++;
        vidaMaxima += 20;
        ataque     += 3;
        defesa     += 2;
        vida = vidaMaxima;
        System.out.println("🎉 Parabéns! " + nome + " subiu para o nível " + nivel + "! 🎉");
        System.out.println("   ❤️  Vida Máx: " + vidaMaxima
                + " | ⚔️  Ataque: " + ataque
                + " | 🛡️  Defesa: " + defesa);
    }

    // ---------- Display ----------

    /**
     * Imprime o estado atual do personagem (vida, ataque, defesa, exp e equipamento).
     */
    public void mostrarStatus() {
        System.out.println("\n⚔️  --- " + nome + " (Nível " + nivel + ") ---");
        System.out.println("❤️  Vida:     " + vida + "/" + vidaMaxima);
        int bonusAtq = inventario.getBonusAtaque();
        int bonusDef = inventario.getBonusDefesa();
        System.out.println("⚔️  Ataque:   " + (ataque + bonusAtq)
                + (bonusAtq > 0 ? " (" + ataque + "+" + bonusAtq + " arma)" : ""));
        System.out.println("🛡️  Defesa:   " + (defesa + bonusDef)
                + (bonusDef > 0 ? " (" + defesa + "+" + bonusDef + " armadura)" : ""));
        System.out.println("🌟 Exp:      " + experiencia + "/" + (22 + nivel * 8));
        if (inventario.getArmaEquipada() != null)
            System.out.println("⚔️  Arma:     " + inventario.getArmaEquipada().getNome());
        if (inventario.getArmaduraEquipada() != null)
            System.out.println("🛡️  Armadura: " + inventario.getArmaduraEquipada().getNome());
        System.out.println("--------------------------------");
    }
}
