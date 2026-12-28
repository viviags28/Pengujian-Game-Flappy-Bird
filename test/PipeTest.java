
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PipeTest {

    // Test 1: Menguji inisialisasi Pipe
    @Test
    void testPipeInitialization() {
        Pipe pipe = new Pipe(360, 100, 64, 512, null);

        assertEquals(360, pipe.getPosX(),
                "Posisi X awal seharusnya 360");
        assertEquals(100, pipe.getPosY(),
                "Posisi Y awal seharusnya 100");
        assertEquals(64, pipe.getWidth(),
                "Lebar Pipe seharusnya 64");
        assertEquals(512, pipe.getHeight(),
                "Tinggi Pipe seharusnya 512");
        assertEquals(0, pipe.getVelocityX(),
                "Kecepatan horizontal awal seharusnya 0");
        assertFalse(pipe.isPassed(),
                "Status passed awal seharusnya false");

        System.out.println("HASIL TEST PIPE INITIALIZATION");
        System.out.println("Posisi X       : " + pipe.getPosX());
        System.out.println("Posisi Y       : " + pipe.getPosY());
        System.out.println("Lebar          : " + pipe.getWidth());
        System.out.println("Tinggi         : " + pipe.getHeight());
        System.out.println("Velocity X     : " + pipe.getVelocityX());
        System.out.println("Status Passed  : " + pipe.isPassed());
    }

    // Test 2: Menguji perubahan status passed menjadi true
    @Test
    void testSetPassed() {
        Pipe pipe = new Pipe(360, 100, 64, 512, null);

        pipe.setPassed(true);

        assertTrue(pipe.isPassed(),
                "Status passed seharusnya berubah menjadi true");

        System.out.println("\nHASIL TEST SET PASSED");
        System.out.println("Status awal    : false");
        System.out.println("Status aktual  : " + pipe.isPassed());
        System.out.println("Status harapan : true");
    }
}