package util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import dao.VentaDAO;
import dao.DetalleVentaDAO;
import ui.Venta;
import model.DetalleVenta;

import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.List;

public class ReporteVentasPDF {

    public static void generarReporte(String rutaArchivo) {
        try {
            Document doc = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(doc, new FileOutputStream(rutaArchivo));
            doc.open();

            // Encabezado
            Font tituloFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Paragraph titulo = new Paragraph("Reporte Completo de Ventas", tituloFont);
            titulo.setAlignment(Element.ALIGN_CENTER);
            doc.add(titulo);

            doc.add(new Paragraph(" "));
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            doc.add(new Paragraph("Generado el: " + sdf.format(new java.util.Date())));
            doc.add(new Paragraph(" "));

            List<Venta> ventas = VentaDAO.getAll();

            for (Venta venta : ventas) {
                // Datos de la venta
                Paragraph ventaHeader = new Paragraph(
                    String.format("Venta ID: %d | Cliente ID: %d | Fecha: %s | Total: $%.2f",
                            venta.getId(), venta.getCustomerId(), venta.getFecha(), venta.getTotal())
                );
                ventaHeader.setSpacingBefore(15);
                ventaHeader.setSpacingAfter(5);
                doc.add(ventaHeader);

                // Tabla de detalles
                PdfPTable tabla = new PdfPTable(4);
                tabla.setWidthPercentage(100);
                tabla.setWidths(new int[]{40, 20, 20, 20});

                tabla.addCell(celda("Producto", true));
                tabla.addCell(celda("Cantidad", true));
                tabla.addCell(celda("Precio", true));
                tabla.addCell(celda("Subtotal", true));

                List<DetalleVenta> detalles = DetalleVentaDAO.getBySaleId(venta.getId());
                for (DetalleVenta d : detalles) {
                    tabla.addCell(celda(d.getProductName(), false));
                    tabla.addCell(celda(String.valueOf(d.getQuantity()), false));
                    tabla.addCell(celda(String.format("$%.2f", d.getUnitPrice()), false));
                    tabla.addCell(celda(String.format("$%.2f", d.getLineTotal()), false));
                }

                doc.add(tabla);
            }

            doc.close();
            System.out.println("✅ Reporte PDF generado en: " + rutaArchivo);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static PdfPCell celda(String texto, boolean encabezado) {
        Font f = encabezado ?
                new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD) :
                new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL);
        PdfPCell cell = new PdfPCell(new Phrase(texto, f));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);
        return cell;
    }
}
