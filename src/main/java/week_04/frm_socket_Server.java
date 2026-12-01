package week_04;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class frm_socket_Server extends JFrame {

    private ServerWorker worker;   // server chạy ở luồng nền

    private JTextField txt_port;
    private JButton btn_start;
    private JButton btn_stop;
    private JTextArea txt_log;
    private JLabel lbl_status;

    public frm_socket_Server() {
        UiHelper.initNimbus();
        initComponents();
        setLocationRelativeTo(null);
        btn_stop.setEnabled(false);
    }

    /** Thêm một dòng vào ô nhật ký (an toàn khi gọi từ luồng nền). */
    private void log(String line) {
        SwingUtilities.invokeLater(() -> txt_log.append(line + "\n"));
    }

    private void initComponents() {
        setTitle("Socket Server - DH + AES-GCM");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("TCP SOCKET SERVER (DIFFIE-HELLMAN + AES-GCM)", SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setPreferredSize(new Dimension(640, 34));
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.anchor = GridBagConstraints.WEST;

        // Row 0: Port + Start + Stop (flush-left)
        gbc.gridx = 0; gbc.gridy = 0; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        JLabel lblPort = new JLabel("Port:");
        lblPort.setPreferredSize(new Dimension(60, 22));
        txt_port = new JTextField("12345");
        txt_port.setPreferredSize(new Dimension(100, 28));
        btn_start = new JButton("Start");
        btn_start.setPreferredSize(new Dimension(100, 30));
        btn_start.addActionListener(this::btn_startActionPerformed);
        btn_stop = new JButton("Stop");
        btn_stop.setPreferredSize(new Dimension(100, 30));
        btn_stop.addActionListener(this::btn_stopActionPerformed);
        centerPanel.add(UiHelper.hRow(10, lblPort, txt_port, btn_start, btn_stop), gbc);

        // Row 1: Log label
        gbc.gridy = 1;
        JLabel lblLog = new JLabel("Nhật ký: bản mã nhận được và bản rõ sau khi giải mã");
        lblLog.setPreferredSize(new Dimension(640, 22));
        centerPanel.add(lblLog, gbc);

        // Row 2: Log text area
        gbc.gridy = 2; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1; gbc.weighty = 1;
        txt_log = new JTextArea(3, 50);
        txt_log.setLineWrap(true);
        txt_log.setEditable(false);
        JScrollPane spLog = new JScrollPane(txt_log);
        spLog.setPreferredSize(new Dimension(640, 260));
        centerPanel.add(spLog, gbc);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        lbl_status = new JLabel("Server chưa chạy.");
        lbl_status.setPreferredSize(new Dimension(640, 24));
        mainPanel.add(lbl_status, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        pack();
    }

    private void btn_startActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            int port = Integer.parseInt(txt_port.getText().trim());
            worker = new ServerWorker(port, this::log);
            worker.start();
            btn_start.setEnabled(false);
            btn_stop.setEnabled(true);
            lbl_status.setText("Đang chạy ở cổng " + port + ". " + HistoryDao.tryInsert("Server", "START " + port, "SUCCESS"));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không mở được cổng: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_stopActionPerformed(java.awt.event.ActionEvent evt) {
        if (worker != null) {
            worker.stop();
        }
        btn_start.setEnabled(true);
        btn_stop.setEnabled(false);
        lbl_status.setText("Đã dừng server. " + HistoryDao.tryInsert("Server", "STOP", "SUCCESS"));
    }

    public static void main(String[] args) {
        UiHelper.initNimbus();
        java.awt.EventQueue.invokeLater(() -> new frm_socket_Server().setVisible(true));
    }
}
