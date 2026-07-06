package com.manoj.ars.util;

import java.io.FileOutputStream;

import org.springframework.stereotype.Component;

import com.itextpdf.text.Document;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.manoj.ars.entity.Reservation;

@Component
public class PdfGenerator {
    public void generatePdf(Reservation reservation, String filePath){
        Document document = new Document();

        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();
            document.add(generateTable(reservation));
            document.close();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
    public PdfPTable generateTable(Reservation reservation){
        PdfPTable table = new PdfPTable(2);
        PdfPCell cell ;
        cell= new PdfPCell(new Phrase("AIRLINE RESERVATION TICKET INVOICE"));
        cell.setColspan(2);
        table.addCell(cell);
        table.addCell("Ticket Id");
        table.addCell(String.valueOf(reservation.getReservationId()));
        table.addCell("Reservation Date");
        table.addCell(String.valueOf(String.valueOf(reservation.getReservationDate())));

        cell= new PdfPCell(new Phrase("**********Flight Details*************"));
        cell.setColspan(2);
        table.addCell(cell);
        table.addCell("Flight Code");
        table.addCell(reservation.getFlight().getFlightCode());
        table.addCell("Source City");
        table.addCell(reservation.getFlight().getSource());
        table.addCell("Destination City");
        table.addCell(reservation.getFlight().getDestination());
        table.addCell("Departure Time");
        table.addCell(reservation.getFlight().getDepartureDateTime().toString());
        table.addCell("Arrival Time");
        table.addCell(reservation.getFlight().getArrivalDateTime().toString());
        cell= new PdfPCell(new Phrase("******Payment Details**********"));
        cell.setColspan(2);
        table.addCell(cell);
        table.addCell("Payment Id");
        table.addCell(String.valueOf(reservation.getPayment().getPaymentId()));
        table.addCell("Paid Amount");
        table.addCell(String.valueOf(reservation.getPayment().getAmount()));
        table.addCell("Paid Method");
        table.addCell(reservation.getPayment().getInfo());

        cell= new PdfPCell(new Phrase("********Passenger Details*********"));
        cell.setColspan(2);
        table.addCell(cell);
        table.addCell("Passenger Name");
        table.addCell(reservation.getPassenger().getName());
        table.addCell("Passport Number");
        table.addCell(String.valueOf(reservation.getPassenger().getPassportNumber()));

        cell= new PdfPCell(new Phrase("----Address details---"));
        cell.setColspan(2);
        table.addCell(cell);
        table.addCell("Address Area");
        table.addCell(reservation.getPassenger().getAddress().getArea());
        table.addCell("Address State");
        table.addCell(reservation.getPassenger().getAddress().getState());

        return table;
    }
}