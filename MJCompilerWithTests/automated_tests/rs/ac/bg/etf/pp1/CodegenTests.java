package rs.ac.bg.etf.pp1;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CodegenTests {

    @TestFactory
    public Collection<DynamicTest> testAllCodegen() throws Exception {

        File folder = new File("automated_tests/resources/tests/codegen");
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".mj"));

        List<DynamicTest> tests = new ArrayList<>();

        if (files == null) {
            return tests;
        }

        for (File mjFile : files) {
            tests.add(DynamicTest.dynamicTest(
                    "CODEGEN: " + mjFile.getName(),
                    () -> runCodegenTest(mjFile)
            ));
        }

        return tests;
    }

    private void runCodegenTest(File mjFile) throws Exception {

        /* 1. Kompajliranje .mj → .obj */
        String objPath = CompilerRunner.compile(mjFile.getAbsolutePath());

        /* 2. Disasembliranje celog programa */
        String fullDisasm = DisasmHelper.disasmFull(objPath);

        /* 3. Izdvajanje korisničkog koda (main i dalje) */
        String mainSection = DisasmHelper.extractMain(
                fullDisasm,
                CompilerRunner.userCodeStartPc
        );
        mainSection = DisasmHelper.normalizeDisasm(mainSection);

        /* 4. Provera bajtkoda (samo ako postoji .expected fajl) */
        String expectedPath = mjFile.getAbsolutePath().replace(".mj", ".expected");
        File expectedFile = new File(expectedPath);

        if (expectedFile.exists()) {
            String expected = DisasmHelper.normalizeDisasm(
                    new String(Files.readAllBytes(expectedFile.toPath()))
            );

            if (!expected.equals(mainSection)) {
                printDifference(expected, mainSection);
            }

            assertEquals(expected, mainSection,
                    "Mismatch in bytecode for " + mjFile.getName());
        }

        /* 5. Provera izlaza programa (samo ako postoji .out fajl) */
        String outPath = mjFile.getAbsolutePath().replace(".mj", ".out");
        File outFile = new File(outPath);

        if (outFile.exists()) {
            String programOutput = ExecHelper.normalizeOutput(
                    ExecHelper.runProgram(objPath)
            ).trim();

            String expectedOutput = new String(
                    Files.readAllBytes(outFile.toPath())
            ).trim();

            if (!expectedOutput.equals(programOutput)) {
                System.out.println("---- OUTPUT MISMATCH ----");
                System.out.println("Test: " + mjFile.getName());
                System.out.println("Expected:");
                System.out.println(expectedOutput);
                System.out.println("Actual:");
                System.out.println(programOutput);
            }

            assertEquals(expectedOutput, programOutput,
                    "Mismatch in program output for " + mjFile.getName());
        }
    }

    /**
     * Ispisuje prvu liniju gde se očekivani i dobijeni bajtkod razlikuju.
     */
    private void printDifference(String expected, String actual) {

        String[] expLines = expected.split("\n");
        String[] actLines = actual.split("\n");

        System.out.println("\n=== BYTECODE DIFFERENCE DETECTED ===");

        int max = Math.max(expLines.length, actLines.length);

        for (int i = 0; i < max; i++) {
            String e = i < expLines.length ? expLines[i] : "<missing>";
            String a = i < actLines.length ? actLines[i] : "<missing>";

            if (!e.equals(a)) {
                System.out.println("First mismatch at line " + (i + 1));
                System.out.println("EXPECTED: " + e);
                System.out.println("ACTUAL  : " + a);
                return;
            }
        }
    }
}
