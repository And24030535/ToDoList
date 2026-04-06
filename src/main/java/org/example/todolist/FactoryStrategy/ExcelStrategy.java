package org.example.todolist.FactoryStrategy;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.todolist.models.Tarea;

import java.io.FileOutputStream;
import java.util.List;

public class ExcelStrategy implements Strategy{
    @Override
    public void exportar(List<Tarea> tareas, String ruta) throws Exception {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Tareas");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Nombre");
            header.createCell(1).setCellValue("Descripción");
            header.createCell(2).setCellValue("Estado");

            int i = 1;
            for (Tarea t : tareas) {
                Row row = sheet.createRow(i++);
                row.createCell(0).setCellValue(t.getNombre());
                row.createCell(1).setCellValue(t.getDescripcion());
                row.createCell(2).setCellValue(t.getStatus());
            }
            try (FileOutputStream out = new FileOutputStream(ruta)) {
                workbook.write(out);
            }
        }
    }
}
