package com.mycompany.moduleproject;

import com.mycompany.moduleproject.models.Product;
import com.mycompany.moduleproject.models.Salesman;
import com.mycompany.moduleproject.utils.FileUtils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class SalesProcessor {

    private final Map<String, Product> products;
    private final Map<String, Salesman> salesmen;

    private final Map<String, Double> incomeBySalesman = new HashMap<>();
    private final Map<String, Long> qtyByProduct = new HashMap<>();

    private final List<String> inconsistencies = new ArrayList<>();

    public SalesProcessor(Map<String, Product> products, Map<String, Salesman> salesmen) {
        this.products = products;
        this.salesmen = salesmen;
    }

    public void processSalesFolder(File folder) {
        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".txt"));
        if (files == null) return;
        for (File f : files) {
            try {
                processSalesFile(f);
            } catch (Exception e) {
                inconsistencies.add("Error procesando archivo " + f.getName() + ": " + e.getMessage());
            }
        }
    }

    public void processSalesFile(File file) throws IOException {
        List<String> lines = FileUtils.readAllLines(file);
        if (lines.isEmpty()) {
            inconsistencies.add("Archivo vacío: " + file.getName());
            return;
        }

        String header = lines.get(0).trim();
        if (header.isEmpty()) {
            inconsistencies.add("Cabecera vacía en archivo: " + file.getName());
            return;
        }
        String[] headerParts = header.split(";");
        if (headerParts.length < 2) {
            inconsistencies.add("Cabecera con formato inválido en " + file.getName() + " -> " + header);
            return;
        }
        String docType = headerParts[0].trim();
        String docNumber = headerParts[1].trim();
        String salesmanKey = FileUtils.salesmanKey(docType, docNumber);

        Salesman salesman = salesmen.get(salesmanKey);
        if (salesman == null) {
            salesman = new Salesman(docType, docNumber, "UNKNOWN", "UNKNOWN");
            salesmen.put(salesmanKey, salesman);
            inconsistencies.add("Vendedor no encontrado en salesmen_info: " + docType + "|" + docNumber);
        }

        incomeBySalesman.putIfAbsent(salesmanKey, 0.0);

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split(";");
            if (parts.length < 2) {
                inconsistencies.add("Línea malformada en " + file.getName() + " (línea " + (i+1) + "): " + line);
                continue;
            }
            String productId = parts[0].trim();
            long qty;
            try {
                qty = Long.parseLong(parts[1].trim());
                if (qty < 0) {
                    inconsistencies.add("Cantidad negativa en " + file.getName() + " (línea " + (i+1) + "): " + line);
                    continue;
                }
            } catch (NumberFormatException e) {
                inconsistencies.add("Cantidad inválida en " + file.getName() + " (línea " + (i+1) + "): " + line);
                continue;
            }

            Product prod = products.get(productId);
            if (prod == null) {
                inconsistencies.add("ID de producto desconocido en " + file.getName() + " (línea " + (i+1) + "): " + productId);
                continue;
            }

            qtyByProduct.merge(productId, qty, Long::sum);
            double saleValue = qty * prod.getPricePerUnit();
            incomeBySalesman.merge(salesmanKey, saleValue, Double::sum);
        }
    }

    public void writeSellersReport(String path) throws IOException {
        List<Map.Entry<String, Double>> list = new ArrayList<>(incomeBySalesman.entrySet());
        list.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        try (FileWriter fw = new FileWriter(path, false)) {
            for (Map.Entry<String, Double> e : list) {
                Salesman s = salesmen.get(e.getKey());
                fw.write(String.format(Locale.US, "%.2f;%s;%s;%s;%s%n",
                        e.getValue(),
                        s.getDocType(),
                        s.getDocNumber(),
                        s.getFirstNames(),
                        s.getLastNames()));
            }
        }
    }

    public void writeProductsReport(String path) throws IOException {
        List<Map.Entry<String, Long>> list = new ArrayList<>(qtyByProduct.entrySet());
        list.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));

        try (FileWriter fw = new FileWriter(path, false)) {
            for (Map.Entry<String, Long> e : list) {
                Product p = products.get(e.getKey());
                fw.write(String.format(Locale.US, "%s;%.2f;%d%n",
                        p.getName(),
                        p.getPricePerUnit(),
                        e.getValue()));
            }
        }
    }

    public List<String> getInconsistencies() {
        return inconsistencies;
    }
}