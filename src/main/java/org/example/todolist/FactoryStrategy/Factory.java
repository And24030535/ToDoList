package org.example.todolist.FactoryStrategy;

public class Factory {
    public static Strategy getStrategy(String tipo) {
        if (tipo.equalsIgnoreCase("PDF")) {
            return new PdfStrategy();
        } else if (tipo.equalsIgnoreCase("EXCEL")) {
            return new ExcelStrategy();
        }
        throw new IllegalArgumentException("Tipo de reporte no soportado");
    }
}
