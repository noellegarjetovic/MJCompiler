package rs.ac.bg.etf.pp1;

import java.io.*;

public class ExecHelper {

    public static String runProgram(String objPath) throws Exception {

        ProcessBuilder pb = new ProcessBuilder(
                "java",
                "-cp", "lib/mj-runtime-1.1.jar",
                "rs.etf.pp1.mj.runtime.Run",
                objPath
        );

        pb.redirectErrorStream(true);

        Process p = pb.start();

        BufferedReader br = new BufferedReader(
                new InputStreamReader(p.getInputStream())
        );

        StringBuilder sb = new StringBuilder();
        String line;

        while ((line = br.readLine()) != null) {
            sb.append(line).append("\n");
        }

        p.waitFor();
        return sb.toString().trim();
    }
    
    public static String normalizeOutput(String text) {

        StringBuilder out = new StringBuilder();

        for (String line : text.split("\n")) {

            line = line.trim();
            if (line.isEmpty()) continue;

            // linije koje runtime dodaje i treba ignorisati
            if (line.startsWith("Completion took")) continue;
            if (line.startsWith("Run")) continue;
            if (line.startsWith("Execution")) continue;
            if (line.startsWith("Error")) continue;

            
            out.append(line).append("\n");
        }

        return out.toString().trim();
    }

}
