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
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class frm_Menu extends JFrame {

    private JButton btn_alice;
    private JButton btn_bob;
    private JButton btn_descs;
    private JButton btn_server;
    private JButton btn_client;
    private JButton btn_sql;
    private JButton btn_history;

    public frm_Menu() {
        UiHelper.initNimbus();
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("LAB 4 - Diffie-Hellman và Socket");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 12));
        mainPanel.setBorder(new EmptyBorder(15, 20, 20, 20));

        JPanel headerPanel = new JPanel(new BorderLayout(0, 6));
        JLabel lblTitle = new JLabel("LAB 4 - DIFFIE-HELLMAN VÀ TCP SOCKET", SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setPreferredSize(new Dimension(640, 38));

        JLabel lblSub = new JLabel("Chọn form cần mở (có thể mở nhiều form cùng lúc):");
        lblSub.setPreferredSize(new Dimension(640, 22));

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSub, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;

        btn_alice = new JButton("4.1 Alice");
        btn_alice.setPreferredSize(new Dimension(200, 30));
        btn_alice.addActionListener(this::btn_aliceActionPerformed);

        btn_bob = new JButton("4.1 Bob");
        btn_bob.setPreferredSize(new Dimension(200, 30));
        btn_bob.addActionListener(this::btn_bobActionPerformed);

        btn_descs = new JButton("4.1 DESCS");
        btn_descs.setPreferredSize(new Dimension(200, 30));
        btn_descs.addActionListener(this::btn_descsActionPerformed);

        btn_server = new JButton("4.2 Socket Server");
        btn_server.setPreferredSize(new Dimension(200, 30));
        btn_server.addActionListener(this::btn_serverActionPerformed);

        btn_client = new JButton("4.2 Socket Client");
        btn_client.setPreferredSize(new Dimension(200, 30));
        btn_client.addActionListener(this::btn_clientActionPerformed);

        btn_sql = new JButton("Kết nối SQL Server");
        btn_sql.setPreferredSize(new Dimension(200, 30));
        btn_sql.addActionListener(this::btn_sqlActionPerformed);

        btn_history = new JButton("Xem lịch sử");
        btn_history.setPreferredSize(new Dimension(200, 30));
        btn_history.addActionListener(this::btn_historyActionPerformed);

        gbc.insets = new Insets(6, 0, 6, 20);
        gbc.gridx = 0; gbc.gridy = 0;
        gridPanel.add(btn_alice, gbc);
        gbc.gridx = 1;
        gridPanel.add(btn_bob, gbc);
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridx = 2;
        gridPanel.add(btn_descs, gbc);

        gbc.insets = new Insets(6, 0, 6, 20);
        gbc.gridx = 0; gbc.gridy = 1;
        gridPanel.add(btn_server, gbc);
        gbc.gridx = 1;
        gridPanel.add(btn_client, gbc);
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridx = 2;
        gridPanel.add(btn_sql, gbc);

        gbc.insets = new Insets(6, 0, 6, 20);
        gbc.gridx = 0; gbc.gridy = 2;
        gridPanel.add(btn_history, gbc);

        mainPanel.add(gridPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
        pack();
    }

    private void btn_aliceActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_Alice().setVisible(true);
    }

    private void btn_bobActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_Bob().setVisible(true);
    }

    private void btn_descsActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_DESCS().setVisible(true);
    }

    private void btn_serverActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_socket_Server().setVisible(true);
    }

    private void btn_clientActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_socket_Client().setVisible(true);
    }

    private void btn_sqlActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_KetNoiSQL().setVisible(true);
    }

    private void btn_historyActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_LichSu().setVisible(true);
    }

    public static void main(String[] args) {
        UiHelper.initNimbus();
        java.awt.EventQueue.invokeLater(() -> new frm_Menu().setVisible(true));
    }
}
