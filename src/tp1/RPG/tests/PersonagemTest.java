package tp1.RPG.tests;

import tp1.RPG.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para a classe {@link Personagem}.
 *
 * @author Gabriel Siopa
 * @version 1.0
 */
class PersonagemTest {

    private Personagem heroi;

    @BeforeEach
    void setUp() {
        heroi = new Personagem("Arthur", 100, 15, 8);
    }

    @Test
    @DisplayName("Atributos base corretos após criação")
    void testAtributosBase() {
        assertEquals("Arthur", heroi.getNome());
        assertEquals(100,      heroi.getVida());
        assertEquals(100,      heroi.getVidaMaxima());
        assertEquals(15,       heroi.getAtaque());
        assertEquals(8,        heroi.getDefesa());
        assertEquals(1,        heroi.getNivel());
        assertTrue(heroi.isVivo());
    }

    @Test
    @DisplayName("receberDano subtrai defesa e aplica mínimo 1")
    void testReceberDano() {
        int danoReal = heroi.receberDano(15); // 15 - 8 defesa = 7
        assertEquals(7, danoReal);
        assertEquals(93, heroi.getVida());
    }

    @Test
    @DisplayName("receberDano com dano inferior à defesa → mínimo 1")
    void testReceberDanoMinimo() {
        int danoReal = heroi.receberDano(5); // 5 - 8 < 0 → 1
        assertEquals(1, danoReal);
        assertEquals(99, heroi.getVida());
    }

    @Test
    @DisplayName("receberDano não vai abaixo de 0")
    void testReceberDanoNaoNegativo() {
        heroi.receberDano(9999);
        assertEquals(0, heroi.getVida());
        assertFalse(heroi.isVivo());
    }

    @Test
    @DisplayName("curar repõe vida mas não ultrapassa máximo")
    void testCurar() {
        heroi.receberDano(50);
        heroi.curar(9999);
        assertEquals(heroi.getVidaMaxima(), heroi.getVida());
    }

    @Test
    @DisplayName("curar com dano parcial repõe corretamente")
    void testCurarParcial() {
        heroi.receberDano(30); // vida = 100 - (30-8) = 78
        heroi.curar(10);      // vida = 88
        assertEquals(88, heroi.getVida());
    }

    @Test
    @DisplayName("Inventário começa vazio e com 0 ouro")
    void testInventarioInicial() {
        assertTrue(heroi.getInventario().getItens().isEmpty());
        assertEquals(0, heroi.getInventario().getOuro());
    }

    @Test
    @DisplayName("receberDano considera bónus de armadura")
    void testDanoComArmadura() {
        Item armadura = new Item("Escudo", Item.ARMADURA, 20, 5, 1);
        heroi.getInventario().adicionarItem(armadura);
        heroi.getInventario().equiparArmadura(armadura);
        // defesa total = 8 + 5 = 13; dano = 15 - 13 = 2
        int danoReal = heroi.receberDano(15);
        assertEquals(2, danoReal);
    }
}
