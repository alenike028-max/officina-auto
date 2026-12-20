package it.fina.officina.service;

import it.fina.officina.entity.Ingresso;
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@ApplicationScoped
public class ExcelService {

    public byte[] creaExcel(List<Ingresso> ingressi) throws IOException {
        Workbook file = new XSSFWorkbook();
        Sheet foglio = file.createSheet("Veicoli");

        String[] titoli = {"Targa", "Marca", "Modello", "Proprietario", "Telefono", "Email", "Stato",
                "Ingresso", "Inizio lavorazione", "Fine lavorazione", "Ritiro", "Note"};
        Row rigaTitoli = foglio.createRow(0);
        for (int i = 0; i < titoli.length; i++) {
            rigaTitoli.createCell(i).setCellValue(titoli[i]);
            foglio.setColumnWidth(i, 20 * 256);
        }

        int numeroRiga = 1;
        for (Ingresso ingresso : ingressi) {
            Row riga = foglio.createRow(numeroRiga);
            riga.createCell(0).setCellValue(ingresso.getVeicolo().getTarga());
            riga.createCell(1).setCellValue(ingresso.getVeicolo().getMarca());
            riga.createCell(2).setCellValue(ingresso.getVeicolo().getModello());
            riga.createCell(3).setCellValue(ingresso.getProprietario().getNome()
                    + " " + ingresso.getProprietario().getCognome());
            riga.createCell(4).setCellValue(ingresso.getProprietario().getTelefono());
            riga.createCell(5).setCellValue(ingresso.getProprietario().getEmail());
            riga.createCell(6).setCellValue(ingresso.getStato().getEtichetta());
            riga.createCell(7).setCellValue(scriviData(ingresso.getDataIngresso()));
            riga.createCell(8).setCellValue(scriviData(ingresso.getDataInizioLavorazione()));
            riga.createCell(9).setCellValue(scriviData(ingresso.getDataFineLavorazione()));
            riga.createCell(10).setCellValue(scriviData(ingresso.getDataRitiro()));
            riga.createCell(11).setCellValue(ingresso.getNote());
            numeroRiga++;
        }

        ByteArrayOutputStream risultato = new ByteArrayOutputStream();
        file.write(risultato);
        file.close();
        return risultato.toByteArray();
    }

    private String scriviData(LocalDateTime data) {
        if (data == null) {
            return "";
        }
        return data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
