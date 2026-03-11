package tp1.RPG;

/**
 * Representa um inimigo no jogo RPG.
 * Cada inimigo tem nome, vida, ataque, defesa e recompensas de experiência e ouro.
 *
 * @author Gabriel Siopa
 * @version 1.0
 */
public class Inimigo {
    private String nome;
    private int vida;
    private int vidaMaxima;
    private int ataque;
    private int defesa;
    private int expRecompensa;
    private int ouroRecompensa;

    /**
     * Cria um novo Inimigo.
     *
     * @param nome           nome do inimigo
     * @param vida           pontos de vida iniciais
     * @param ataque         valor de ataque base
     * @param defesa         valor de defesa base
     * @param expRecompensa  experiência concedida ao ser derrotado
     * @param ouroRecompensa ouro concedido ao ser derrotado
     */
    public Inimigo(String nome, int vida, int ataque, int defesa, int expRecompensa, int ouroRecompensa) {
        this.nome = nome;
        this.vidaMaxima = vida;
        this.vida = vida;
        this.ataque = ataque;
        this.defesa = defesa;
        this.expRecompensa = expRecompensa;
        this.ouroRecompensa = ouroRecompensa;
    }

    public String getNome() { return nome; }
    public int getVida() { return vida; }
    public int getVidaMaxima() { return vidaMaxima; }
    public int getExpRecompensa() { return expRecompensa; }
    public int getOuroRecompensa() { return ouroRecompensa; }

    public boolean isVivo() {
        return vida > 0;
    }

    /**
     * Aplica dano físico ao inimigo, subtraindo a sua defesa.
     *
     * @param dano dano bruto causado
     * @return dano real aplicado (mínimo 1)
     */
    public int receberDano(int dano) {
        int danoReal = Math.max(1, dano - defesa);
        vida -= danoReal;
        if (vida < 0) vida = 0;
        return danoReal;
    }


    /**
     * Executa o ataque do inimigo contra o personagem.
     *
     * @param personagem personagem a ser atacado
     */
    public void atacar(Personagem personagem) {
        System.out.println("\nTurno do " + nome + ":");
        int danoCausado = personagem.receberDano(ataque);
        System.out.println(nome + " atacou-te por " + danoCausado + " de dano!");
        System.out.println("A tua vida: " + personagem.getVida() + "/" + personagem.getVidaMaxima());
    }
}
