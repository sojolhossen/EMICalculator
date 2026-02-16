package com.axnovaxx.emicalculator.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import androidx.core.content.FileProvider;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.io.font.constants.StandardFonts;
import com.axnovaxx.emicalculator.model.AmortizationSchedule;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PdfGenerator {
    
    private Context context;
    private String currencySymbol = "৳";
    
    public PdfGenerator(Context context) {
        this.context = context;
    }
    
    public void generateEmiPdf(double principal, double interestRate, int months, 
                             double monthlyEmi, double totalInterest, double totalPayment,
                             AmortizationSchedule amortizationSchedule, String currencySymbol) {
        
        this.currencySymbol = currencySymbol != null ? currencySymbol : "৳";
        
        try {
            // Create PDF file
            String fileName = "EMI_Calculation_" + System.currentTimeMillis() + ".pdf";
            File pdfFile = new File(context.getExternalFilesDir(null), fileName);
            
            PdfWriter writer = new PdfWriter(new FileOutputStream(pdfFile));
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);
            
            // Set font
            PdfFont font = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            
            // Add header
            addHeader(document, font);
            
            // Add loan details
            addLoanDetails(document, font, principal, interestRate, months, monthlyEmi, totalInterest, totalPayment);
            
            // Add amortization schedule
            addAmortizationSchedule(document, font, amortizationSchedule);
            
            // Add footer
            addFooter(document, font);
            
            document.close();
            
            // Share PDF
            sharePdf(pdfFile);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void addHeader(Document document, PdfFont font) {
        Paragraph header = new Paragraph("FINWISE PRO - EMI CALCULATION REPORT")
                .setFont(font)
                .setFontSize(18)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        
        document.add(header);
        
        Paragraph date = new Paragraph("Generated on: " + new SimpleDateFormat("dd MMMM yyyy, hh:mm a", Locale.getDefault()).format(new Date()))
                .setFont(font)
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(30);
        
        document.add(date);
    }
    
    private void addLoanDetails(Document document, PdfFont font, double principal, double interestRate, 
                             int months, double monthlyEmi, double totalInterest, double totalPayment) {
        
        Paragraph title = new Paragraph("LOAN DETAILS")
                .setFont(font)
                .setFontSize(14)
                .setBold()
                .setMarginBottom(10);
        
        document.add(title);
        
        // Create details table
        Table table = new Table(UnitValue.createPercentArray(new float[]{50, 50}))
                .setMarginBottom(20);
        
        addTableRow(table, font, "Principal Amount:", currencySymbol + " " + String.format("%.2f", principal));
        addTableRow(table, font, "Interest Rate:", interestRate + "% per annum");
        addTableRow(table, font, "Loan Tenure:", months + " months");
        addTableRow(table, font, "Monthly EMI:", currencySymbol + " " + String.format("%.2f", monthlyEmi));
        addTableRow(table, font, "Total Interest:", currencySymbol + " " + String.format("%.2f", totalInterest));
        addTableRow(table, font, "Total Payment:", currencySymbol + " " + String.format("%.2f", totalPayment));
        
        document.add(table);
    }
    
    private void addAmortizationSchedule(Document document, PdfFont font, AmortizationSchedule schedule) {
        if (schedule == null) return;
        
        Paragraph title = new Paragraph("AMORTIZATION SCHEDULE (FIRST 12 MONTHS)")
                .setFont(font)
                .setFontSize(14)
                .setBold()
                .setMarginTop(20)
                .setMarginBottom(10);
        
        document.add(title);
        
        // Create amortization table
        Table table = new Table(UnitValue.createPercentArray(new float[]{15, 20, 20, 20, 25}))
                .setMarginBottom(20);
        
        // Add headers
        addTableHeader(table, font, "Month");
        addTableHeader(table, font, "EMI");
        addTableHeader(table, font, "Principal");
        addTableHeader(table, font, "Interest");
        addTableHeader(table, font, "Balance");
        
        // Add data (first 12 months only)
        int monthsToShow = Math.min(12, schedule.getSchedule().size());
        for (int i = 0; i < monthsToShow; i++) {
            AmortizationSchedule.AmortizationItem item = schedule.getSchedule().get(i);
            
            table.addCell(new Cell().add(new Paragraph(String.valueOf(item.getMonth()))
                    .setFont(font).setFontSize(10)));
            table.addCell(new Cell().add(new Paragraph(currencySymbol + " " + item.getFormattedEmiPayment())
                    .setFont(font).setFontSize(10)));
            table.addCell(new Cell().add(new Paragraph(currencySymbol + " " + item.getFormattedPrincipalPayment())
                    .setFont(font).setFontSize(10)));
            table.addCell(new Cell().add(new Paragraph(currencySymbol + " " + item.getFormattedInterestPayment())
                    .setFont(font).setFontSize(10)));
            table.addCell(new Cell().add(new Paragraph(currencySymbol + " " + item.getFormattedRemainingPrincipal())
                    .setFont(font).setFontSize(10)));
        }
        
        document.add(table);
        
        // Add note for longer schedules
        if (schedule.getSchedule().size() > 12) {
            Paragraph note = new Paragraph("Note: Showing first 12 months only. Complete schedule available in app.")
                    .setFont(font)
                    .setFontSize(9)
                    .setItalic()
                    .setMarginTop(10);
            
            document.add(note);
        }
    }
    
    private void addFooter(Document document, PdfFont font) {
        Paragraph footer = new Paragraph("Generated by FinWise Pro EMI Calculator\n" +
                "For accurate financial planning, consult with your bank or financial advisor.")
                .setFont(font)
                .setFontSize(9)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(30);
        
        document.add(footer);
    }
    
    private void addTableRow(Table table, PdfFont font, String label, String value) {
        table.addCell(new Cell().add(new Paragraph(label)
                .setFont(font).setFontSize(11).setBold()));
        table.addCell(new Cell().add(new Paragraph(value)
                .setFont(font).setFontSize(11)));
    }
    
    private void addTableHeader(Table table, PdfFont font, String text) {
        table.addCell(new Cell().add(new Paragraph(text)
                .setFont(font).setFontSize(10).setBold())
                .setBackgroundColor(new com.itextpdf.kernel.colors.DeviceRgb(200, 200, 200)));
    }
    
    private void sharePdf(File pdfFile) {
        try {
            Uri uri = FileProvider.getUriForFile(context, 
                    context.getApplicationContext().getPackageName() + ".fileprovider", pdfFile);
            
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "EMI Calculation Report");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Find attached EMI calculation report from FinWise Pro");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            
            context.startActivity(Intent.createChooser(shareIntent, "Share EMI Report via"));
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
