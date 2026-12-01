package week_04;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

class FormsSmokeTest {

    @Test
    void allFormsInstantiateWithExpectedTitlesAndCloseOperations() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "Headless environment");
        DbConfig.clear();

        SwingUtilities.invokeAndWait(() -> {
            assertForm(new frm_KetNoiSQL(), "Kết nối Microsoft SQL Server", JFrame.DISPOSE_ON_CLOSE);
            assertForm(new frm_LichSu(), "Lịch sử thao tác (SQL Server)", JFrame.DISPOSE_ON_CLOSE);
            assertForm(new frm_Alice(), "Alice - Diffie-Hellman", JFrame.DISPOSE_ON_CLOSE);
            assertForm(new frm_Bob(), "Bob - Diffie-Hellman", JFrame.DISPOSE_ON_CLOSE);
            assertForm(new frm_DESCS(), "DESCS - DES với khóa Diffie-Hellman", JFrame.DISPOSE_ON_CLOSE);
            assertForm(new frm_socket_Server(), "Socket Server - DH + AES-GCM", JFrame.DISPOSE_ON_CLOSE);
            assertForm(new frm_socket_Client(), "Socket Client - DH + AES-GCM", JFrame.DISPOSE_ON_CLOSE);
            assertForm(new frm_Menu(), "LAB 4 - Diffie-Hellman và Socket", JFrame.EXIT_ON_CLOSE);
        });
    }

    @Test
    void aliceAndBobFormsAlignButtonsInputsAndStatusInColumn1() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "Headless environment");
        SwingUtilities.invokeAndWait(() -> {
            for (JFrame f : new JFrame[] {new frm_Alice(), new frm_Bob()}) {
                try {
                    f.pack();
                    List<JScrollPane> scrolls = findAll(f.getContentPane(), JScrollPane.class);
                    assertEquals(3, scrolls.size());
                    int col1X = xInContent(f, scrolls.get(0));
                    assertTrue(col1X > 100, "Column 1 should be to the right of labels");

                    for (JScrollPane sp : scrolls) {
                        assertEquals(col1X, xInContent(f, sp), "ScrollPane misaligned in " + f.getTitle());
                        assertEquals(600, sp.getPreferredSize().width, "ScrollPane width should be 600");
                    }
                    for (AbstractButton btn : findAll(f.getContentPane(), AbstractButton.class)) {
                        assertEquals(col1X, xInContent(f, btn), "Button misaligned: " + btn.getText());
                    }
                    for (JTextField tf : findAll(f.getContentPane(), JTextField.class)) {
                        assertEquals(col1X, xInContent(f, tf), "TextField misaligned in " + f.getTitle());
                    }
                    JLabel status = findLabelStartingWith(f.getContentPane(), "Sẵn sàng.");
                    assertNotNull(status);
                    assertEquals(col1X, xInContent(f, status), "Status label must align with Column 1");
                } finally {
                    f.dispose();
                }
            }
        });
    }

    @Test
    void descsKetNoiLichSuSocketAndMenuFormsMatchPdfAlignment() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "Headless environment");
        DbConfig.clear();
        SwingUtilities.invokeAndWait(() -> {
            // frm_DESCS: txt_key, scrollpanes, btn_encrypt, lbl_status share Column 1 x
            frm_DESCS descs = new frm_DESCS();
            try {
                descs.pack();
                List<JScrollPane> scrolls = findAll(descs.getContentPane(), JScrollPane.class);
                assertEquals(2, scrolls.size());
                int col1X = xInContent(descs, scrolls.get(0));
                assertEquals(col1X, xInContent(descs, scrolls.get(1)));
                assertEquals(600, scrolls.get(0).getPreferredSize().width);
                assertEquals(col1X, xInContent(descs, findAll(descs.getContentPane(), JTextField.class).get(0)));
                assertEquals(col1X, xInContent(descs, findButton(descs.getContentPane(), "Encrypt")));
                JLabel descsStatus = findLabelStartingWith(descs.getContentPane(), "Bấm Open");
                assertNotNull(descsStatus);
                assertEquals(col1X, xInContent(descs, descsStatus));
            } finally {
                descs.dispose();
            }

            // frm_KetNoiSQL: all fields + Test Connection button share Column 1 x
            frm_KetNoiSQL sql = new frm_KetNoiSQL();
            try {
                sql.pack();
                List<JTextField> fields = findAll(sql.getContentPane(), JTextField.class);
                int col1X = xInContent(sql, fields.get(0));
                for (JTextField tf : fields) {
                    assertEquals(col1X, xInContent(sql, tf));
                }
                assertEquals(col1X, xInContent(sql, findAll(sql.getContentPane(), JPasswordField.class).get(0)));
                assertEquals(col1X, xInContent(sql, findButton(sql.getContentPane(), "Test Connection")));
            } finally {
                sql.dispose();
            }

            // frm_LichSu: Tải lại button aligns with table scrollpane
            frm_LichSu lichSu = new frm_LichSu();
            try {
                lichSu.pack();
                JScrollPane sp = findAll(lichSu.getContentPane(), JScrollPane.class).get(0);
                assertEquals(xInContent(lichSu, sp), xInContent(lichSu, findButton(lichSu.getContentPane(), "Tải lại")));
            } finally {
                lichSu.dispose();
            }

            // frm_socket_Server: Port: label, log scrollpane, status share left x
            frm_socket_Server srv = new frm_socket_Server();
            try {
                srv.pack();
                JScrollPane sp = findAll(srv.getContentPane(), JScrollPane.class).get(0);
                int leftX = xInContent(srv, sp);
                assertEquals(leftX, xInContent(srv, findLabelStartingWith(srv.getContentPane(), "Port:")));
                assertEquals(leftX, xInContent(srv, findLabelStartingWith(srv.getContentPane(), "Server chưa chạy.")));
            } finally {
                srv.dispose();
            }

            // frm_socket_Client: Server IP: label, message scrollpane, Send button, log scrollpane, status share left x
            frm_socket_Client cli = new frm_socket_Client();
            try {
                cli.pack();
                JScrollPane sp = findAll(cli.getContentPane(), JScrollPane.class).get(0);
                int leftX = xInContent(cli, sp);
                assertEquals(leftX, xInContent(cli, findLabelStartingWith(cli.getContentPane(), "Server IP:")));
                assertEquals(leftX, xInContent(cli, findButton(cli.getContentPane(), "Send to Server")));
                assertEquals(leftX, xInContent(cli, findLabelStartingWith(cli.getContentPane(), "Chưa kết nối.")));
            } finally {
                cli.dispose();
            }

            // frm_Menu: title, subtitle, and left-column buttons share left x
            frm_Menu menu = new frm_Menu();
            try {
                menu.pack();
                int leftX = xInContent(menu, findLabelStartingWith(menu.getContentPane(), "LAB 4 -"));
                assertEquals(leftX, xInContent(menu, findButton(menu.getContentPane(), "4.1 Alice")));
                assertEquals(leftX, xInContent(menu, findButton(menu.getContentPane(), "4.2 Socket Server")));
                assertEquals(leftX, xInContent(menu, findButton(menu.getContentPane(), "Xem lịch sử")));
            } finally {
                menu.dispose();
            }
        });
    }

    private static void assertForm(JFrame frame, String expectedTitle, int expectedCloseOp) {
        try {
            assertEquals(expectedTitle, frame.getTitle());
            assertEquals(expectedCloseOp, frame.getDefaultCloseOperation());
        } finally {
            frame.dispose();
        }
    }

    private static int xInContent(JFrame frame, Component c) {
        return SwingUtilities.convertPoint(c, 0, 0, frame.getContentPane()).x;
    }

    private static <T extends Component> List<T> findAll(Container root, Class<T> type) {
        List<T> out = new ArrayList<>();
        for (Component c : root.getComponents()) {
            if (type.isInstance(c)) {
                out.add(type.cast(c));
            }
            if (c instanceof Container child && !(c instanceof JScrollPane)) {
                out.addAll(findAll(child, type));
            }
        }
        return out;
    }

    private static AbstractButton findButton(Container root, String text) {
        for (AbstractButton b : findAll(root, AbstractButton.class)) {
            if (text.equals(b.getText())) {
                return b;
            }
        }
        return null;
    }

    private static JLabel findLabelStartingWith(Container root, String prefix) {
        for (JLabel l : findAll(root, JLabel.class)) {
            if (l.getText() != null && l.getText().startsWith(prefix)) {
                return l;
            }
        }
        return null;
    }
}
