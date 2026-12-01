# LAB 4: Diffie–Hellman & TCP Socket Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement the complete LAB 4 Java Swing + Maven application (`LAB4_DHSocket`, package `week_04`) following the LAB 4 PDF specification verbatim—covering Diffie–Hellman key exchange (`frm_Alice`, `frm_Bob`), DES encryption (`frm_DESCS`), encrypted TCP Socket CLI & Swing (`socket_Server`, `socket_Client`, `frm_socket_Server`, `frm_socket_Client`), SQL Server audit logging (`03_SQL_SERVER/`, `DbConfig`, `HistoryDao`, `frm_KetNoiSQL`, `frm_LichSu`), and main launcher (`frm_Menu`).

**Architecture:** All source files live under `src/main/java/week_04/` in the workspace root Maven project (`LAB4_DHSocket`), separating cryptographic primitives (`CryptoUtil`), file-based key exchange (`LocalExchange`, `FileTextIO`), TCP framing (`SocketProtocol`, `ServerWorker`), SQL persistence (`DbConfig`, `HistoryDao`), and Swing `JFrame` forms (`frm_*`) built with standard Swing layouts (`GridBagLayout`/`BorderLayout`/`FlowLayout`) matching LAB 3's hand-coded Swing conventions. Every provided class and event handler uses the exact code, variable names, UI titles, and Vietnamese user-facing messages from the LAB 4 guide.

**Tech Stack:** Java 17 (`maven.compiler.release=17`, UTF-8), Java Swing (`javax.swing.*`), Java Cryptography Architecture (JCA: DH 2048-bit, SHA-256, DES/CBC/PKCS5Padding, AES/GCM/NoPadding), Java TCP Sockets (`java.net.*`), Apache Maven 3.9+, Microsoft SQL Server JDBC (`com.microsoft.sqlserver:mssql-jdbc:12.8.1.jre11`), JUnit 5 (`org.junit.jupiter:junit-jupiter:5.10.2`, `test` scope — addition to PDF's `pom.xml` for automated `mvn test` verification, consistent with LAB 3).

**Spec:** LAB 4 PDF (`LAB 4: TRAO ĐỔI KHÓA DIFFIE–HELLMAN VÀ TCP SOCKET`, pages 1–42).

## Global Constraints

- Maven coordinates: `groupId = vn.edu.lab`, `artifactId = LAB4_DHSocket`, `version = 1.0-SNAPSHOT`, `packaging = jar`, `project.build.sourceEncoding = UTF-8`, `maven.compiler.release = 17`, `exec.mainClass = week_04.frm_Menu`.
- Package name: `week_04` for all Java classes and forms (no leftover `week_03` references).
- Exact provided code: use the exact class names, method signatures, constants, SQL schema/queries, UI titles, control variable names, and Vietnamese status/error strings specified in LAB 4 PDF pages 6–41.
- Security invariants: private keys (`KeyPair.getPrivate()`), shared secrets, plaintext messages, and SQL Server passwords (`char[]` in `DbConfig`) MUST NEVER be written to disk (`data_lab4/`) or logged to `dbo.EventHistory`.
- Window close behavior: every child `JFrame` (`frm_KetNoiSQL`, `frm_LichSu`, `frm_Alice`, `frm_Bob`, `frm_DESCS`, `frm_socket_Server`, `frm_socket_Client`) uses `DISPOSE_ON_CLOSE` and `setLocationRelativeTo(null)`; `frm_Menu` uses `EXIT_ON_CLOSE` and `setLocationRelativeTo(null)`.
- Dependency note: LAB 4 PDF page 3 lists only `mssql-jdbc:12.8.1.jre11`. Adding `org.junit.jupiter:junit-jupiter:5.10.2` (`<scope>test</scope>`) enables `mvn test` verification without affecting the packaged runtime JAR (requires user confirmation upon plan review).

## Review Focus

1. **Bob generates keys before `A.pub` exists:** `LocalExchange.loadPublicKey("A.pub")` must throw `IllegalStateException` containing `"Chưa có tệp ..."` and `"Generate trước"`, and `frm_Bob` must log `GENERATE_KEY / FAIL` and display an error dialog rather than crashing.
2. **Alice regenerates keys after Bob generated (`A.pub` / `B.pub` mismatch):** Changing Alice's DH keypair resets `secret`, `txt_secret`, `txt_fingerprint`, and `txt_deskey` on `frm_Alice` so stale keys are never reused, and subsequent shared secrets differ until Bob regenerates.
3. **Invalid/corrupted DES or AES-GCM input & wrong key length:** `CryptoUtil.fromHex`, `decryptDes`, and `decryptAesGcm` must reject non-hex strings, keys != 8 bytes (16 hex chars), invalid Base64, and truncated ciphertexts (< 16 bytes for DES, < 28 bytes for AES-GCM) with descriptive `IllegalArgumentException`s (or `AEADBadTagException` on wrong key/tampered GCM tag).
4. **Oversized socket message (> 16,000 UTF-8 bytes) & port conflict:** `SocketProtocol.Channel.send` must throw `IllegalArgumentException("Thông điệp quá dài (> 16 000 byte).")` before writing; `ServerWorker.start()` must throw immediately when the port is already bound instead of failing silently on the background thread.
5. **SQL Server unconfigured / invalid `DbConfig` parameters:** `DbConfig.set` must reject blank `server`/`database`/`user` or port outside `1..65535`; `HistoryDao.tryInsert` must return `"(Chưa kết nối SQL Server - chưa lưu lịch sử)"` when `!DbConfig.isReady()` so crypto and socket forms remain fully usable offline.

---

### Task 1: Maven Project Scaffold & SQL Server Scripts

**Files:**
- Create: `pom.xml`
- Create: `03_SQL_SERVER/01_Tao_CSDL.sql`
- Create: `03_SQL_SERVER/02_Tao_User_SQL.sql`
- Create: `03_SQL_SERVER/03_Kiem_Tra.sql`
- Modify: `readme.md`

**Interfaces:**
- Produces: Maven project `vn.edu.lab:LAB4_DHSocket:1.0-SNAPSHOT` (`Java 17`, `UTF-8`, `mssql-jdbc:12.8.1.jre11`, `junit-jupiter:5.10.2`), SQL schema `LAB4_DHSocket.dbo.EventHistory`, login/user `lab4_user`.

- [ ] **Step 1: Create `pom.xml` at workspace root**
  Include exact properties and `mssql-jdbc:12.8.1.jre11` from PDF page 3 plus `junit-jupiter:5.10.2` (`<scope>test</scope>`).
- [ ] **Step 2: Create the 3 SQL scripts under `03_SQL_SERVER/`**
  Copy verbatim `01_Tao_CSDL.sql` (page 12), `02_Tao_User_SQL.sql` (page 12), and `03_Kiem_Tra.sql` (page 41).
- [ ] **Step 3: Update `readme.md` for LAB 4**
  Update title, DB/user instructions (`LAB4_DHSocket`, `lab4_user`), `week_04.frm_Menu`, `week_04.socket_Server`, `week_04.socket_Client`, and `mvn test`.
- [ ] **Step 4: Verify Maven builds the empty project**
  Run: `mvn test-compile`
  Expected: `BUILD SUCCESS` with `mssql-jdbc` and `junit-jupiter` resolved.

---

### Task 2: `CryptoUtil` & `LocalExchange` (Diffie–Hellman, SHA-256, DES, AES-GCM, File Exchange)

**Files:**
- Create: `src/main/java/week_04/CryptoUtil.java`
- Create: `src/main/java/week_04/LocalExchange.java`
- Test: `src/test/java/week_04/CryptoUtilAndLocalExchangeTest.java`

**Interfaces:**
- Produces in `week_04.CryptoUtil`:
  - `toHex(byte[] data) -> String`, `fromHex(String hex) -> byte[]`
  - `toBase64(byte[] data) -> String`, `fromBase64(String s) -> byte[]`
  - `generateDhKeyPair() -> KeyPair`, `generateDhKeyPair(PublicKey peer) -> KeyPair`
  - `importPublicKey(byte[] x509) -> PublicKey`, `sharedSecret(PrivateKey mine, PublicKey peer) -> byte[]`
  - `fingerprint(byte[] secret) -> String` (16-char uppercase hex of SHA-256)
  - `deriveDesKey(byte[] secret) -> byte[]` (8 bytes), `deriveAesKey(byte[] secret) -> byte[]` (16 bytes)
  - `encryptDes(String text, String keyHex) -> String`, `decryptDes(String encoded, String keyHex) -> String`
  - `encryptAesGcm(String plain, byte[] aesKey) -> String`, `decryptAesGcm(String encoded, byte[] aesKey) -> String`
- Produces in `week_04.LocalExchange`:
  - `DIR = Path.of("data_lab4")`
  - `path(String name) -> String`
  - `savePublicKey(String name, PublicKey key) -> void`, `loadPublicKey(String name) -> PublicKey`
  - `saveText(String name, String text) -> void`, `loadText(String name) -> String`

- [ ] **Step 1: Write failing unit tests in `src/test/java/week_04/CryptoUtilAndLocalExchangeTest.java`**
  Test cases covering spec + Review Focus items 1–3:
  - `dhKeyAgreementProducesMatchingSecretFingerprintAndKeys`: Alice `generateDhKeyPair()`, Bob `generateDhKeyPair(alicePub)`, verify identical `sharedSecret`, 16-char `fingerprint`, 8-byte `deriveDesKey`, 16-byte `deriveAesKey`.
  - `desRoundTripAndWrongKeyOrCorruptInput`: UTF-8 Vietnamese plaintext round-trips through `encryptDes`/`decryptDes`; wrong key length (`"ABCD"`), non-hex (`"ZZZZ"`), invalid Base64 (`"!!!"`), and short ciphertext (< 16 bytes) throw `IllegalArgumentException`; flipped key byte fails decryption.
  - `aesGcmRoundTripAndTamperedCiphertext`: UTF-8 Vietnamese plaintext round-trips through `encryptAesGcm`/`decryptAesGcm`; short ciphertext (< 28 bytes) throws `IllegalArgumentException`; modified Base64 payload or wrong AES key throws `Exception` (`AEADBadTagException`).
  - `localExchangeMissingFileThrowsHelpfulErrorAndRoundTripsPublicKeyAndText`: deleting temp test files in `data_lab4/` (restoring/cleaning up in `@AfterEach`), verifying `loadPublicKey` on missing file throws `IllegalStateException` containing `"Chưa có tệp"`, and `savePublicKey`/`loadPublicKey` + `saveText`/`loadText` round-trip cleanly.
- [ ] **Step 2: Run test to verify it fails**
  Run: `mvn test -Dtest=CryptoUtilAndLocalExchangeTest`
  Expected: FAIL (`cannot find symbol: class CryptoUtil` / `LocalExchange`).
- [ ] **Step 3: Implement `CryptoUtil.java` and `LocalExchange.java`**
  Use the exact implementations from PDF pages 6–9.
- [ ] **Step 4: Run tests to verify all pass**
  Run: `mvn test -Dtest=CryptoUtilAndLocalExchangeTest`
  Expected: `Tests run: 4, Failures: 0, Errors: 0`.

---

### Task 3: `DbConfig`, `HistoryDao`, and `FileTextIO`

**Files:**
- Create: `src/main/java/week_04/DbConfig.java`
- Create: `src/main/java/week_04/HistoryDao.java`
- Create: `src/main/java/week_04/FileTextIO.java`
- Test: `src/test/java/week_04/DbConfigAndHistoryDaoTest.java`

**Interfaces:**
- Consumes: `DbConfig` (used by `HistoryDao`)
- Produces in `week_04.DbConfig`:
  - `set(String newServer, int newPort, String newDatabase, String newUser, char[] newPassword) -> void`
  - `clear() -> void`, `isReady() -> boolean`, `open() -> Connection`, `test() -> String`
- Produces in `week_04.HistoryDao`:
  - `insert(String actor, String action, String result) -> void`
  - `tryInsert(String actor, String action, String result) -> String`
  - `emptyModel() -> DefaultTableModel` (columns `{"ID", "Thời gian", "Tác nhân", "Thao tác", "Kết quả"}`, non-editable)
  - `loadLatest(int top) -> DefaultTableModel`
- Produces in `week_04.FileTextIO`:
  - `openText(JFrame parent, JTextArea target) -> String`
  - `saveText(JFrame parent, JTextArea source, String defaultName) -> String`
  - `openString(JFrame parent) -> String`
  - `saveString(JFrame parent, String content, String defaultName) -> String`

- [ ] **Step 1: Write failing unit tests in `src/test/java/week_04/DbConfigAndHistoryDaoTest.java`**
  Test cases covering spec + Review Focus item 5:
  - `dbConfigRejectsBlankFieldsAndInvalidPort`: `DbConfig.set("", 14333, "DB", "u", "p".toCharArray())` and `DbConfig.set("127.0.0.1", 0, "DB", "u", "p".toCharArray())` and port `65536` throw `IllegalArgumentException`.
  - `dbConfigLifecycleSetIsReadyAndClear`: `set(...)` sets `isReady() == true`; `clear()` resets `isReady() == false` and `open()` throws `SQLException` containing `"Chưa cấu hình SQL Server"`.
  - `historyDaoTryInsertOfflineAndEmptyModel`: with `DbConfig.clear()`, `HistoryDao.tryInsert("Alice", "GENERATE_KEY", "SUCCESS")` returns `"(Chưa kết nối SQL Server - chưa lưu lịch sử)"`; `emptyModel()` has 5 columns and `isCellEditable(0, 0) == false`.
- [ ] **Step 2: Run test to verify it fails**
  Run: `mvn test -Dtest=DbConfigAndHistoryDaoTest`
  Expected: FAIL (`cannot find symbol: class DbConfig` / `HistoryDao`).
- [ ] **Step 3: Implement `DbConfig.java`, `HistoryDao.java`, and `FileTextIO.java`**
  Use the exact implementations from PDF pages 9–11 and 13–15.
- [ ] **Step 4: Run tests to verify all pass**
  Run: `mvn test -Dtest=DbConfigAndHistoryDaoTest`
  Expected: `Tests run: 3, Failures: 0, Errors: 0`.

---

### Task 4: `SocketProtocol`, `ServerWorker`, CLI `socket_Server`, and `socket_Client`

**Files:**
- Create: `src/main/java/week_04/SocketProtocol.java`
- Create: `src/main/java/week_04/ServerWorker.java`
- Create: `src/main/java/week_04/socket_Server.java`
- Create: `src/main/java/week_04/socket_Client.java`
- Test: `src/test/java/week_04/SocketProtocolAndServerWorkerTest.java`

**Interfaces:**
- Consumes: `CryptoUtil`, `HistoryDao`
- Produces in `week_04.SocketProtocol`:
  - `DEFAULT_PORT = 12345`
  - `Channel`: `public String lastCiphertext`, `send(String message) -> String`, `receive() -> String`, `keyFingerprint() -> String`, `close() -> void`
  - `server(Socket socket) -> Channel`, `client(Socket socket) -> Channel`
- Produces in `week_04.ServerWorker`:
  - `ServerWorker(int port, Consumer<String> log)`
  - `start() -> void`, `stop() -> void`, `isRunning() -> boolean`
- Produces CLI entrypoints: `socket_Server.main(String[])`, `socket_Client.main(String[])`

- [ ] **Step 1: Write failing tests in `src/test/java/week_04/SocketProtocolAndServerWorkerTest.java`**
  Test cases covering spec + Review Focus item 4:
  - `socketProtocolHandshakeAndEncryptedMessageExchange`: bind ephemeral `new ServerSocket(0)`, connect client on loopback, run `SocketProtocol.server` and `SocketProtocol.client` on virtual/worker thread, assert matching `keyFingerprint()`, send UTF-8 Vietnamese message `"Xin chào Lab 4 ✓"`, assert server `receive()` returns identical plaintext and populates non-empty `lastCiphertext` different from plaintext; close client and assert server `receive()` throws `EOFException`.
  - `sendRejectsMessageOver16000Bytes`: on an established `Channel`, calling `send("a".repeat(16001))` throws `IllegalArgumentException("Thông điệp quá dài (> 16 000 byte).")`.
  - `serverWorkerStartStopLogAndPortConflict`: start `ServerWorker` on free port (e.g. find free port or `0`? Note `ServerWorker` stores `port` as `int`, so pick an available port via `ServerSocket(0)` closed right before or bind a second `ServerWorker` on the same active port), verify `isRunning() == true`, send message via `SocketProtocol.client`, verify `log` receives `"Ciphertext: "` and `"Plaintext : "`, verify second `ServerWorker` on same bound port throws `Exception` in `start()`, then `stop()` stops cleanly.
- [ ] **Step 2: Run test to verify it fails**
  Run: `mvn test -Dtest=SocketProtocolAndServerWorkerTest`
  Expected: FAIL (`cannot find symbol: class SocketProtocol` / `ServerWorker`).
- [ ] **Step 3: Implement `SocketProtocol.java`, `socket_Server.java`, `socket_Client.java`, and `ServerWorker.java`**
  Use the exact implementations from PDF pages 29–34.
- [ ] **Step 4: Run tests to verify all pass**
  Run: `mvn test -Dtest=SocketProtocolAndServerWorkerTest`
  Expected: `Tests run: 3, Failures: 0, Errors: 0`.

---

### Task 5: SQL Server Swing Forms (`frm_KetNoiSQL`, `frm_LichSu`)

**Files:**
- Create: `src/main/java/week_04/frm_KetNoiSQL.java`
- Create: `src/main/java/week_04/frm_LichSu.java`

**Interfaces:**
- Consumes: `DbConfig`, `HistoryDao`
- Produces: `new frm_KetNoiSQL()` and `new frm_LichSu()` (`JFrame` subclasses with `DISPOSE_ON_CLOSE` and `setLocationRelativeTo(null)`).

- [ ] **Step 1: Implement `frm_KetNoiSQL.java`**
  Controls per Table 4.3 (page 15): `txt_server` (`127.0.0.1`), `txt_port` (`14333`), `txt_database` (`LAB4_DHSocket`), `txt_user` (`lab4_user`), `txt_password`, `btn_test` (`Test Connection`), `btn_history` (`Xem lịch sử`), `lbl_status` (`Chưa kết nối.`). Event bodies exact from pages 16 & 18.
- [ ] **Step 2: Implement `frm_LichSu.java`**
  Controls per Table 4.4 (page 17): `tbl_history`, `btn_refresh` (`Tải lại`), `lbl_status` (`Đang tải...`). Constructor sets `HistoryDao.emptyModel()` and calls `loadData()`. `loadData()` & `btn_refreshActionPerformed` exact from pages 17–18.
- [ ] **Step 3: Verify compilation**
  Run: `mvn compile`
  Expected: `BUILD SUCCESS`.

---

### Task 6: Bài 4.1 Swing Forms (`frm_Alice`, `frm_Bob`, `frm_DESCS`)

**Files:**
- Create: `src/main/java/week_04/frm_Alice.java`
- Create: `src/main/java/week_04/frm_Bob.java`
- Create: `src/main/java/week_04/frm_DESCS.java`

**Interfaces:**
- Consumes: `CryptoUtil`, `LocalExchange`, `FileTextIO`, `HistoryDao`
- Produces: `new frm_Alice()`, `new frm_Bob()`, `new frm_DESCS()` (`JFrame` subclasses with `DISPOSE_ON_CLOSE` and `setLocationRelativeTo(null)`).

- [ ] **Step 1: Implement `frm_Alice.java`**
  Controls per Table 4.5 (pages 18–19): `btn_generate` (`Alice's Key Generate`), `txt_mykey` (`editable=false, lineWrap=true, rows=2`), `btn_display` (`Bob's Key Display`), `txt_peerkey`, `btn_secret` (`Make Secret Key`), `txt_secret`, `txt_fingerprint` (`editable=false`), `btn_encryptkey` (`Encrypt Secret Key`), `txt_deskey` (`editable=false`), `lbl_status` (`Sẵn sàng.`), plus note labels (`→ lưu data_lab4\A.pub`, `← đọc data_lab4\B.pub`, `(so sánh với form bên kia: phải giống nhau)`, `→ tạo khóa DES, lưu data_lab4\A.txt`). Fields and 4 event handlers exact from pages 20–21.
- [ ] **Step 2: Implement `frm_Bob.java`**
  Same layout/variable names as `frm_Alice`, updated per Table on pages 21–22 (`BOB - TRAO ĐỔI KHÓA DIFFIE-HELLMAN`, `Bob's Key Generate`, `Alice's Key Display`, `B.pub`/`A.pub`/`B.txt` labels) and exact 4 event handlers from pages 22–23.
- [ ] **Step 3: Implement `frm_DESCS.java`**
  Controls per Table 4.6 (page 25): `txt_key`, `btn_alicekey` (`Open Alice's Key`), `btn_bobkey` (`Open Bob's Key`), `txt_plaintext`, `txt_ciphertext`, `btn_encrypt` (`Encrypt`), `btn_decrypt` (`Decrypt`), `btn_save` (`Save to File`), `btn_open` (`Open File`), `lbl_status` (`Bấm Open Alice's Key hoặc Open Bob's Key.`). Exact 6 event handlers from pages 26–27.
- [ ] **Step 4: Verify compilation**
  Run: `mvn compile`
  Expected: `BUILD SUCCESS`.

---

### Task 7: Bài 4.2 Swing Forms & Main Menu (`frm_socket_Server`, `frm_socket_Client`, `frm_Menu`)

**Files:**
- Create: `src/main/java/week_04/frm_socket_Server.java`
- Create: `src/main/java/week_04/frm_socket_Client.java`
- Create: `src/main/java/week_04/frm_Menu.java`
- Test: `src/test/java/week_04/FormsSmokeTest.java`

**Interfaces:**
- Consumes: `ServerWorker`, `SocketProtocol`, `HistoryDao`, `frm_Alice`, `frm_Bob`, `frm_DESCS`, `frm_socket_Server`, `frm_socket_Client`, `frm_KetNoiSQL`, `frm_LichSu`
- Produces: `frm_Menu.main(String[])` (configured in `pom.xml` `<exec.mainClass>week_04.frm_Menu</exec.mainClass>`).

- [ ] **Step 1: Implement `frm_socket_Server.java`**
  Controls per Table 4.8 (page 34): `txt_port` (`12345`), `btn_start`, `btn_stop` (initially disabled in constructor), `txt_log` (`editable=false, lineWrap=true`), `lbl_status` (`Server chưa chạy.`). Exact `log(String)` and `btn_start`/`btn_stop` handlers from pages 35–36.
- [ ] **Step 2: Implement `frm_socket_Client.java`**
  Controls per Table 4.9 (page 36): `txt_host` (`127.0.0.1`), `txt_port` (`12345`), `btn_connect`, `btn_disconnect` (initially disabled), `txt_message`, `btn_send` (initially disabled), `txt_log` (`editable=false, lineWrap=true`), `lbl_status` (`Chưa kết nối.`). Exact 3 event handlers from page 38.
- [ ] **Step 3: Implement `frm_Menu.java`**
  Controls per Table 4.10 (page 40): `EXIT_ON_CLOSE`, `btn_alice` (`4.1 Alice`), `btn_bob` (`4.1 Bob`), `btn_descs` (`4.1 DESCS`), `btn_server` (`4.2 Socket Server`), `btn_client` (`4.2 Socket Client`), `btn_sql` (`Kết nối SQL Server`), `btn_history` (`Xem lịch sử`), `main(String[] args)` launching `frm_Menu` on EDT. Exact 7 event handlers from page 41.
- [ ] **Step 4: Write Swing form instantiation smoke test (skipped cleanly if headless)**
  In `src/test/java/week_04/FormsSmokeTest.java`, guard with `Assumptions.assumeFalse(GraphicsEnvironment.isHeadless())` and construct + dispose all 8 forms (`frm_Menu`, `frm_KetNoiSQL`, `frm_LichSu`, `frm_Alice`, `frm_Bob`, `frm_DESCS`, `frm_socket_Server`, `frm_socket_Client`) on EDT via `SwingUtilities.invokeAndWait`, asserting exact titles and `defaultCloseOperation` (`EXIT_ON_CLOSE` for `frm_Menu`, `DISPOSE_ON_CLOSE` for the other 7).
- [ ] **Step 5: Run full test suite & package build**
  Run: `mvn clean test`
  Expected: `BUILD SUCCESS`, all unit tests and GUI smoke test pass.

---

### Task 8: End-to-End Verification (SQL Server, CLI Socket, GUI Workflow)

**Files:**
- Modify/Verify: none (runtime verification of built artifact and database if SQL Server `MSSQL$SQLEXPRESS` is reachable)

- [ ] **Step 1: Verify CLI Socket Server & Client (`socket_Server` + `socket_Client`)**
  Run `socket_Server` and pipe `"Hello Server\nXin chao Lab 4\nexit\n"` into `socket_Client` via Maven/Java; verify matching AES key fingerprints and identical decrypted plaintext on Server output.
- [ ] **Step 2: Optional SQL Server setup & verification (if SSMS / `sqlcmd` / local SQL Express port 14333 is configured)**
  Check if SQL Server listens on `14333` and `sqlcmd` is available; if yes, execute `01_Tao_CSDL.sql`, `02_Tao_User_SQL.sql`, verify `DbConfig.test()` + `HistoryDao.insert`/`loadLatest` + `03_Kiem_Tra.sql`; if not configured on port `14333`, report exact manual SSMS step for the user.
- [ ] **Step 3: Launch `frm_Menu` to confirm GUI opens cleanly**
  Run `mvn exec:java` briefly or verify GUI opens without exceptions.
