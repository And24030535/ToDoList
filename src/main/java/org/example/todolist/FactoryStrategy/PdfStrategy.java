package org.example.todolist.FactoryStrategy;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import org.example.todolist.models.Tarea;

import com.itextpdf.layout.Document;
import java.util.List;

public class PdfStrategy implements Strategy{
    @Override
    public void exportar(List<Tarea> tareas, String ruta) throws Exception {
        PdfWriter writer = new PdfWriter(ruta);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        document.add(new Paragraph("REPORTE DE TAREAS (PDF)"));
        Table tabla = new Table(3);
        tabla.addCell("Nombre"); tabla.addCell("Descripción"); tabla.addCell("Estado");

        for (Tarea t : tareas) {
            tabla.addCell(t.getNombre());
            tabla.addCell(t.getDescripcion());
            tabla.addCell(t.getStatus());
        }
        document.add(tabla);
        document.close();
    }
}
