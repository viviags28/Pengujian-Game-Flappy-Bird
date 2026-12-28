
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    // Test 1: Menguji inisialisasi Player
    @Test
    void testPlayerInitialization() {
        Player player = new Player(100, 200, 34, 24, null);

        assertEquals(100, player.getPosX(),
                "Posisi X awal seharusnya 100");
        assertEquals(200, player.getPosY(),
                "Posisi Y awal seharusnya 200");
        assertEquals(34, player.getWidth(),
                "Lebar Player seharusnya 34");
        assertEquals(24, player.getHeight(),
                "Tinggi Player seharusnya 24");
        assertEquals(0, player.getVelocityY(),
                "Kecepatan vertikal awal seharusnya 0");

        System.out.println("HASIL TEST PLAYER INITIALIZATION");
        System.out.println("Posisi X       : " + player.getPosX());
        System.out.println("Posisi Y       : " + player.getPosY());
        System.out.println("Lebar          : " + player.getWidth());
        System.out.println("Tinggi         : " + player.getHeight());
        System.out.println("Velocity Y     : " + player.getVelocityY());
    }

    // Test 2: Menguji setter dan getter posisi Y
    @Test
    void testSetPosY() {
        Player player = new Player(100, 200, 34, 24, null);

        player.setPosY(300);

        assertEquals(300, player.getPosY(),
                "Posisi Y seharusnya berubah menjadi 300");

        System.out.println("\nHASIL TEST SET POS Y");
        System.out.println("Posisi Y awal   : 200");
        System.out.println("Posisi Y aktual : " + player.getPosY());
        System.out.println("Posisi Y harapan: 300");
    }
}