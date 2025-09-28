package com.mycompany.moduleproject.utils;

import com.mycompany.moduleproject.models.Product;
import com.mycompany.moduleproject.models.Salesman;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FileUtils {

    public static String salesmanKey(String docType, String docNumber) {
        return docType + "|" + docNumber;
    }

    public static Map<String, Product> loadProducts(String path) throws IOException {
        Map<String, Product> map = new HashMap<>();
        File f = new File(path);
        if (!f.exists()) return map;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(";");
                if (parts.length < 3) continue;
                String id = parts[0].trim();
                String name = parts[1].trim();
                double price = 0.0;
                try {
                    price = Double.parseDouble(parts[2].trim());
                } catch (NumberFormatException ignored) {}
                map.put(id, new Product(id, name, price));
            }
        }
        return map;
    }

    public static Map<String, Salesman> loadSalesmenInfo(String path) throws IOException {
        Map<String, Salesman> map = new HashMap<>();
        File f = new File(path);
        if (!f.exists()) return map;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(";");
                if (parts.length < 4) continue;
                String docType = parts[0].trim();
                String docNumber = parts[1].trim();
                String firstNames = parts[2].trim();
                String lastNames = parts[3].trim();
                map.put(salesmanKey(docType, docNumber), new Salesman(docType, docNumber, firstNames, lastNames));
            }
        }
        return map;
    }

    public static List<String> readAllLines(File f) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String l;
            while ((l = br.readLine()) != null) lines.add(l);
        }
        return lines;
    }
}