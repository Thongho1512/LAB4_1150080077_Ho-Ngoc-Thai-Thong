package week_04;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.security.KeyPair;
import java.security.PublicKey;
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

public class frm_Bob extends JFrame {

    private KeyPair myKeys;   // cặp khóa DH của Bob (khóa riêng chỉ nằm trong bộ nhớ)
    private PublicKey peerKey; // khóa công khai của Alice
    private byte[] secret;    // bí mật chung

    private JButton btn_generate;
    private JTextArea txt_mykey;
    private JButton btn_display;
    private JTextArea txt_peerkey;
    private JButton btn_secret;
    private JTextArea txt_secret;
    private JTextField txt_fingerprint;
    private JButton btn_encryptkey;
    private JTextField txt_deskey;
    private JLabel lbl_status;

    public frm_Bob() {
        UiHelper.initNimbus();
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Bob - Diffie-Hellman");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("BOB - TRAO ĐỔI KHÓA DIFFIE-HELLMAN", SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setPreferredSize(new Dimension(600, 34));
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Row 0: Bob's Key Generate (Column 1)
        gbc.gridx = 1; gbc.gridy = 0; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 1;
        btn_generate = new JButton("Bob's Key Generate");
        btn_generate.setPreferredSize(new Dimension(200, 30));
        btn_generate.addActionListener(this::btn_generateActionPerformed);
        JLabel lblGenNote = new JLabel("→ lưu data_lab4\\B.pub");
        lblGenNote.setPreferredSize(new Dimension(250, 22));
        formPanel.add(UiHelper.hRow(8, btn_generate, lblGenNote), gbc);

        // Row 1: Bob public key
        gbc.gridy = 1; gbc.gridx = 0; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel lblMyKey = new JLabel("Bob public key:");
        lblMyKey.setPreferredSize(new Dimension(120, 22));
        formPanel.add(lblMyKey, gbc);

        gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        txt_mykey = new JTextArea(2, 50);
        txt_mykey.setLineWrap(true);
        txt_mykey.setEditable(false);
        JScrollPane spMyKey = new JScrollPane(txt_mykey);
        spMyKey.setPreferredSize(new Dimension(600, 50));
        formPanel.add(spMyKey, gbc);

        // Row 2: Alice's Key Display (Column 1)
        gbc.gridy = 2; gbc.gridx = 1; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.WEST;
        btn_display = new JButton("Alice's Key Display");
        btn_display.setPreferredSize(new Dimension(200, 30));
        btn_display.addActionListener(this::btn_displayActionPerformed);
        JLabel lblDispNote = new JLabel("← đọc data_lab4\\A.pub");
        lblDispNote.setPreferredSize(new Dimension(250, 22));
        formPanel.add(UiHelper.hRow(8, btn_display, lblDispNote), gbc);

        // Row 3: Alice public key
        gbc.gridy = 3; gbc.gridx = 0; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel lblPeerKey = new JLabel("Alice public key:");
        lblPeerKey.setPreferredSize(new Dimension(120, 22));
        formPanel.add(lblPeerKey, gbc);

        gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        txt_peerkey = new JTextArea(2, 50);
        txt_peerkey.setLineWrap(true);
        txt_peerkey.setEditable(false);
        JScrollPane spPeerKey = new JScrollPane(txt_peerkey);
        spPeerKey.setPreferredSize(new Dimension(600, 50));
        formPanel.add(spPeerKey, gbc);

        // Row 4: Make Secret Key (Column 1)
        gbc.gridy = 4; gbc.gridx = 1; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.WEST;
        btn_secret = new JButton("Make Secret Key");
        btn_secret.setPreferredSize(new Dimension(200, 30));
        btn_secret.addActionListener(this::btn_secretActionPerformed);
        formPanel.add(btn_secret, gbc);

        // Row 5: Shared secret
        gbc.gridy = 5; gbc.gridx = 0; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel lblSecret = new JLabel("Shared secret:");
        lblSecret.setPreferredSize(new Dimension(120, 22));
        formPanel.add(lblSecret, gbc);

        gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        txt_secret = new JTextArea(2, 50);
        txt_secret.setLineWrap(true);
        txt_secret.setEditable(false);
        JScrollPane spSecret = new JScrollPane(txt_secret);
        spSecret.setPreferredSize(new Dimension(600, 50));
        formPanel.add(spSecret, gbc);

        // Row 6: Vân tay SHA-256
        gbc.gridy = 6; gbc.gridx = 0; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.WEST;
        JLabel lblFp = new JLabel("Vân tay SHA-256:");
        lblFp.setPreferredSize(new Dimension(120, 22));
        formPanel.add(lblFp, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        txt_fingerprint = new JTextField("");
        txt_fingerprint.setEditable(false);
        txt_fingerprint.setPreferredSize(new Dimension(200, 28));
        JLabel lblFpNote = new JLabel("(so sánh với form bên kia: phải giống nhau)");
        lblFpNote.setPreferredSize(new Dimension(390, 22));
        formPanel.add(UiHelper.hRow(8, txt_fingerprint, lblFpNote), gbc);

        // Row 7: Encrypt Secret Key (Column 1)
        gbc.gridy = 7; gbc.gridx = 1;
        btn_encryptkey = new JButton("Encrypt Secret Key");
        btn_encryptkey.setPreferredSize(new Dimension(200, 30));
        btn_encryptkey.addActionListener(this::btn_encryptkeyActionPerformed);
        JLabel lblEncNote = new JLabel("→ tạo khóa DES, lưu data_lab4\\B.txt");
        lblEncNote.setPreferredSize(new Dimension(300, 22));
        formPanel.add(UiHelper.hRow(8, btn_encryptkey, lblEncNote), gbc);

        // Row 8: Khóa DES (HEX)
        gbc.gridy = 8; gbc.gridx = 0; gbc.weightx = 0;
        JLabel lblDesKey = new JLabel("Khóa DES (HEX):");
        lblDesKey.setPreferredSize(new Dimension(120, 22));
        formPanel.add(lblDesKey, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        txt_deskey = new JTextField("");
        txt_deskey.setEditable(false);
        txt_deskey.setPreferredSize(new Dimension(200, 28));
        formPanel.add(txt_deskey, gbc);

        // Row 9: Status in Column 1 (aligned with inputs & buttons as in Figure 4.7)
        gbc.gridy = 9; gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        lbl_status = new JLabel("Sẵn sàng.");
        lbl_status.setPreferredSize(new Dimension(600, 36));
        formPanel.add(lbl_status, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
        pack();
    }

    private void btn_generateActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            PublicKey aliceKey = LocalExchange.loadPublicKey("A.pub");
            myKeys = CryptoUtil.generateDhKeyPair(aliceKey);      // Bob dùng CÙNG p, g của Alice
            LocalExchange.savePublicKey("B.pub", myKeys.getPublic());
            txt_mykey.setText(CryptoUtil.toBase64(myKeys.getPublic().getEncoded()));
            txt_mykey.setCaretPosition(0);
            secret = null;
            txt_secret.setText("");
            txt_fingerprint.setText("");
            txt_deskey.setText("");
            lbl_status.setText("<html>Đã tạo khóa Bob, lưu " + LocalExchange.path("B.pub") + " "
                    + HistoryDao.tryInsert("Bob", "GENERATE_KEY", "SUCCESS") + "</html>");
        } catch (Exception ex) {
            HistoryDao.tryInsert("Bob", "GENERATE_KEY", "FAIL");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_displayActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            peerKey = LocalExchange.loadPublicKey("A.pub");
            txt_peerkey.setText(CryptoUtil.toBase64(peerKey.getEncoded()));
            txt_peerkey.setCaretPosition(0);
            lbl_status.setText("Đã đọc khóa công khai của Alice. " + HistoryDao.tryInsert("Bob", "READ_A.PUB", "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("Bob", "READ_A.PUB", "FAIL");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_secretActionPerformed(java.awt.event.ActionEvent evt) {
        if (myKeys == null || peerKey == null) {
            JOptionPane.showMessageDialog(this, "Cần bấm Bob's Key Generate và Alice's Key Display trước.");
            return;
        }
        try {
            secret = CryptoUtil.sharedSecret(myKeys.getPrivate(), peerKey);
            txt_secret.setText(CryptoUtil.toHex(secret));
            txt_secret.setCaretPosition(0);
            txt_fingerprint.setText(CryptoUtil.fingerprint(secret));
            lbl_status.setText("Bí mật chung " + secret.length + " byte. " + HistoryDao.tryInsert("Bob", "MAKE_SECRET", "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("Bob", "MAKE_SECRET", "FAIL");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_encryptkeyActionPerformed(java.awt.event.ActionEvent evt) {
        if (secret == null) {
            JOptionPane.showMessageDialog(this, "Hãy bấm Make Secret Key trước.");
            return;
        }
        try {
            String desKey = CryptoUtil.toHex(CryptoUtil.deriveDesKey(secret));
            LocalExchange.saveText("B.txt", desKey);
            txt_deskey.setText(desKey);
            lbl_status.setText("<html>Đã lưu khóa DES vào " + LocalExchange.path("B.txt") + " "
                    + HistoryDao.tryInsert("Bob", "SAVE_B.TXT", "SUCCESS") + "</html>");
        } catch (Exception ex) {
            HistoryDao.tryInsert("Bob", "SAVE_B.TXT", "FAIL");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        UiHelper.initNimbus();
        java.awt.EventQueue.invokeLater(() -> new frm_Bob().setVisible(true));
    }
}
