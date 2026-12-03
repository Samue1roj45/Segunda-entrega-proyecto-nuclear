package co.edu.humboldt.plataformacasos.evaluacion.reporte;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;

/**
 * PDF con OpenPDF 2.0.3 (MPL-2.0 / LGPL-2.1+). Hoja horizontal con encabezado de marca, resumen en tarjetas y una
 * tabla legible (estudiante con su correo, estado con color y nota oficial resaltada). Sin glifos fuera de WinAnsi.
 */
public final class ReportePdfOpenPdf {

    // Paleta de la interfaz web (styles.css): lavandas, morado de acento y tinta.
    private static final Color MORADO = new Color(0x5A, 0x3F, 0xB0);
    private static final Color MORADO_OSCURO = new Color(0x2B, 0x21, 0x50);
    private static final Color LAVANDA = new Color(0xE6, 0xDE, 0xFB);
    private static final Color FONDO = new Color(0xF4, 0xF0, 0xFE);
    private static final Color TARJETA = Color.WHITE;
    private static final Color BORDE = new Color(0xD6, 0xCB, 0xF5);
    private static final Color CEBRA = new Color(0xF8, 0xF5, 0xFF);
    private static final Color OFICIAL = new Color(0xE9, 0xF5, 0xEF);
    private static final Color LINEA = new Color(0xE6, 0xE0, 0xF5);
    private static final Color TEXTO = new Color(0x3A, 0x31, 0x50);
    private static final Color GRIS = new Color(0x6E, 0x65, 0x85);
    private static final Color VERDE = new Color(0x3F, 0x8F, 0x6B);
    private static final Color AMBAR = new Color(0xA8, 0x6B, 0x00);
    private static final Color ROJO = new Color(0xB5, 0x52, 0x3B);

    private ReportePdfOpenPdf() {
    }

    public static byte[] generar(List<FilaReporteEvaluacion> filas) {
        return generar(filas, null);
    }

    /** @param caso nombre del caso del reporte (se muestra en el encabezado); null si no aplica. */
    public static byte[] generar(List<FilaReporteEvaluacion> filas, String caso) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 36, 36, 32, 44);
        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            writer.setCompressionLevel(0);
            writer.setPageEvent(new PiePagina());
            document.open();
            document.add(encabezado(caso));
            document.add(espacio(10));
            if (filas.isEmpty()) {
                document.add(new Paragraph("Sin registros visibles para el actor autenticado.", fuente(10, false, GRIS)));
            } else {
                document.add(contexto(filas));
                document.add(espacio(8));
                document.add(resumen(filas));
                document.add(espacio(12));
                document.add(tabla(filas));
                document.add(espacio(8));
                document.add(new Paragraph("Cada fila es un intento y los intentos no se combinan. La nota oficial es la que eligió el docente; "
                        + "las notas están en la escala del caso.", fuente(8, false, GRIS)));
            }
            document.close();
        } catch (DocumentException ex) {
            throw new IllegalStateException("No se pudo generar el PDF.", ex);
        }
        return out.toByteArray();
    }

    // ------------------------------------------------------------------ bloques

    private static PdfPTable encabezado(String caso) throws DocumentException {
        PdfPTable t = new PdfPTable(new float[] {0.55f, 3.2f, 1.4f});
        t.setWidthPercentage(100);
        PdfPCell logo = new PdfPCell();
        try (var in = ReportePdfOpenPdf.class.getResourceAsStream("/reporte/logo-soma.png")) {
            if (in != null) {
                com.lowagie.text.Image img = com.lowagie.text.Image.getInstance(in.readAllBytes());
                img.scaleToFit(52, 52);
                logo = new PdfPCell(img, false);
            }
        } catch (java.io.IOException e) {
            logo = new PdfPCell(new Phrase(""));
        }
        logo.setBackgroundColor(TARJETA);
        logo.setBorder(Rectangle.NO_BORDER);
        logo.setVerticalAlignment(Element.ALIGN_MIDDLE);
        logo.setHorizontalAlignment(Element.ALIGN_CENTER);
        logo.setPadding(10);
        t.addCell(logo);
        PdfPCell c = new PdfPCell();
        Paragraph marca = new Paragraph("SOMA", serif(26, MORADO_OSCURO));
        marca.setLeading(26);
        c.addElement(marca);
        Paragraph lema = new Paragraph("SIMULACIONES PARA EL APRENDIZAJE EN PSICOLOGÍA SOCIAL", fuente(6.5f, false, GRIS));
        lema.setLeading(10);
        c.addElement(lema);
        Paragraph titulo = new Paragraph("Reporte de evaluación" + (caso == null || caso.isBlank() ? "" : " · " + caso), serif(15, MORADO));
        titulo.setLeading(20);
        c.addElement(titulo);
        c.setBackgroundColor(TARJETA);
        c.setBorder(Rectangle.NO_BORDER);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPaddingTop(8);
        c.setPaddingBottom(10);
        t.addCell(c);
        Phrase der = new Phrase();
        der.add(new com.lowagie.text.Chunk("Generado el\n", fuente(8, false, GRIS)));
        der.add(new com.lowagie.text.Chunk(EtiquetasReporte.FECHA_HORA.format(LocalDateTime.now()), fuente(10, true, TEXTO)));
        PdfPCell b = new PdfPCell(der);
        b.setBackgroundColor(TARJETA);
        b.setBorder(Rectangle.NO_BORDER);
        b.setHorizontalAlignment(Element.ALIGN_RIGHT);
        b.setVerticalAlignment(Element.ALIGN_MIDDLE);
        b.setPaddingRight(16);
        t.addCell(b);
        PdfPTable marco = new PdfPTable(1);
        marco.setWidthPercentage(100);
        PdfPCell m = new PdfPCell(t);
        m.setBorderColor(BORDE);
        m.setBorderWidth(1);
        m.setBackgroundColor(TARJETA);
        m.setPadding(2);
        marco.addCell(m);
        PdfPCell barra = new PdfPCell(new Phrase(" ", fuente(1, false, MORADO)));
        barra.setFixedHeight(4);
        barra.setBackgroundColor(MORADO);
        barra.setBorder(Rectangle.NO_BORDER);
        marco.addCell(barra);
        return marco;
    }

    private static Paragraph contexto(List<FilaReporteEvaluacion> filas) {
        Set<String> sesiones = new LinkedHashSet<>();
        for (FilaReporteEvaluacion f : filas) {
            sesiones.add(texto(f.practicaNombre(), f.practicaId()));
        }
        Paragraph p = new Paragraph();
        p.add(new com.lowagie.text.Chunk(sesiones.size() == 1 ? "Sesión: " : "Sesiones: ", fuente(10, true, TEXTO)));
        p.add(new com.lowagie.text.Chunk(String.join(" · ", sesiones), fuente(10, false, TEXTO)));
        return p;
    }

    private static PdfPTable resumen(List<FilaReporteEvaluacion> filas) {
        var promedio = EtiquetasReporte.promedioOficial(filas);
        String[][] tarjetas = {
                {String.valueOf(EtiquetasReporte.estudiantes(filas)), "Estudiantes"},
                {String.valueOf(EtiquetasReporte.contar(filas, "FINALIZADA")), "Intentos finalizados"},
                {String.valueOf(EtiquetasReporte.contar(filas, "INCOMPLETA")), "Incompletos"},
                {String.valueOf(EtiquetasReporte.contar(filas, "AUSENCIA")), "Ausencias"},
                {promedio == null ? "-" : promedio.toPlainString(), "Promedio nota oficial"},
        };
        PdfPTable t = new PdfPTable(tarjetas.length);
        t.setWidthPercentage(100);
        for (String[] tarjeta : tarjetas) {
            Phrase f = new Phrase();
            f.add(new com.lowagie.text.Chunk(tarjeta[0] + "\n", serif(22, MORADO)));
            f.add(new com.lowagie.text.Chunk(tarjeta[1], fuente(8.5f, false, GRIS)));
            PdfPCell c = new PdfPCell(f);
            c.setBackgroundColor(TARJETA);
            c.setBorderColor(FONDO);
            c.setBorderWidth(4);
            c.setHorizontalAlignment(Element.ALIGN_CENTER);
            c.setPaddingTop(8);
            c.setPaddingBottom(9);
            t.addCell(c);
        }
        return t;
    }

    private static PdfPTable tabla(List<FilaReporteEvaluacion> filas) throws DocumentException {
        boolean variasSesiones = filas.stream().map(FilaReporteEvaluacion::practicaId).distinct().count() > 1;
        String[] titulos = variasSesiones
                ? new String[] {"Sesión", "Estudiante", "Intento", "Estado", "Nota del intento", "Nota oficial", "Correctas", "Incorrectas", "Sin responder", "Puntos"}
                : new String[] {"Estudiante", "Intento", "Estado", "Nota del intento", "Nota oficial", "Correctas", "Incorrectas", "Sin responder", "Puntos"};
        float[] anchos = variasSesiones
                ? new float[] {2.6f, 3.6f, 0.9f, 1.5f, 1.2f, 1.2f, 1.1f, 1.2f, 1.2f, 1.1f}
                : new float[] {4.4f, 0.9f, 1.6f, 1.3f, 1.3f, 1.1f, 1.2f, 1.2f, 1.2f};
        PdfPTable t = new PdfPTable(anchos);
        t.setWidthPercentage(100);
        t.setHeaderRows(1);
        t.setSplitLate(false);
        for (int i = 0; i < titulos.length; i++) {
            boolean izq = titulos[i].equals("Estudiante") || titulos[i].equals("Sesión");
            PdfPCell c = new PdfPCell(new Phrase(titulos[i], fuente(8.5f, true, Color.WHITE)));
            c.setBackgroundColor(MORADO_OSCURO);
            c.setBorder(Rectangle.NO_BORDER);
            c.setHorizontalAlignment(izq ? Element.ALIGN_LEFT : Element.ALIGN_CENTER);
            c.setVerticalAlignment(Element.ALIGN_MIDDLE);
            c.setPadding(7);
            t.addCell(c);
        }
        int n = 0;
        for (FilaReporteEvaluacion f : filas) {
            Color fondo = f.oficial() ? OFICIAL : (n++ % 2 == 0 ? Color.WHITE : CEBRA);
            if (variasSesiones) {
                t.addCell(celda(new Phrase(texto(f.practicaNombre(), f.practicaId()), fuente(8.5f, false, TEXTO)), fondo, Element.ALIGN_LEFT));
            }
            Phrase est = new Phrase();
            est.add(new com.lowagie.text.Chunk(nombre(f) + "\n", fuente(9, true, TEXTO)));
            est.add(new com.lowagie.text.Chunk(texto(f.estudianteCorreo(), f.estudianteId()), fuente(7.5f, false, GRIS)));
            t.addCell(celda(est, fondo, Element.ALIGN_LEFT));
            t.addCell(celda(new Phrase(String.valueOf(f.numeroIntento()), fuente(9, false, TEXTO)), fondo, Element.ALIGN_CENTER));
            t.addCell(celda(new Phrase(EtiquetasReporte.estado(f.clasificacion()), fuente(9, true, colorEstado(f.clasificacion()))), fondo, Element.ALIGN_CENTER));
            t.addCell(celda(new Phrase(EtiquetasReporte.nota(f.notaFinal()), fuente(9, false, TEXTO)), fondo, Element.ALIGN_CENTER));
            Phrase oficial = new Phrase(EtiquetasReporte.nota(f.notaOficial()), fuente(9, true, f.notaOficial() == null ? GRIS : TEXTO));
            if (f.oficial()) {
                oficial.add(new com.lowagie.text.Chunk("\nOficial", fuente(7.5f, true, VERDE)));
            }
            t.addCell(celda(oficial, fondo, Element.ALIGN_CENTER));
            t.addCell(celda(new Phrase(entero(f.correctas()), fuente(9, false, TEXTO)), fondo, Element.ALIGN_CENTER));
            t.addCell(celda(new Phrase(entero(f.incorrectas()), fuente(9, false, TEXTO)), fondo, Element.ALIGN_CENTER));
            t.addCell(celda(new Phrase(entero(f.noRespondidas()), fuente(9, false, TEXTO)), fondo, Element.ALIGN_CENTER));
            t.addCell(celda(new Phrase(entero(f.pesoObtenido()) + " / " + entero(f.pesoTotal()), fuente(9, false, TEXTO)), fondo, Element.ALIGN_CENTER));
        }
        return t;
    }

    // ------------------------------------------------------------------ utilidades

    private static PdfPCell celda(Phrase contenido, Color fondo, int alineacion) {
        PdfPCell c = new PdfPCell(contenido);
        c.setBackgroundColor(fondo);
        c.setBorder(Rectangle.BOTTOM);
        c.setBorderColor(LINEA);
        c.setBorderWidth(0.7f);
        c.setHorizontalAlignment(alineacion);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPadding(6);
        return c;
    }

    private static Color colorEstado(String clasificacion) {
        if ("FINALIZADA".equals(clasificacion)) {
            return VERDE;
        }
        if ("INCOMPLETA".equals(clasificacion)) {
            return AMBAR;
        }
        return "AUSENCIA".equals(clasificacion) ? ROJO : GRIS;
    }

    private static String nombre(FilaReporteEvaluacion f) {
        return f.estudianteNombre() != null && !f.estudianteNombre().isBlank() ? f.estudianteNombre() : "Estudiante " + f.estudianteId();
    }

    private static Font fuente(float tam, boolean negrita, Color color) {
        return FontFactory.getFont(negrita ? FontFactory.HELVETICA_BOLD : FontFactory.HELVETICA, tam, Font.NORMAL, color);
    }

    private static Font serif(float tam, Color color) {
        return FontFactory.getFont(FontFactory.TIMES_ROMAN, tam, Font.NORMAL, color);
    }

    private static Paragraph espacio(float alto) {
        Paragraph p = new Paragraph(" ", fuente(alto, false, Color.WHITE));
        p.setLeading(alto);
        return p;
    }

    private static String texto(String preferido, Long id) {
        if (preferido != null && !preferido.isBlank()) {
            return preferido;
        }
        return id == null ? "-" : String.valueOf(id);
    }

    private static String entero(Integer valor) {
        return valor == null ? "-" : String.valueOf(valor);
    }

    /** Pie con el nombre del reporte y «Página N» en todas las hojas. */
    private static final class PiePagina extends PdfPageEventHelper {
        private BaseFont base;

        @Override
        public void onStartPage(PdfWriter writer, Document document) {
            PdfContentByte fondo = writer.getDirectContentUnder();
            fondo.saveState();
            fondo.setColorFill(FONDO);
            fondo.rectangle(0, 0, document.getPageSize().getWidth(), document.getPageSize().getHeight());
            fondo.fill();
            fondo.restoreState();
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            try {
                if (base == null) {
                    base = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, false);
                }
            } catch (Exception e) {
                return;
            }
            PdfContentByte cb = writer.getDirectContent();
            float y = document.bottom() - 22;
            cb.setColorStroke(BORDE);
            cb.setLineWidth(0.7f);
            cb.moveTo(document.left(), y + 12);
            cb.lineTo(document.right(), y + 12);
            cb.stroke();
            cb.beginText();
            cb.setFontAndSize(base, 8);
            cb.setColorFill(GRIS);
            cb.setTextMatrix(document.left(), y);
            cb.showText("SOMA · Simulaciones para el aprendizaje en Psicología Social · Reporte de evaluación");
            cb.endText();
            String pagina = "Página " + writer.getPageNumber();
            cb.beginText();
            cb.setFontAndSize(base, 8);
            cb.setColorFill(GRIS);
            cb.setTextMatrix(document.right() - base.getWidthPoint(pagina, 8), y);
            cb.showText(pagina);
            cb.endText();
        }
    }
}
