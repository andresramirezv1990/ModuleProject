package com.mycompany.moduleproject.models;

public class Salesman {
    private final String docType;
    private final String docNumber;
    private final String firstNames;
    private final String lastNames;

    public Salesman(String docType, String docNumber, String firstNames, String lastNames) {
        this.docType = docType;
        this.docNumber = docNumber;
        this.firstNames = firstNames;
        this.lastNames = lastNames;
    }

    public String getDocType() { return docType; }
    public String getDocNumber() { return docNumber; }
    public String getFirstNames() { return firstNames; }
    public String getLastNames() { return lastNames; }
}