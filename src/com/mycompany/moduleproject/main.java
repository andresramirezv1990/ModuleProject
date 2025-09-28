package com.mycompany.moduleproject;

import com.mycompany.moduleproject.models.Product;
import com.mycompany.moduleproject.models.Salesman;
import com.mycompany.moduleproject.utils.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.Map;

public class main {

    public static final String DATA_DIR = "data";
    public static final String SALES_FILES_DIR = DATA_DIR + File.separator + "sales_files";
    public static final String PRODUCTS_FILE = DATA_DIR + File.separator + "products.txt";
    public static final String SALESMEN_INFO_FILE = DATA_DIR + File.separator + "salesmen_info.txt";
    public static final String OUTPUT_DIR = "outputs";

    public static void main(String[] args) {
        try {
            System.out.println("Iniciando procesamiento de ventas...");

            Map<String, Product> products = FileUtils.loadProducts(PRODUCTS_FILE);
            System.out.println("Productos cargados: " + products.size());

            Map<String, Salesman> salesmen = FileUtils.loadSalesmenInfo(SALESMEN_INFO_FILE);
            System.out.println("Vendedores registrados: " + salesmen.size());

            File salesDir = new File(SALES_FILES_DIR);
            if (!salesDir.exists() || !salesDir.isDirectory()) {
                throw new IOException("No se encontró la carpeta de archivos de ventas: " + SALES_FILES_DIR);
            }

            SalesProcessor processor = new SalesProcessor(products, salesmen);
            processor.processSalesFolder(salesDir);

            File outDir = new File(OUTPUT_DIR);
            if (!outDir.exists()) outDir.mkdirs();

            String sellersReportPath = OUTPUT_DIR + File.separator + "sellers_report.csv";
            String productsReportPath = OUTPUT_DIR + File.separator + "products_by_quantity.csv";

            processor.writeSellersReport(sellersReportPath);
            processor.writeProductsReport(productsReportPath);

            System.out.println("Reportes generados con éxito:");
            System.out.println(" - Vendedores: " + sellersReportPath);
            System.out.println(" - Productos:  " + productsReportPath);

            if (!processor.getInconsistencies().isEmpty()) {
                System.out.println("Se detectaron inconsistencias durante el procesamiento:");
                processor.getInconsistencies().forEach(System.out::println);
            } else {
                System.out.println("No se detectaron inconsistencias.");
            }

            System.out.println("Fin del procesamiento.");
        } catch (Exception e) {
            System.err.println("Error al procesar las ventas: " + e.getMessage());
            e.printStackTrace();
        }
    }
}