import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class Main {
    public static void main(String[] args) throws IOException {
        // Read the entire JSON file as a string
        String json = new String(Files.readAllBytes(Paths.get("input.json")));
        json = json.replaceAll("[\\n\\r ]", ""); // Remove whitespace

        // Debug: print the first 100 chars of the JSON to verify reading
        System.out.println("Raw JSON string starts with: " + json.substring(0, Math.min(100, json.length())));

        // Extract k from keys object
        int k = extractIntValue(json, "\"k\"");
        System.out.println("k = " + k);

        Map<Integer, String[]> roots = new TreeMap<>();

        for (int i = 1; i <= k; i++) {
            String searchKey = "\"" + i + "\":{";
            int pos = json.indexOf(searchKey);
            if (pos == -1) {
                System.err.println("Could not find root with key: " + i);
                break;
            }

            int basePos = json.indexOf("\"base\":\"", pos) + 8;
            int baseEnd = json.indexOf("\"", basePos);
            String base = json.substring(basePos, baseEnd);

            int valPos = json.indexOf("\"value\":\"", pos) + 9;
            int valEnd = json.indexOf("\"", valPos);
            String value = json.substring(valPos, valEnd);

            roots.put(i, new String[]{base, value});
        }

        System.out.println("Number of roots found: " + roots.size());
        if (roots.size() < k) {
            System.err.println("Error: found only " + roots.size() + " roots, but k=" + k);
            return;
        }

        List<Integer> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();

        for (Map.Entry<Integer, String[]> e : roots.entrySet()) {
            xs.add(e.getKey());
            String base = e.getValue()[0];
            String val = e.getValue()[1];
            ys.add(new BigInteger(val, Integer.parseInt(base)));
        }

        // Lagrange interpolation at x = 0 to find the constant term c
        BigInteger c = BigInteger.ZERO;
        for (int i = 0; i < k; i++) {
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;
            for (int j = 0; j < k; j++) {
                if (i == j) continue;
                numerator = numerator.multiply(BigInteger.valueOf(-xs.get(j)));
                denominator = denominator.multiply(BigInteger.valueOf(xs.get(i) - xs.get(j)));
            }
            c = c.add(ys.get(i).multiply(numerator).divide(denominator));
        }

        System.out.println("Secret c = " + c);
    }

    private static int extractIntValue(String json, String key) {
        int pos = json.indexOf(key);
        if (pos == -1) return -1;
        int colon = json.indexOf(":", pos);
        int comma = json.indexOf(",", colon);
        int end = (comma == -1) ? json.indexOf("}", colon) : comma;
        String val = json.substring(colon + 1, end).replaceAll("[^0-9]", "");
        return Integer.parseInt(val);
    }
}