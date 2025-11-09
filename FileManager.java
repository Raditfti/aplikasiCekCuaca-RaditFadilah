
package appcuaca;

import javax.swing.table.DefaultTableModel;
import java.io.*;
import java.util.*;

public class FileManager {
    private static final String FAVORIT_FILE = "favorit.txt";
    private static final String CSV_FILE = "data_cuaca.csv";

    public static void simpanFavorit(String kota) {
        try (FileWriter fw = new FileWriter(FAVORIT_FILE, true)) {
            fw.write(kota + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static java.util.List<String> loadFavorit() {
        java.util.List<String> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FAVORIT_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) list.add(line.trim());
            }
        } catch (IOException e) {
            // file mungkin belum ada
        }
        return list;
    }

    public static void exportCSV(java.util.List<WeatherData> dataList) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(CSV_FILE))) {
            pw.println("Kota,Kondisi,Suhu");
            for (WeatherData d : dataList) {
                pw.println(sanitize(d.getKota()) + "," + sanitize(d.getKondisi()) + "," + d.getSuhu());
            }
            pw.flush();
            javax.swing.JOptionPane.showMessageDialog(null, "Export CSV selesai: " + CSV_FILE);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static DefaultTableModel loadCSV() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Kota","Kondisi","Suhu"},0);
        try (BufferedReader br = new BufferedReader(new FileReader(CSV_FILE))) {
            String line = br.readLine(); // skip header if exists
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                model.addRow(parts);
            }
        } catch (IOException e) {
            // ignore
        }
        return model;
    }

    private static String sanitize(String s) {
        if (s == null) return "";
        return s.replaceAll("\\r\\n|\\r|\\n|,", " ").trim();
    }
}
