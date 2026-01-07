package rs.ac.bg.etf.pp1;

import java.io.*;
import rs.etf.pp1.mj.runtime.Code;

public class DisasmHelper {

    /**
     * Pokreće PRAVI mj-runtime disasm kao eksterni proces,
     * isto kao u build.xml.
     */
    public static String disasmFull(String objPath) throws Exception {

        ProcessBuilder pb = new ProcessBuilder(
                "java",
                "-cp", "lib/mj-runtime-1.1.jar",
                "rs.etf.pp1.mj.runtime.disasm",
                objPath
        );

        pb.redirectErrorStream(true);

        Process p = pb.start();

        BufferedReader br = new BufferedReader(
                new InputStreamReader(p.getInputStream())
        );

        StringBuilder output = new StringBuilder();
        String line;

        while ((line = br.readLine()) != null) {
            output.append(line).append("\n");
        }

        p.waitFor();
        return output.toString();
    }

    
    /**
     * Izvlači samo deo bajtkoda koji pripada main metodi.
     * Main se nalazi na adresi Code.mainPc.
     * 
     * Format linija disasm-a:
     *   120: enter 0 1
     *   123: const_5
     *   ...
     */
    public static String extractMain(String fullDisasm, int mainPc) {

        StringBuilder out = new StringBuilder();
        boolean inMain = false;

        for (String raw : fullDisasm.split("\n")) {

            String line = raw.trim();

            // Prepoznaj liniju sa adresom
            if (line.matches("^[0-9]+:.*")) {
                int addr = Integer.parseInt(line.substring(0, line.indexOf(':')));

                if (addr == mainPc) {
                    inMain = true;
                    // ukloni prefiks "120:" → ostaje samo instrukcija
                    line = line.substring(line.indexOf(':') + 1).trim();
                }
            }

            if (inMain) {

                // Ako i dalje ima adresu 
                if (line.matches("^[0-9]+:.*")) {
                    line = line.substring(line.indexOf(':') + 1).trim();
                }

                if (!line.isEmpty())
                    out.append(line).append("\n");
            }
        }

        return out.toString().trim();
    }


    /**
     * Normalizuje disasm tako da ostane samo lista instrukcija.
     * Uklanja adrese, whitespace i prazne linije.
     */
    public static String normalizeDisasm(String text) {
        StringBuilder out = new StringBuilder();

        for (String line : text.split("\n")) {

            line = line.trim();
            line = line.replaceAll("\\s+$", "");  // uklanja trailing whitespace


            // izbaci adresu npr "123: ..."
            if (line.matches("^[0-9]+:.*")) {
                line = line.substring(line.indexOf(':') + 1).trim();
            }
            
            if (line.startsWith("call")) {
                line = "call";
            }
            
            line = line.replaceAll("\\(=\\s*[-0-9]+\\)", "").trim();

            if (line.isEmpty()) continue;

            out.append(line).append("\n");
        }

        return out.toString().trim();
    }
}
