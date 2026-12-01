package week_04;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.net.Socket;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class frm_socket_Client extends JFrame {

    private SocketProtocol.Channel channel; // null = chưa kết nối

    private JTextField txt_host;
    private JTextField txt_port;
    private JButton btn_connect;
    private JButton btn_disconnect;
    private JTextArea txt_message;
    private JButton btn_send;
    private JTextArea txt_log;
    private JLabel lbl_status;

    public frm_socket_Client() {
        UiHelper.initNimbus();
        initComponents();
        setLocationRelativeTo(null);
        btn_send.setEnabled(false);
        btn_disconnect.setEnabled(false);
    }

    private void initComponents() {
        setTitle("Socket Client - DH + AES-GCM");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("TCP SOCKET CLIENT (DIFFIE-HELLMAN + AES-GCM)", SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setPreferredSize(new Dimension(640, 34));
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.anchor = GridBagConstraints.WEST;

        // Row 0: Server IP, Port, Connect, Disconnect (flush-left)
        gbc.gridx = 0; gbc.gridy = 0; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        JLabel lblHost = new JLabel("Server IP:");
        lblHost.setPreferredSize(new Dimension(70, 22));
        txt_host = new JTextField("127.0.0.1");
        txt_host.setPreferredSize(new Dimension(150, 28));
        JLabel lblPort = new JLabel("Port:");
        lblPort.setPreferredSize(new Dimension(40, 22));
        txt_port = new JTextField("12345");
        txt_port.setPreferredSize(new Dimension(80, 28));
        btn_connect = new JButton("Connect");
        btn_connect.setPreferredSize(new Dimension(110, 30));
        btn_connect.addActionListener(this::btn_connectActionPerformed);
        btn_disconnect = new JButton("Disconnect");
        btn_disconnect.setPreferredSize(new Dimension(120, 30));
        btn_disconnect.addActionListener(this::btn_disconnectActionPerformed);
        centerPanel.add(UiHelper.hRow(8, lblHost, txt_host, lblPort, txt_port, btn_connect, btn_disconnect), gbc);

        // Row 1: Thông điệp label
        gbc.gridy = 1;
        JLabel lblMsg = new JLabel("Thông điệp:");
        lblMsg.setPreferredSize(new Dimension(640, 22));
        centerPanel.add(lblMsg, gbc);

        // Row 2: txt_message
        gbc.gridy = 2; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        txt_message = new JTextArea(3, 50);
        txt_message.setLineWrap(true);
        JScrollPane spMsg = new JScrollPane(txt_message);
        spMsg.setPreferredSize(new Dimension(640, 70));
        centerPanel.add(spMsg, gbc);

        // Row 3: Send to Server
        gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        btn_send = new JButton("Send to Server");
        btn_send.setPreferredSize(new Dimension(160, 30));
        btn_send.addActionListener(this::btn_sendActionPerformed);
        centerPanel.add(btn_send, gbc);

        // Row 4: Nhật ký phía Client label
        gbc.gridy = 4;
        JLabel lblLog = new JLabel("Nhật ký phía Client:");
        lblLog.setPreferredSize(new Dimension(640, 22));
        centerPanel.add(lblLog, gbc);

        // Row 5: txt_log
        gbc.gridy = 5; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1; gbc.weighty = 1;
        txt_log = new JTextArea(3, 50);
        txt_log.setLineWrap(true);
        txt_log.setEditable(false);
        JScrollPane spLog = new JScrollPane(txt_log);
        spLog.setPreferredSize(new Dimension(640, 130));
        centerPanel.add(spLog, gbc);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        lbl_status = new JLabel("Chưa kết nối.");
        lbl_status.setPreferredSize(new Dimension(640, 24));
        mainPanel.add(lbl_status, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        pack();
    }

    private void btn_connectActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            String host = txt_host.getText().trim();
            int port = Integer.parseInt(txt_port.getText().trim());
            Socket socket = new Socket(host, port);
            channel = SocketProtocol.client(socket);                 // bắt tay Diffie-Hellman
            txt_log.append("Đã kết nối " + host + ":" + port + " | vân tay khóa AES = " + channel.keyFingerprint() + "\n");
            btn_connect.setEnabled(false);
            btn_send.setEnabled(true);
            btn_disconnect.setEnabled(true);
            lbl_status.setText("Đã kết nối. " + HistoryDao.tryInsert("Client", "CONNECT " + host + ":" + port, "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("Client", "CONNECT", "FAIL");
            JOptionPane.showMessageDialog(this, "Không kết nối được (Server đã Start chưa?): " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_sendActionPerformed(java.awt.event.ActionEvent evt) {
        String message = txt_message.getText();
        if (message.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy nhập thông điệp.");
            return;
        }
        try {
            String ciphertext = channel.send(message);
            txt_log.append("Đã gửi ciphertext: " + ciphertext + "\n");
            lbl_status.setText("Đã gửi " + message.length() + " ký tự. " + HistoryDao.tryInsert("Client", "SEND", "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("Client", "SEND", "FAIL");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_disconnectActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            channel.close();
        } catch (Exception ex) {
            // bỏ qua lỗi khi đóng
        }
        channel = null;
        txt_log.append("Đã ngắt kết nối.\n");
        btn_connect.setEnabled(true);
        btn_send.setEnabled(false);
        btn_disconnect.setEnabled(false);
        lbl_status.setText("Đã ngắt kết nối. " + HistoryDao.tryInsert("Client", "DISCONNECT", "SUCCESS"));
    }

    public static void main(String[] args) {
        UiHelper.initNimbus();
        java.awt.EventQueue.invokeLater(() -> new frm_socket_Client().setVisible(true));
    }
}
