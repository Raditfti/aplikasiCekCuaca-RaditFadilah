
package appcuaca;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;
import java.net.*;

public class MainForm extends JFrame {
    private JTextField txtKota;
    private JButton btnCekCuaca, btnSimpanFavorit, btnExportCSV, btnLoadData;
    private JComboBox<String> cmbFavorit;
    private JLabel lblKondisi, lblSuhu, lblGambar;
    private DefaultTableModel tableModel;
    private java.util.List<WeatherData> history = new ArrayList<>();

    public MainForm() {
        setTitle("Aplikasi Cek Cuaca - AplikasiCekCuaca_Radit");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700,500);
        setLocationRelativeTo(null);
        initComponents();
        loadFavorit();
    }

    private void initComponents() {
        JPanel top = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Aplikasi Cek Cuaca Sederhana", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        top.add(title, BorderLayout.NORTH);

        JPanel input = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        txtKota = new JTextField(20);
        btnCekCuaca = new JButton("Cek Cuaca");
        btnSimpanFavorit = new JButton("Simpan Favorit");
        input.add(new JLabel("Kota: "));
        input.add(txtKota);
        input.add(btnCekCuaca);
        input.add(btnSimpanFavorit);

        JPanel favPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,8,8));
        cmbFavorit = new JComboBox<>();
        cmbFavorit.setPreferredSize(new Dimension(200,25));
        btnLoadData = new JButton("Load Data");
        btnExportCSV = new JButton("Export CSV");
        favPanel.add(new JLabel("Favorit: "));
        favPanel.add(cmbFavorit);
        favPanel.add(btnLoadData);
        favPanel.add(btnExportCSV);

        top.add(input, BorderLayout.CENTER);
        top.add(favPanel, BorderLayout.SOUTH);

        // Hasil
        JPanel result = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        lblGambar = new JLabel();
        lblGambar.setPreferredSize(new Dimension(96,96));
        lblKondisi = new JLabel("Kondisi: -");
        lblSuhu = new JLabel("Suhu: -");
        lblKondisi.setFont(new Font("SansSerif", Font.PLAIN, 16));
        lblSuhu.setFont(new Font("SansSerif", Font.PLAIN, 16));
        result.add(lblGambar);
        JPanel rtxt = new JPanel(new GridLayout(2,1));
        rtxt.add(lblKondisi);
        rtxt.add(lblSuhu);
        result.add(rtxt);

        // Table
        tableModel = new DefaultTableModel(new String[]{"Kota","Kondisi","Suhu"},0);
        JTable table = new JTable(tableModel);
        JScrollPane tablePane = new JScrollPane(table);

        // Layout
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(result, BorderLayout.CENTER);
        getContentPane().add(tablePane, BorderLayout.SOUTH);

        // Events
        btnCekCuaca.addActionListener(e -> cekCuacaAction());
        btnSimpanFavorit.addActionListener(e -> simpanFavoritAction());
        cmbFavorit.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                Object sel = cmbFavorit.getSelectedItem();
                if (sel != null) txtKota.setText(sel.toString());
            }
        });
        btnExportCSV.addActionListener(e -> FileManager.exportCSV(history));
        btnLoadData.addActionListener(e -> loadCsvToTable());
    }

    private void cekCuacaAction() {
        String kota = txtKota.getText().trim();
        if (kota.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan nama kota terlebih dahulu.");
            return;
        }
        WeatherData wd = WeatherService.getWeather(kota);
        if (wd == null) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil data cuaca. Periksa nama kota atau API key.");
            return;
        }
        lblKondisi.setText("Kondisi: " + wd.getKondisi());
        lblSuhu.setText("Suhu: " + wd.getSuhu() + " °C");
        try {
            lblGambar.setIcon(new ImageIcon(getClass().getResource("/appcuaca/icons/" + wd.getIkon() + ".png")));
        } catch (Exception ex) {
            lblGambar.setIcon(null);
        }
        history.add(wd);
        tableModel.addRow(new Object[]{wd.getKota(), wd.getKondisi(), wd.getSuhu()});
    }

    private void simpanFavoritAction() {
        String kota = txtKota.getText().trim();
        if (kota.isEmpty()) return;
        for (int i=0;i<cmbFavorit.getItemCount();i++) {
            if (kota.equalsIgnoreCase(cmbFavorit.getItemAt(i))) return; // already exists
        }
        cmbFavorit.addItem(kota);
        FileManager.simpanFavorit(kota);
    }

    private void loadFavorit() {
        java.util.List<String> favs = FileManager.loadFavorit();
        for (String f: favs) cmbFavorit.addItem(f);
    }

    private void loadCsvToTable() {
        DefaultTableModel m = FileManager.loadCSV();
        tableModel.setRowCount(0);
        for (int r=0; r<m.getRowCount(); r++) {
            tableModel.addRow(new Object[]{m.getValueAt(r,0), m.getValueAt(r,1), m.getValueAt(r,2)});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new MainForm().setVisible(true);
        });
    }
}
