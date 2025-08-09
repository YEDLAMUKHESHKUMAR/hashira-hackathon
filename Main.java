import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class Main {

    static class Rational {
        BigInteger num, den;
        Rational(BigInteger n, BigInteger d) {
            if (d.signum() == 0) throw new ArithmeticException("Zero denominator");
            if (d.signum() < 0) { n = n.negate(); d = d.negate(); }
            BigInteger g = n.gcd(d);
            num = n.divide(g);
            den = d.divide(g);
        }
        static Rational of(BigInteger v) { return new Rational(v, BigInteger.ONE); }
        static Rational zero() { return new Rational(BigInteger.ZERO, BigInteger.ONE); }
        Rational add(Rational o) {
            return new Rational(num.multiply(o.den).add(o.num.multiply(den)), den.multiply(o.den));
        }
        Rational multiply(Rational o) {
            return new Rational(num.multiply(o.num), den.multiply(o.den));
        }
        Rational divide(Rational o) {
            return new Rational(num.multiply(o.den), den.multiply(o.num));
        }
        @Override
        public String toString() {
            if (den.equals(BigInteger.ONE)) return num.toString();
            return num + "/" + den;
        }
    }

    public static void main(String[] args) throws IOException {
        String json = new String(Files.readAllBytes(Paths.get("input.json")));

        json = json.replaceAll("\\s+", "");

        int n = Integer.parseInt(json.replaceAll(".\"n\":(\\d+).", "$1"));
        int k = Integer.parseInt(json.replaceAll(".\"k\":(\\d+).", "$1"));

        List<BigInteger> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();

        java.util.regex.Pattern p = java.util.regex.Pattern.compile("\"(\\d+)\":\\{\"base\":\"(\\d+)\",\"value\":\"([0-9A-Za-z]+)\"\\}");
        java.util.regex.Matcher m = p.matcher(json);
        while (m.find()) {
            int x = Integer.parseInt(m.group(1));
            int base = Integer.parseInt(m.group(2));
            String valStr = m.group(3);
            BigInteger y = new BigInteger(valStr, base);
            xs.add(BigInteger.valueOf(x));
            ys.add(y);
        }

        List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < xs.size(); i++) idx.add(i);
        idx.sort(Comparator.comparingInt(i -> xs.get(i).intValue()));

        BigInteger[] xArr = new BigInteger[k];
        BigInteger[] yArr = new BigInteger[k];
        for (int i = 0; i < k; i++) {
            int id = idx.get(i);
            xArr[i] = xs.get(id);
            yArr[i] = ys.get(id);
        }

        Rational P0 = Rational.zero();
        for (int i = 0; i < k; i++) {
            Rational numer = Rational.of(BigInteger.ONE);
            Rational denom = Rational.of(BigInteger.ONE);
            for (int j = 0; j < k; j++) {
                if (i == j) continue;
                numer = numer.multiply(Rational.of(xArr[j].negate()));
                denom = denom.multiply(Rational.of(xArr[i].subtract(xArr[j])));
            }
            Rational Li0 = numer.divide(denom);
            Rational term = Li0.multiply(Rational.of(yArr[i]));
            P0 = P0.add(term);
        }

        System.out.println(P0.toString());
    }
}