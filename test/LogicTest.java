import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Assertions;

import javax.swing.JPanel;
import java.awt.event.KeyEvent;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

class LogicTest {

    private Logic createLogic() {
        Logic logic = new Logic();

        logic.gameLoop.stop();
        logic.pipesColdown.stop();

        return logic;
    }

    // HELPER BASIS PATH

    private Logic siapkan() {
        Logic logic = createLogic();
        logic.getPipes().clear();
        return logic;
    }

    private Pipe tambahPipa(Logic logic, int x, int y) {
        Pipe pipe = new Pipe(x, y, 64, 512, null);
        logic.getPipes().add(pipe);
        return pipe;
    }

    // BASIS PATH TESTING updateScore() (6 test)

    @Test
    void basisPath1_tanpaPipa() {
        Logic logic = siapkan();
        logic.updateScore();
        assertEquals(0, logic.score);
    }

    @Test
    void basisPath2_pipaBawahDilewati() {
        Logic logic = siapkan();
        Pipe pipe = tambahPipa(logic, 100, 200);
        logic.updateScore();
        assertEquals(0, logic.score);
        assertFalse(pipe.isPassed());
    }

    @Test
    void basisPath3_pipaSudahDihitung() {
        Logic logic = siapkan();
        Pipe pipe = tambahPipa(logic, 100, -100);
        pipe.setPassed(true);
        logic.updateScore();
        assertEquals(0, logic.score);
        assertTrue(pipe.isPassed());
    }

    @Test
    void basisPath4_pipaBelumDilewati() {
        Logic logic = siapkan();
        Pipe pipe = tambahPipa(logic, 116, -100);
        logic.updateScore();
        assertEquals(0, logic.score);
        assertFalse(pipe.isPassed());
    }

    @Test
    void basisPath5_skorNaikTanpaView() {
        Logic logic = siapkan();
        Pipe pipe = tambahPipa(logic, 100, -100);
        logic.updateScore();
        assertEquals(1, logic.score);
        assertTrue(pipe.isPassed());
    }

    @Test
    void basisPath6_skorNaikDenganView() {
        Logic logic = siapkan();
        int[] tampil = {0};
        logic.setView(new View(logic) {
            @Override
            public void updateScore(int score) {
                tampil[0] = score;
            }
        });
        Pipe pipe = tambahPipa(logic, 100, -100);
        logic.updateScore();
        assertEquals(1, logic.score);
        assertEquals(1, tampil[0]);
        assertTrue(pipe.isPassed());
    }

    // UNIT TEST

    @Test
    void testCollisionWithPipe() {
        Logic logic = createLogic();

        Pipe pipe = new Pipe(180, 320, 64, 512, null);
        logic.getPipes().add(pipe);

        logic.checkCollisionAndScore();

        assertTrue(logic.isGameOver(),
                "Game Over seharusnya true setelah tabrakan dengan pipa");

        System.out.println("\nHASIL TEST COLLISION WITH PIPE");
        System.out.println("Posisi Player    : X=180, Y=320");
        System.out.println("Posisi Pipe      : X=180, Y=320");
        System.out.println("Game Over aktual : " + logic.isGameOver());
        System.out.println("Game Over harapan: true");
    }

    @Test
    void testPlayerFallsBelowScreen() {
        Logic logic = createLogic();

        logic.getPlayer().setPosY(617);

        logic.checkCollisionAndScore();

        assertTrue(logic.isGameOver(),
                "Game Over seharusnya true ketika Player jatuh melewati layar");

        System.out.println("\nHASIL TEST PLAYER FALLS BELOW SCREEN");
        System.out.println("Posisi Y Player  : " + logic.getPlayer().getPosY());
        System.out.println("Batas bawah      : 616");
        System.out.println("Game Over aktual : " + logic.isGameOver());
    }

    @Test
    void testNoCollision() {
        Logic logic = createLogic();

        Pipe pipe = new Pipe(300, 100, 64, 512, null);
        logic.getPipes().add(pipe);

        logic.checkCollisionAndScore();

        assertFalse(logic.isGameOver(),
                "Game Over seharusnya false jika tidak terjadi tabrakan");

        System.out.println("\nHASIL TEST NO COLLISION");
        System.out.println("Posisi Player    : X=180, Y=320");
        System.out.println("Posisi Pipe      : X=300, Y=100");
        System.out.println("Game Over aktual : " + logic.isGameOver());
    }

    @Test
    void testUpdateScore() {
        Logic logic = createLogic();

        Pipe pipe = new Pipe(100, -100, 64, 512, null);
        logic.getPipes().add(pipe);

        logic.updateScore();

        assertEquals(1, logic.score,
                "Skor seharusnya bertambah menjadi 1");
        assertTrue(pipe.isPassed(),
                "Status passed seharusnya berubah menjadi true");

        System.out.println("\nHASIL TEST UPDATE SCORE");
        System.out.println("Posisi Pipe      : X=100, Y=-100");
        System.out.println("Lebar Pipe       : 64");
        System.out.println("Posisi Player X  : 180");
        System.out.println("Skor aktual      : " + logic.score);
        System.out.println("Status Passed    : " + pipe.isPassed());
    }

    @Test
    void testResetGame() {
        Logic logic = createLogic();

        logic.gameOver = true;
        logic.score = 5;
        logic.getPlayer().setPosY(500);

        logic.getPipes().add(
                new Pipe(100, 100, 64, 512, null)
        );

        logic.resetGame();

        assertFalse(logic.isGameOver(),
                "Game Over seharusnya false setelah reset");
        assertEquals(0, logic.score,
                "Skor seharusnya kembali menjadi 0");
        assertEquals(320, logic.getPlayer().getPosY(),
                "Posisi Y Player seharusnya kembali menjadi 320");
        assertTrue(logic.getPipes().isEmpty(),
                "Daftar Pipe seharusnya kosong setelah reset");

        System.out.println("\nHASIL TEST RESET GAME");
        System.out.println("Game Over aktual : " + logic.isGameOver());
        System.out.println("Skor aktual      : " + logic.score);
        System.out.println("Posisi Y Player  : " + logic.getPlayer().getPosY());
        System.out.println("Jumlah Pipe      : " + logic.getPipes().size());
    }

    // UNIT TEST TAMBAHAN: move()

    @Test
    void testMoveWithPipe() {
        Logic logic = createLogic();

        logic.gameStarted = true;
        Pipe pipe = new Pipe(300, 100, 64, 512, null);
        logic.getPipes().add(pipe);

        logic.move();

        assertEquals(298, pipe.getPosX(),
                "Pipa seharusnya bergeser ke kiri sebesar 2 piksel");
        assertFalse(logic.isGameOver(),
                "Game Over seharusnya false karena tidak ada tabrakan");

        System.out.println("\nHASIL TEST MOVE WITH PIPE");
        System.out.println("Posisi X Pipe awal  : 300");
        System.out.println("Posisi X Pipe aktual: " + pipe.getPosX());
        System.out.println("Posisi X Pipe harapan: 298");
    }

    // UNIT TEST TAMBAHAN: keyPressed()

    private KeyEvent keyEvent(int keyCode) {
        return new KeyEvent(
                new JPanel(),
                KeyEvent.KEY_PRESSED,
                0,
                0,
                keyCode,
                ' '
        );
    }

    @Test
    void testKeyPressedSpaceStartsGame() {
        Logic logic = createLogic();

        logic.keyPressed(keyEvent(KeyEvent.VK_SPACE));
        logic.pipesColdown.stop();

        assertTrue(logic.isGameStarted(),
                "Game seharusnya dimulai setelah SPACE ditekan");
        assertEquals(-10, logic.getPlayer().getVelocityY(),
                "Velocity Y seharusnya -10 setelah SPACE ditekan");

        System.out.println("\nHASIL TEST KEY SPACE START GAME");
        System.out.println("Game Started aktual : " + logic.isGameStarted());
        System.out.println("Velocity Y aktual   : " + logic.getPlayer().getVelocityY());
    }

    @Test
    void testKeyPressedSpaceWhenGameRunning() {
        Logic logic = createLogic();
        logic.gameStarted = true;
        logic.gameOver = false;
        logic.getPlayer().setVelocityY(5); // sedang jatuh

        logic.keyPressed(keyEvent(KeyEvent.VK_SPACE));
        logic.pipesColdown.stop();

        assertTrue(logic.isGameStarted(),
                "Game tetap berjalan setelah SPACE ditekan");
        assertEquals(-10, logic.getPlayer().getVelocityY(),
                "Velocity Y seharusnya -10 saat SPACE ditekan ketika game berjalan");

        System.out.println("\nHASIL TEST KEY SPACE WHEN GAME RUNNING");
        System.out.println("Velocity Y awal     : 5");
        System.out.println("Velocity Y aktual   : " + logic.getPlayer().getVelocityY());
        System.out.println("Velocity Y harapan  : -10");
    }

    @Test
    void testKeyPressedSpaceWhenGameOver() {
        Logic logic = createLogic();
        logic.gameOver = true;

        logic.keyPressed(keyEvent(KeyEvent.VK_SPACE));
        logic.pipesColdown.stop();

        assertEquals(0, logic.getPlayer().getVelocityY(),
                "Player tidak boleh loncat ketika game over");

        System.out.println("\nHASIL TEST KEY SPACE WHEN GAME OVER");
        System.out.println("Velocity Y aktual   : " + logic.getPlayer().getVelocityY());
    }

    @Test
    void testKeyPressedRRestartsOnlyWhenGameOver() {
        Logic logic = createLogic();
        logic.score = 3;

        logic.keyPressed(keyEvent(KeyEvent.VK_R));
        assertEquals(3, logic.score,
                "Tombol R tidak boleh mereset game jika belum game over");

        logic.gameOver = true;
        logic.keyPressed(keyEvent(KeyEvent.VK_R));

        assertFalse(logic.isGameOver(),
                "Tombol R seharusnya mereset game saat game over");
        assertEquals(0, logic.score,
                "Skor seharusnya 0 setelah restart");

        System.out.println("\nHASIL TEST KEY R RESTART");
        System.out.println("Skor aktual      : " + logic.score);
        System.out.println("Game Over aktual : " + logic.isGameOver());
    }

    // BOUNDARY VALUE ANALYSIS (BVA)

    @ParameterizedTest
    @CsvSource({
            "615, false",
            "616, false",
            "617, true"
    })
    void testBVAPlayerBoundary(int posY, boolean expected) {
        Logic logic = createLogic();

        logic.getPlayer().setPosY(posY);
        logic.checkCollisionAndScore();

        assertEquals(expected, logic.isGameOver());

        System.out.println(
                "BVA checkCollisionAndScore | Y=" + posY
                        + " | Expected=" + expected
                        + " | Actual=" + logic.isGameOver()
        );
    }

    @ParameterizedTest
    @CsvSource({
            "115, 1",
            "116, 0",
            "117, 0"
    })
    void testBVAUpdateScore(int pipeX, int expectedScore) {
        Logic logic = createLogic();

        Pipe pipe = new Pipe(pipeX, -100, 64, 512, null);
        logic.getPipes().add(pipe);

        logic.updateScore();

        assertEquals(expectedScore, logic.score);

        System.out.println(
                "BVA updateScore | Pipe X=" + pipeX
                        + " | Expected Score=" + expectedScore
                        + " | Actual Score=" + logic.score
        );
    }

    @ParameterizedTest
    @CsvSource({
            "-1, 1",
            "0, 1",
            "1, 0"
    })
    void testBVAUpdateScorePipeY(int pipeY, int expectedScore) {
        Logic logic = createLogic();

        Pipe pipe = new Pipe(100, pipeY, 64, 512, null);
        logic.getPipes().add(pipe);

        logic.updateScore();

        assertEquals(expectedScore, logic.score);

        System.out.println(
                "BVA updateScore (Pipe Y) | Pipe Y=" + pipeY
                        + " | Expected Score=" + expectedScore
                        + " | Actual Score=" + logic.score
        );
    }

    @ParameterizedTest
    @CsvSource({
            "0, 0",
            "1, 0",
            "2, 1"
    })
    void testBVAMove(int initialY, int expectedY) {
        Logic logic = createLogic();

        logic.gameStarted = true;
        logic.getPlayer().setPosY(initialY);
        logic.getPlayer().setVelocityY(-2);

        logic.move();

        assertEquals(expectedY, logic.getPlayer().getPosY());

        System.out.println(
                "BVA move | Initial Y=" + initialY
                        + " | Expected Y=" + expectedY
                        + " | Actual Y=" + logic.getPlayer().getPosY()
        );
    }

    @ParameterizedTest
    @CsvSource({
            "-1, -1",
            "0, 0",
            "1, 1"
    })
    void testBVAPlayerSetPosY(int inputPosY, int expectedPosY) {
        Player player = new Player(100, 200, 34, 24, null);

        player.setPosY(inputPosY);

        assertEquals(expectedPosY, player.getPosY());

        System.out.println(
                "BVA Player.setPosY | Input=" + inputPosY
                        + " | Expected=" + expectedPosY
                        + " | Actual=" + player.getPosY()
        );
    }

    @ParameterizedTest
    @CsvSource({
            "-1, -1",
            "0, 0",
            "1, 1"
    })
    void testBVAPipeSetPosX(int inputPosX, int expectedPosX) {
        Pipe pipe = new Pipe(100, 100, 64, 512, null);

        pipe.setPosX(inputPosX);

        assertEquals(expectedPosX, pipe.getPosX());

        System.out.println(
                "BVA Pipe.setPosX | Input=" + inputPosX
                        + " | Expected=" + expectedPosX
                        + " | Actual=" + pipe.getPosX()
        );
    }

    // DECISION TABLE ANALYSIS

    @ParameterizedTest
    @CsvSource({
            "false, false, false",
            "false, true, true",
            "true, false, true",
            "true, true, true"
    })
    void testDecisionTableCollision(
            boolean collision,
            boolean belowScreen,
            boolean expected
    ) {
        Logic logic = createLogic();

        if (collision) {
            logic.getPipes().add(
                    new Pipe(180, 320, 64, 512, null)
            );
        }

        if (belowScreen) {
            logic.getPlayer().setPosY(617);
        }

        logic.checkCollisionAndScore();

        assertEquals(expected, logic.isGameOver());

        System.out.println(
                "Decision Table Collision"
                        + " | Collision=" + collision
                        + " | BelowScreen=" + belowScreen
                        + " | Expected=" + expected
                        + " | Actual=" + logic.isGameOver()
        );
    }

    @ParameterizedTest
    @CsvSource({
            "true, true, true, 1",
            "true, true, false, 0",
            "true, false, true, 0",
            "true, false, false, 0",
            "false, true, true, 0",
            "false, true, false, 0",
            "false, false, true, 0",
            "false, false, false, 0"
    })
    void testDecisionTableUpdateScore(
            boolean eligibleY,
            boolean notPassed,
            boolean passedPlayer,
            int expectedScore
    ) {
        Logic logic = createLogic();

        int pipeY = eligibleY ? -100 : 100;
        int pipeX = passedPlayer ? 100 : 200;

        Pipe pipe = new Pipe(pipeX, pipeY, 64, 512, null);
        pipe.setPassed(!notPassed);

        logic.getPipes().add(pipe);
        logic.updateScore();

        assertEquals(expectedScore, logic.score);

        System.out.println(
                "Decision Table UpdateScore"
                        + " | EligibleY=" + eligibleY
                        + " | NotPassed=" + notPassed
                        + " | PassedPlayer=" + passedPlayer
                        + " | Expected=" + expectedScore
                        + " | Actual=" + logic.score
        );
    }

    @ParameterizedTest
    @CsvSource({
            "false, false, 320",
            "false, true, 320",
            "true, false, 319",
            "true, true, 320"
    })
    void testDecisionTableMove(
            boolean gameStarted,
            boolean gameOver,
            int expectedY
    ) {
        Logic logic = createLogic();

        logic.gameStarted = gameStarted;
        logic.gameOver = gameOver;

        logic.getPlayer().setPosY(320);
        logic.getPlayer().setVelocityY(-2);

        logic.move();

        assertEquals(expectedY, logic.getPlayer().getPosY());

        System.out.println(
                "Decision Table Move"
                        + " | GameStarted=" + gameStarted
                        + " | GameOver=" + gameOver
                        + " | ExpectedY=" + expectedY
                        + " | ActualY=" + logic.getPlayer().getPosY()
        );
    }

    @ParameterizedTest
    @CsvSource({
            // keyCode, gameStarted, gameOver, expectedStarted, expectedGameOver, expectedVelocity, expectedScore
            "32, false, false, true,  false, -10, 3",
            "32, true,  false, true,  false, -10, 3",
            "32, true,  true,  true,  true,    0, 3",
            "82, true,  false, true,  false,   0, 3",
            "82, true,  true,  true,  false,   0, 0"
    })
    void testDecisionTableKeyPressed(
            int keyCode,
            boolean initialStarted,
            boolean initialGameOver,
            boolean expectedStarted,
            boolean expectedGameOver,
            int expectedVelocity,
            int expectedScore) {

        Logic logic = createLogic();

        logic.gameStarted = initialStarted;
        logic.gameOver = initialGameOver;
        logic.score = 3;

        KeyEvent event = new KeyEvent(
                new JPanel(),
                KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(),
                0,
                keyCode,
                KeyEvent.CHAR_UNDEFINED
        );

        logic.keyPressed(event);

        // Menghentikan timer jika tombol SPACE memulainya
        logic.pipesColdown.stop();

        assertEquals(expectedStarted, logic.isGameStarted());
        assertEquals(expectedGameOver, logic.isGameOver());
        assertEquals(expectedVelocity, logic.getPlayer().getVelocityY());
        assertEquals(expectedScore, logic.score);
    }

    @ParameterizedTest
    @CsvSource({
            // gameStarted, gameOver, expectedPlayerY
            "false, false, 320",
            "false, true,  320",
            "true,  false, 319",
            "true,  true,  320"
    })
    void testDecisionTableActionPerformed(
            boolean gameStarted,
            boolean gameOver,
            int expectedPlayerY) {

        Logic logic = createLogic();

        logic.gameStarted = gameStarted;
        logic.gameOver = gameOver;

        logic.getPlayer().setPosY(320);
        logic.getPlayer().setVelocityY(-2);

        logic.actionPerformed(null);

        assertEquals(expectedPlayerY, logic.getPlayer().getPosY());
    }

    // DYNAMIC TEST (@TestFactory + DynamicTest)

    @TestFactory
    Stream<DynamicTest> dynamicTestPlayerBoundary() {
        int[][] data = {
                {615, 0},
                {616, 0},
                {617, 1}
        };

        return Stream.of(data).map(d ->
                dynamicTest("Dynamic checkCollision | posY=" + d[0], () -> {
                    Logic logic = createLogic();

                    logic.getPlayer().setPosY(d[0]);
                    logic.checkCollisionAndScore();

                    assertEquals(d[1] == 1, logic.isGameOver());

                    System.out.println(
                            "Dynamic checkCollision | Y=" + d[0]
                                    + " | Expected=" + (d[1] == 1)
                                    + " | Actual=" + logic.isGameOver()
                    );
                })
        );
    }

    @TestFactory
    Stream<DynamicTest> dynamicTestUpdateScoreBoundary() {
        int[][] data = {
                {115, 1},
                {116, 0},
                {117, 0}
        };

        return Stream.of(data).map(d ->
                dynamicTest("Dynamic updateScore | pipeX=" + d[0], () -> {
                    Logic logic = createLogic();

                    logic.getPipes().add(
                            new Pipe(d[0], -100, 64, 512, null)
                    );
                    logic.updateScore();

                    assertEquals(d[1], logic.score);

                    System.out.println(
                            "Dynamic updateScore | Pipe X=" + d[0]
                                    + " | Expected=" + d[1]
                                    + " | Actual=" + logic.score
                    );
                })
        );
    }

    @TestFactory
    Stream<DynamicTest> dynamicTestMoveDecisionTable() {
        Object[][] data = {
                {false, false, 320},
                {false, true, 320},
                {true, false, 319},
                {true, true, 320}
        };

        return Stream.of(data).map(d ->
                dynamicTest("Dynamic move | started=" + d[0] + ", over=" + d[1], () -> {
                    Logic logic = createLogic();

                    logic.gameStarted = (boolean) d[0];
                    logic.gameOver = (boolean) d[1];
                    logic.getPlayer().setPosY(320);
                    logic.getPlayer().setVelocityY(-2);

                    logic.move();

                    assertEquals((int) d[2], logic.getPlayer().getPosY());

                    System.out.println(
                            "Dynamic move | Started=" + d[0]
                                    + " | Over=" + d[1]
                                    + " | ExpectedY=" + d[2]
                                    + " | ActualY=" + logic.getPlayer().getPosY()
                    );
                })
        );
    }

    // SLICING (bagian teman)

    @Test
    void testDynamicSlicingScoreBertambah() {
        Logic logic = createLogic();

        logic.getPlayer().setPosX(180);
        logic.score = 0;

        Pipe pipe = new Pipe(100, -100, 64, 512, null);
        logic.getPipes().add(pipe);

        logic.updateScore();

        Assertions.assertEquals(1, logic.score);
        Assertions.assertTrue(pipe.isPassed());
    }

    @Test
    void testDynamicSlicingScoreTidakBertambah() {
        Logic logic = createLogic();

        logic.getPlayer().setPosX(180);
        logic.score = 0;

        // X = 116 -> 116 + 64 = 180, bukan < 180, jadi skor tidak bertambah
        Pipe pipe = new Pipe(116, -100, 64, 512, null);
        logic.getPipes().add(pipe);

        logic.updateScore();

        Assertions.assertEquals(0, logic.score);
        Assertions.assertFalse(pipe.isPassed());
    }
}