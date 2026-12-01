package week_04;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class DbConfigAndHistoryDaoTest {

    @AfterEach
    void cleanup() {
        DbConfig.clear();
    }

    @Test
    void dbConfigRejectsBlankFieldsAndInvalidPort() {
        assertThrows(IllegalArgumentException.class,
                () -> DbConfig.set("", 14333, "LAB4_DHSocket", "lab4_user", "LabUser@2026".toCharArray()));
        assertThrows(IllegalArgumentException.class,
                () -> DbConfig.set("127.0.0.1", 14333, " ", "lab4_user", "LabUser@2026".toCharArray()));
        assertThrows(IllegalArgumentException.class,
                () -> DbConfig.set("127.0.0.1", 14333, "LAB4_DHSocket", "", "LabUser@2026".toCharArray()));
        assertThrows(IllegalArgumentException.class,
                () -> DbConfig.set("127.0.0.1", 0, "LAB4_DHSocket", "lab4_user", "LabUser@2026".toCharArray()));
        assertThrows(IllegalArgumentException.class,
                () -> DbConfig.set("127.0.0.1", 65536, "LAB4_DHSocket", "lab4_user", "LabUser@2026".toCharArray()));
    }

    @Test
    void dbConfigLifecycleSetIsReadyAndClear() {
        DbConfig.clear();
        assertFalse(DbConfig.isReady());

        DbConfig.set("127.0.0.1", 14333, "LAB4_DHSocket", "lab4_user", "LabUser@2026".toCharArray());
        assertTrue(DbConfig.isReady());

        DbConfig.clear();
        assertFalse(DbConfig.isReady());
        SQLException ex = assertThrows(SQLException.class, DbConfig::open);
        assertTrue(ex.getMessage().contains("Chưa cấu hình SQL Server"));
    }

    @Test
    void historyDaoTryInsertOfflineAndEmptyModel() {
        DbConfig.clear();
        String msg = HistoryDao.tryInsert("Alice", "GENERATE_KEY", "SUCCESS");
        assertEquals("(Chưa kết nối SQL Server - chưa lưu lịch sử)", msg);

        DefaultTableModel model = HistoryDao.emptyModel();
        assertEquals(5, model.getColumnCount());
        assertEquals("ID", model.getColumnName(0));
        assertEquals("Thời gian", model.getColumnName(1));
        assertEquals("Tác nhân", model.getColumnName(2));
        assertEquals("Thao tác", model.getColumnName(3));
        assertEquals("Kết quả", model.getColumnName(4));
        assertFalse(model.isCellEditable(0, 0));
    }
}
