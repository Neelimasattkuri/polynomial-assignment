package com.hashira;

import com.google.gson.*;
import java.io.*;
import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;

public class PolynomialFromRoots {
    public static void main(String[] args) throws Exception {
        String inputFile = args.length > 0 ? args[0] : "input.json";
        String content = new String(Files.readAllBytes(Paths.get(inputFile)));
        JsonObject root = JsonParser.parseString(content).getAsJsonObject();

        JsonObject keys = root.getAsJsonObject("keys");
        int n = keys.get("n").getAsInt();
        int k = keys.get("k").getAsInt();

        List<Map.Entry<String, JsonElement>> entries = new ArrayList<>(root.entrySet());
        List<Map.Entry<String, JsonElement>> filtered = new ArrayList<>();
        for (Map.Entry<String, JsonElement> e : entries) {
            if (!e.getKey().equals("keys")) filtered.add(e);
        }

        filtered.sort((a, b) -> {
            try {
                Integer ai = Integer.parseInt(a.getKey());
                Integer bi = Integer.parseInt(b.getKey());
                return ai.compareTo(bi);
            } catch (NumberFormatException ex) {
                return a.getKey().compareTo(b.getKey());
            }
        });

        if (filtered.size() < k) {
            System.err.println("Error: found " + filtered.size() + " roots but need k = " + k);
            System.exit(1);
        }

        List<BigInteger> roots = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            JsonObject obj = filtered.get(i).getValue().getAsJsonObject();
            int base = Integer.parseInt(obj.get("base").getAsString());
            String value = obj.get("value").getAsString().toLowerCase();
            BigInteger r = new BigInteger(value, base);
            roots.add(r);
        }

        List<BigInteger> coeff = new ArrayList<>();
        coeff.add(BigInteger.ONE);

        for (BigInteger r : roots) {
            List<BigInteger> next = new ArrayList<>(Collections.nCopies(coeff.size() + 1, BigInteger.ZERO));
            for (int i = 0; i < coeff.size(); i++) {
                next.set(i + 1, next.get(i + 1).add(coeff.get(i)));
                next.set(i, next.get(i).subtract(coeff.get(i).multiply(r)));
            }
            coeff = next;
        }

        System.out.println("Used k = " + k + " roots (decimal):");
        for (int i = 0; i < roots.size(); i++) {
            System.out.println(" root " + (i + 1) + " = " + roots.get(i));
        }

        System.out.println("\nPolynomial coefficients a0 (constant) -> a" + (coeff.size() - 1) + ":");
        for (int i = 0; i < coeff.size(); i++) {
            System.out.println("a" + i + " = " + coeff.get(i));
        }

        System.out.println("\nConstant term (a0) = " + coeff.get(0));
    }
}
