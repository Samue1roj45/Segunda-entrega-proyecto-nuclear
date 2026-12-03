package co.edu.humboldt.plataformacasos.evaluacion.reporte;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Excel con dos hojas: «evaluacion» (una fila por intento, con encabezados legibles, filtros, primera fila fija y
 * columnas ajustadas) y «resumen» (totales de la sesión). El orden de las columnas de «evaluacion» no cambia.
 */
public final class ReporteExcelPoi {

    private static final String[] COLUMNAS = {
            "ID participación", "ID resultado", "ID sesión", "Sesión",
            "ID estudiante", "Correo", "Estudiante",
            "Intento", "Estado", "Clasificación",
            "Nota del intento", "Puntos obtenidos", "Puntos totales", "Escala máxima",
            "Correctas", "Incorrectas", "Sin responder", "Inicio", "Fin",
            "Oficial", "Nota oficial"
    };
    /** Anchos en caracteres, uno por columna. */
    private static final int[] ANCHOS = {14, 12, 10, 34, 13, 32, 28, 9, 15, 15, 14, 14, 13, 13, 11, 12, 13, 18, 18, 9, 13};

    private ReporteExcelPoi() {
    }

    public static byte[] generar(List<FilaReporteEvaluacion> filas) {
        try (XSSFWorkbook libro = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Estilos e = new Estilos(libro);
            Sheet hoja = libro.createSheet("evaluacion");
            Row encabezado = hoja.createRow(0);
            encabezado.setHeightInPoints(30);
            for (int i = 0; i < COLUMNAS.length; i++) {
                Cell c = encabezado.createCell(i);
                c.setCellValue(COLUMNAS[i]);
                c.setCellStyle(e.encabezado);
                hoja.setColumnWidth(i, ANCHOS[i] * 256);
            }
            int filaIdx = 1;
            for (FilaReporteEvaluacion fila : filas) {
                Row row = hoja.createRow(filaIdx);
                XSSFCellStyle texto = filaIdx % 2 == 0 ? e.textoCebra : e.texto;
                XSSFCellStyle centro = filaIdx % 2 == 0 ? e.centroCebra : e.centro;
                XSSFCellStyle nota = filaIdx % 2 == 0 ? e.notaCebra : e.nota;
                filaIdx++;
                int c = 0;
                num(row, c++, fila.participacionId(), centro);
                num(row, c++, fila.resultadoId(), centro);
                num(row, c++, fila.practicaId(), centro);
                txt(row, c++, fila.practicaNombre(), texto);
                num(row, c++, fila.estudianteId(), centro);
                txt(row, c++, fila.estudianteCorreo(), texto);
                txt(row, c++, fila.estudianteNombre(), texto);
                num(row, c++, (long) fila.numeroIntento(), centro);
                txt(row, c++, EtiquetasReporte.estado(fila.estado().name()), centro);
                txt(row, c++, fila.clasificacion(), centro);
                dec(row, c++, fila.notaFinal() == null ? null : fila.notaFinal().doubleValue(), nota);
                num(row, c++, fila.pesoObtenido() == null ? null : fila.pesoObtenido().longValue(), centro);
                num(row, c++, fila.pesoTotal() == null ? null : fila.pesoTotal().longValue(), centro);
                num(row, c++, fila.escalaMaxima() == null ? null : fila.escalaMaxima().longValue(), centro);
                num(row, c++, fila.correctas() == null ? null : fila.correctas().longValue(), centro);
                num(row, c++, fila.incorrectas() == null ? null : fila.incorrectas().longValue(), centro);
                num(row, c++, fila.noRespondidas() == null ? null : fila.noRespondidas().longValue(), centro);
                txt(row, c++, fila.inicio() == null ? null : EtiquetasReporte.fecha(fila.inicio()), centro);
                txt(row, c++, fila.fin() == null ? null : EtiquetasReporte.fecha(fila.fin()), centro);
                txt(row, c++, fila.oficial() ? "SI" : "NO", fila.oficial() ? e.oficial : centro);
                dec(row, c++, fila.notaOficial() == null ? null : fila.notaOficial().doubleValue(), fila.oficial() ? e.notaOficial : nota);
            }
            hoja.createFreezePane(0, 1);
            if (!filas.isEmpty()) {
                hoja.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(0, filas.size(), 0, COLUMNAS.length - 1));
            }
            hoja.getPrintSetup().setLandscape(true);
            hoja.getPrintSetup().setFitWidth((short) 1);
            hoja.getPrintSetup().setFitHeight((short) 0);
            hoja.setFitToPage(true);
            resumen(libro, e, filas);
            libro.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo generar el Excel.", ex);
        }
    }

    private static void resumen(XSSFWorkbook libro, Estilos e, List<FilaReporteEvaluacion> filas) {
        Sheet hoja = libro.createSheet("resumen");
        hoja.setColumnWidth(0, 34 * 256);
        hoja.setColumnWidth(1, 16 * 256);
        Row t = hoja.createRow(0);
        t.setHeightInPoints(28);
        Cell titulo = t.createCell(0);
        titulo.setCellValue("Reporte de evaluación · SOMA");
        titulo.setCellStyle(e.titulo);
        hoja.createRow(1).createCell(0).setCellValue("Generado el " + EtiquetasReporte.FECHA_HORA.format(java.time.LocalDateTime.now()));
        var promedio = EtiquetasReporte.promedioOficial(filas);
        String[][] datos = {
                {"Estudiantes", String.valueOf(EtiquetasReporte.estudiantes(filas))},
                {"Intentos registrados", String.valueOf(filas.size())},
                {"Intentos finalizados", String.valueOf(EtiquetasReporte.contar(filas, "FINALIZADA"))},
                {"Intentos incompletos", String.valueOf(EtiquetasReporte.contar(filas, "INCOMPLETA"))},
                {"Ausencias", String.valueOf(EtiquetasReporte.contar(filas, "AUSENCIA"))},
                {"Promedio de la nota oficial", promedio == null ? "-" : promedio.toPlainString()},
        };
        int r = 3;
        for (String[] d : datos) {
            Row row = hoja.createRow(r++);
            Cell a = row.createCell(0);
            a.setCellValue(d[0]);
            a.setCellStyle(e.etiqueta);
            Cell b = row.createCell(1);
            b.setCellValue(d[1]);
            b.setCellStyle(e.valor);
        }
        hoja.createRow(r + 1).createCell(0).setCellValue("Las notas están en la escala del caso. Cada fila de la hoja «evaluacion» es un intento; la nota oficial es la que eligió el docente.");
    }

    private static void txt(Row row, int col, String valor, CellStyle estilo) {
        Cell c = row.createCell(col);
        if (valor == null) {
            c.setBlank();
        } else {
            c.setCellValue(valor);
        }
        c.setCellStyle(estilo);
    }

    private static void num(Row row, int col, Long valor, CellStyle estilo) {
        Cell c = row.createCell(col);
        if (valor == null) {
            c.setBlank();
        } else {
            c.setCellValue(valor);
        }
        c.setCellStyle(estilo);
    }

    private static void dec(Row row, int col, Double valor, CellStyle estilo) {
        Cell c = row.createCell(col);
        if (valor == null) {
            c.setBlank();
        } else {
            c.setCellValue(valor);
        }
        c.setCellStyle(estilo);
    }

    /** Estilos del libro (un libro solo admite ~64 000, así que se crean una vez). */
    private static final class Estilos {
        final XSSFCellStyle encabezado, texto, textoCebra, centro, centroCebra, nota, notaCebra, oficial, notaOficial, titulo, etiqueta, valor;

        Estilos(XSSFWorkbook libro) {
            XSSFColor morado = color(0x3B, 0x2A, 0x63);
            XSSFColor cebra = color(0xFA, 0xF8, 0xFD);
            XSSFColor verde = color(0xE8, 0xF5, 0xEC);
            encabezado = base(libro, morado, true, Color.BLANCO, HorizontalAlignment.CENTER);
            texto = base(libro, null, false, Color.TEXTO, HorizontalAlignment.LEFT);
            textoCebra = base(libro, cebra, false, Color.TEXTO, HorizontalAlignment.LEFT);
            centro = base(libro, null, false, Color.TEXTO, HorizontalAlignment.CENTER);
            centroCebra = base(libro, cebra, false, Color.TEXTO, HorizontalAlignment.CENTER);
            nota = base(libro, null, false, Color.TEXTO, HorizontalAlignment.CENTER);
            notaCebra = base(libro, cebra, false, Color.TEXTO, HorizontalAlignment.CENTER);
            oficial = base(libro, verde, true, Color.VERDE, HorizontalAlignment.CENTER);
            notaOficial = base(libro, verde, true, Color.VERDE, HorizontalAlignment.CENTER);
            var formato = libro.createDataFormat().getFormat("0.00");
            nota.setDataFormat(formato);
            notaCebra.setDataFormat(formato);
            notaOficial.setDataFormat(formato);
            titulo = libro.createCellStyle();
            XSSFFont ft = libro.createFont();
            ft.setBold(true);
            ft.setFontHeightInPoints((short) 16);
            ft.setColor(morado);
            titulo.setFont(ft);
            etiqueta = base(libro, color(0xF3, 0xEF, 0xFA), true, Color.TEXTO, HorizontalAlignment.LEFT);
            valor = base(libro, null, true, Color.TEXTO, HorizontalAlignment.CENTER);
        }

        private enum Color { BLANCO, TEXTO, VERDE }

        private static XSSFColor color(int r, int g, int b) {
            return new XSSFColor(new byte[] {(byte) r, (byte) g, (byte) b}, null);
        }

        private static XSSFCellStyle base(XSSFWorkbook libro, XSSFColor fondo, boolean negrita, Color tinta, HorizontalAlignment h) {
            XSSFCellStyle s = libro.createCellStyle();
            XSSFFont f = libro.createFont();
            f.setBold(negrita);
            f.setFontHeightInPoints((short) 10);
            f.setColor(switch (tinta) {
                case BLANCO -> color(0xFF, 0xFF, 0xFF);
                case VERDE -> color(0x1E, 0x7B, 0x4B);
                case TEXTO -> color(0x2B, 0x22, 0x3F);
            });
            s.setFont(f);
            if (fondo != null) {
                s.setFillForegroundColor(fondo);
                s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            }
            s.setAlignment(h);
            s.setVerticalAlignment(VerticalAlignment.CENTER);
            s.setBorderBottom(BorderStyle.THIN);
            s.setBottomBorderColor(color(0xE4, 0xDD, 0xF3));
            return s;
        }
    }
}
