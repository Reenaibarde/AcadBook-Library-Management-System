import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import java.io.*;
import java.security.SecureRandom;

/*
 * AcadBook - Library Borrowing Management System
 * OOP: Encapsulation, Inheritance, Polymorphism, Abstraction
 * Default login: admin / admin123
 *
 * ONE FILE: LoginBgData (the embedded background image) is now at the
 * bottom of this file, so no extra file is needed.
 * Compile:  javac AcadBook.java
 * Run:      java AcadBook
 */

public class AcadBook {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new LoginFrame().setVisible(true));
    }
}

// ---------------------------------------------------------------------
//  OOP MODEL: ABSTRACTION + INHERITANCE + POLYMORPHISM
// ---------------------------------------------------------------------

interface Borrowable {
    boolean borrow();
    boolean giveBack();
}

// Abstract parent: shared data + shared behavior (borrow/giveBack),
// and abstract methods that every subclass MUST define itself.
abstract class LibraryItem implements Serializable, Borrowable {
    private final String id;
    private String title;
    private String author;
    private String category;
    private boolean borrowed;

    protected LibraryItem(String id, String title,
            String author, String category) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.borrowed = false;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public boolean isBorrowed() { return borrowed; }
    protected void setBorrowed(boolean borrowed) {
        this.borrowed = borrowed;
    }

    // inherited by Book, Magazine and Thesis
    @Override
    public boolean borrow() {
        if (borrowed) return false;
        borrowed = true;
        return true;
    }

    @Override
    public boolean giveBack() {
        if (!borrowed) return false;
        borrowed = false;
        return true;
    }

    // abstraction: each subclass must provide its own version
    public abstract String getItemType();
    public abstract String getIdPrefix();
    public abstract int getLoanPeriod();
    public abstract double getFinePerDay();
    public abstract String[] getExtraLabels();
    public abstract String[] getExtraValues();
    public abstract void setExtraValues(String[] values);

    // default behavior, subclasses MAY override
    public double computeFine(long daysLate) {
        return daysLate <= 0 ? 0 : daysLate * getFinePerDay();
    }

    public String getDetails() {
        return String.join(" | ", getExtraValues());
    }

    @Override
    public String toString() {
        return id + " - " + title + " [" + getItemType() + ", "
                + getLoanPeriod() + " days]";
    }
}

class Book extends LibraryItem {
    private String isbn;
    private String publisher;

    public Book(String id, String title, String author,
            String category, String isbn, String publisher) {
        super(id, title, author, category);
        this.isbn = isbn;
        this.publisher = publisher;
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    @Override public String getItemType() { return "Book"; }
    @Override public String getIdPrefix() { return "BK"; }
    @Override public int getLoanPeriod() { return 7; }
    @Override public double getFinePerDay() { return 5.0; }

    @Override public String[] getExtraLabels() {
        return new String[]{"ISBN", "Publisher"};
    }

    @Override public String[] getExtraValues() {
        return new String[]{isbn, publisher};
    }

    @Override public void setExtraValues(String[] v) {
        isbn = v[0];
        publisher = v[1];
    }
}

class Magazine extends LibraryItem {
    private String issue;
    private String publisher;

    public Magazine(String id, String title, String author,
            String category, String issue, String publisher) {
        super(id, title, author, category);
        this.issue = issue;
        this.publisher = publisher;
    }

    public String getIssue() { return issue; }
    public String getPublisher() { return publisher; }

    @Override public String getItemType() { return "Magazine"; }
    @Override public String getIdPrefix() { return "MG"; }
    @Override public int getLoanPeriod() { return 3; }
    @Override public double getFinePerDay() { return 10.0; }

    @Override public String[] getExtraLabels() {
        return new String[]{"Issue", "Publisher"};
    }

    @Override public String[] getExtraValues() {
        return new String[]{issue, publisher};
    }

    @Override public void setExtraValues(String[] v) {
        issue = v[0];
        publisher = v[1];
    }

    @Override
    public String getDetails() {              // overridden
        return "Issue " + issue + " | " + publisher;
    }
}

class Thesis extends LibraryItem {
    private String adviser;
    private String year;

    public Thesis(String id, String title, String author,
            String category, String adviser, String year) {
        super(id, title, author, category);
        this.adviser = adviser;
        this.year = year;
    }

    public String getAdviser() { return adviser; }
    public String getYear() { return year; }

    @Override public String getItemType() { return "Thesis"; }
    @Override public String getIdPrefix() { return "TH"; }
    @Override public int getLoanPeriod() { return 2; }
    @Override public double getFinePerDay() { return 20.0; }

    @Override public String[] getExtraLabels() {
        return new String[]{"Adviser", "Year"};
    }

    @Override public String[] getExtraValues() {
        return new String[]{adviser, year};
    }

    @Override public void setExtraValues(String[] v) {
        adviser = v[0];
        year = v[1];
    }

    @Override
    public double computeFine(long daysLate) {   // overridden rule
        if (daysLate <= 0) return 0;
        return super.computeFine(daysLate) + 50.0; // flat penalty
    }

    @Override
    public String getDetails() {                 // overridden
        return "Adviser: " + adviser + " | " + year;
    }
}

// Creates the right subclass; callers only deal with LibraryItem
class ItemFactory {
    static final String[] TYPES = {"Book", "Magazine", "Thesis"};

    static LibraryItem create(String type, String id, String title,
            String author, String category) {
        switch (type) {
            case "Magazine":
                return new Magazine(id, title, author, category, "", "");
            case "Thesis":
                return new Thesis(id, title, author, category, "", "");
            default:
                return new Book(id, title, author, category, "", "");
        }
    }
}

class Borrower implements Serializable {
    private final String borrowerId;
    private String fullName;
    private String course;
    private String yearLevel;
    private String contact;

    public Borrower(String borrowerId, String fullName,
            String course, String yearLevel, String contact) {
        this.borrowerId = borrowerId;
        this.fullName = fullName;
        this.course = course;
        this.yearLevel = yearLevel;
        this.contact = contact;
    }

    public String getBorrowerId() { return borrowerId; }
    public String getFullName() { return fullName; }
    public void setFullName(String v) { fullName = v; }
    public String getCourse() { return course; }
    public void setCourse(String v) { course = v; }
    public String getYearLevel() { return yearLevel; }
    public void setYearLevel(String v) { yearLevel = v; }
    public String getContact() { return contact; }
    public void setContact(String v) { contact = v; }

    @Override
    public String toString() {
        return borrowerId + " - " + fullName;
    }
}

class Loan implements Serializable {
    private final String loanId;
    private final LibraryItem item;
    private final Borrower borrower;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(String loanId, LibraryItem item, Borrower borrower) {
        this.loanId = loanId;
        this.item = item;
        this.borrower = borrower;
        this.borrowDate = LocalDate.now();
        // polymorphic: 7 / 3 / 2 days depending on the real object
        this.dueDate = borrowDate.plusDays(item.getLoanPeriod());
    }
    public String getLoanId() { return loanId; }
    public LibraryItem getItem() { return item; }
    public Borrower getBorrower() { return borrower; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public boolean isReturned() { return returnDate != null; }
    public void markReturned() { returnDate = LocalDate.now(); }

    public long getDaysLate() {
        LocalDate end = isReturned() ? returnDate : LocalDate.now();
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, end));
    }

    // polymorphic: Book / Magazine / Thesis compute differently
    public double getFine() {
        return item.computeFine(getDaysLate());
    }

    public String getStatus() {
        if (isReturned()) return "Returned";
        return LocalDate.now().isAfter(dueDate)
                ? "Overdue" : "Borrowed";
    }
}

class LibraryData implements Serializable {
    final List<LibraryItem> items = new ArrayList<>();
    final List<Borrower> borrowers = new ArrayList<>();
    final List<Loan> loans = new ArrayList<>();

    private int itemSequence = 6;
    private int borrowerSequence = 3;
    private int loanSequence = 1;

    LibraryData() {
        File saved = new File("acadbook-data.ser");

        if (saved.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(
                    new FileInputStream(saved))) {

                LibraryData old = (LibraryData) in.readObject();
                items.addAll(old.items);
                borrowers.addAll(old.borrowers);
                loans.addAll(old.loans);

                itemSequence = old.itemSequence;
                borrowerSequence = old.borrowerSequence;
                loanSequence = old.loanSequence;
                return;

            } catch (Exception ex) {
                System.err.println("Could not load data: "
                        + ex.getMessage());
            }
        }

        items.add(new Book("BK-001", "Noli Me Tangere",
                "Jose Rizal", "Filipino Literature",
                "9789710000001", "National Book Store"));

        items.add(new Book("BK-002",
                "Introduction to Java Programming",
                "Y. Daniel Liang", "Information Technology",
                "9780130000002", "Pearson"));

        items.add(new Book("BK-003", "Discrete Mathematics",
                "Kenneth Rosen", "Mathematics",
                "9780070000003", "McGraw-Hill"));

        items.add(new Magazine("MG-004",
                "National Geographic Philippines",
                "Various Authors", "Science",
                "Vol. 12 No. 5", "NatGeo Media"));

        items.add(new Thesis("TH-005",
                "Library Automation for Rural Schools",
                "Maria Dela Cruz", "Information Technology",
                "Prof. Juan Cruz", "2024"));

        borrowers.add(new Borrower("ST-001", "Alex Reyes",
                "BSIT", "2nd Year", "09123456789"));

        borrowers.add(new Borrower("ST-002", "Jamie Santos",
                "BSCS", "1st Year", "09987654321"));
    }

    void save() {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream("acadbook-data.ser"))) {
            out.writeObject(this);
        } catch (IOException ex) {
            System.err.println("Could not save data: "
                    + ex.getMessage());
        }
    }

    String nextItemId(String prefix) {
        return String.format("%s-%03d", prefix, itemSequence++);
    }

    String nextBorrowerId() {
        return String.format("ST-%03d", borrowerSequence++);
    }

    String nextLoanId() {
        return String.format("LN-%03d", loanSequence++);
    }

    long availableItems() {
        return items.stream().filter(b -> !b.isBorrowed()).count();
    }

    long borrowedItems() {
        return items.stream().filter(LibraryItem::isBorrowed).count();
    }

    long overdueLoans() {
        return loans.stream()
                .filter(l -> "Overdue".equals(l.getStatus())).count();
    }
}

class Theme {
    static final Color NAVY = new Color(15, 10, 42);
    static final Color SIDEBAR = new Color(35, 17, 83);
    static final Color PURPLE = new Color(111, 54, 220);
    static final Color VIOLET = new Color(151, 102, 255);
    static final Color LAVENDER = new Color(242, 236, 255);
    static final Color BG = new Color(248, 246, 253);
    static final Color TEXT = new Color(244, 238, 255);
    static final Color MUTED = new Color(206, 186, 238);
    static final Color WHITE = Color.WHITE;

    // dark glass look (same as the login page)
    static final Color FIELD = new Color(62, 22, 118);
    static final Color TABLE_ROW = new Color(38, 14, 88);
    static final Color TABLE_ALT = new Color(46, 18, 102);
    static final Color TABLE_HOVER = new Color(78, 30, 146);
    static final Color TABLE_SEL = new Color(150, 45, 195);
    static final Color TABLE_HEAD = new Color(70, 22, 130);

    static Font font(float size, boolean bold) {
        return AuthUI.font(bold ? Font.BOLD : Font.PLAIN, size);
    }

    static JButton button(String text) {
        AnimButton b = new AnimButton(text, AuthUI.MAGENTA,
                AuthUI.MAGENTA_HOVER, new Color(50, 10, 90));
        b.setFont(font(14, true));
        b.setBorder(new EmptyBorder(10, 18, 10, 18));
        return b;
    }

    static JTextField field(int columns) {
        JTextField f = new JTextField(columns);
        f.setFont(AuthUI.font(Font.PLAIN, 14));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setBackground(FIELD);
        f.setSelectionColor(new Color(224, 48, 255, 140));
        f.setSelectedTextColor(Color.WHITE);
        f.setBorder(new CompoundBorder(
                new LineBorder(AuthUI.BORDER, 1),
                new EmptyBorder(8, 10, 8, 10)));
        return f;
    }

    static JLabel comboLabel(String text, boolean selected) {
        JLabel l = new JLabel(text);
        l.setOpaque(true);
        l.setFont(AuthUI.font(Font.PLAIN, 14));
        l.setBorder(new EmptyBorder(4, 8, 4, 8));
        l.setForeground(Color.WHITE);
        l.setBackground(selected ? TABLE_SEL : FIELD);
        return l;
    }

    // Dark purple dialogs (JOptionPane) while the admin page is open
    private static final Map<String, Object> savedUI = new HashMap<>();

    static void dialogs(boolean on) {
        if (!on) {
            for (Map.Entry<String, Object> e : savedUI.entrySet())
                UIManager.put(e.getKey(), e.getValue());
            savedUI.clear();
            return;
        }

        Color dark = new Color(40, 14, 92);
        Color sel = TABLE_SEL;
        Font f = AuthUI.font(Font.PLAIN, 14);

        Object[] kv = {
            "OptionPane.background", dark,
            "OptionPane.foreground", Color.WHITE,
            "OptionPane.messageForeground", Color.WHITE,
            "OptionPane.messageFont", f,
            "OptionPane.buttonFont", f,
            "Panel.background", dark,
            "Label.foreground", Color.WHITE,
            "Button.background", new Color(86, 30, 150),
            "Button.foreground", Color.WHITE,
            "Button.font", f,
            "ComboBox.background", FIELD,
            "ComboBox.foreground", Color.WHITE,
            "ComboBox.selectionBackground", sel,
            "ComboBox.selectionForeground", Color.WHITE,
            "List.background", FIELD,
            "List.foreground", Color.WHITE,
            "List.selectionBackground", sel,
            "List.selectionForeground", Color.WHITE
        };

        for (int i = 0; i < kv.length; i += 2) {
            String k = (String) kv[i];
            if (!savedUI.containsKey(k)) savedUI.put(k, UIManager.get(k));
            UIManager.put(k, kv[i + 1]);
        }
    }
}

// ---------------------------------------------------------------------
//  ANIMATION HELPERS
// ---------------------------------------------------------------------

final class Anim {

    private Anim() { }

    static float clamp(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    static float easeOut(float t) {
        float u = 1f - clamp(t);
        return 1f - u * u * u;
    }

    static AlphaComposite alpha(float a) {
        return AlphaComposite.SrcOver.derive(clamp(a));
    }

    static Color lerp(Color a, Color b, float t) {
        t = clamp(t);
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t),
                Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
    }
}

// Buttons: smooth color fade on hover, small press-down effect
class AnimButton extends JButton {

    private final Color base, over;
    private float amt;
    private boolean hover, down;

    private final javax.swing.Timer fade = new javax.swing.Timer(15, null);

    AnimButton(String text, Color base, Color over, Color fg) {
        super(text);
        this.base = base;
        this.over = over;

        setForeground(fg);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        fade.addActionListener(e -> {
            float target = hover ? 1f : 0f;
            amt += (target - amt) * 0.30f;
            if (Math.abs(target - amt) < 0.02f) {
                amt = target;
                fade.stop();
            }
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                fade.start();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                down = false;
                fade.start();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                down = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                down = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setColor(Anim.lerp(base, over, amt));
        g.fillRect(0, 0, getWidth(), getHeight());

        // soft glow line at the bottom while hovered
        if (amt > 0.01f) {
            g.setColor(new Color(255, 255, 255, Math.round(70 * amt)));
            g.fillRect(0, getHeight() - 2, getWidth(), 2);
        }

        if (down) g.translate(0, 1);
        super.paintComponent(g);
        g.dispose();
    }
}

class AdminAccount implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String username;
    private String password;
    private String recoveryCode;   // used by "Forgot password?"

    AdminAccount(String username, String password) {
        this.username = username;
        this.password = password;
    }

    String getUsername() { return username; }

    boolean passwordMatches(String value) {
        return password.equals(value);
    }

    void setPassword(String value) { password = value; }

    boolean hasRecoveryCode() { return recoveryCode != null; }
    void setRecoveryCode(String code) { recoveryCode = code; }

    boolean recoveryCodeMatches(String value) {
        return recoveryCode != null && value != null
                && recoveryCode.equalsIgnoreCase(value.trim());
    }
}

class AdminStore implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String FILE_NAME = "acadbook-admins.ser";

    private final List<AdminAccount> accounts = new ArrayList<>();

    AdminStore() {
        File file = new File(FILE_NAME);

        if (file.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(
                    new FileInputStream(file))) {
                AdminStore saved = (AdminStore) in.readObject();
                accounts.addAll(saved.accounts);
            } catch (Exception ex) {
                System.err.println("Could not load admin accounts: "
                        + ex.getMessage());
            }
        }

        if (accounts.isEmpty()) {
            accounts.add(new AdminAccount("admin", "admin123"));
            save();
        }
    }

    boolean authenticate(String username, String password) {
        for (AdminAccount account : accounts) {
            if (account.getUsername().equalsIgnoreCase(username)
                    && account.passwordMatches(password)) {
                return true;
            }
        }
        return false;
    }

    boolean usernameExists(String username) {
        for (AdminAccount account : accounts) {
            if (account.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    private AdminAccount find(String username) {
        if (username == null) return null;
        for (AdminAccount account : accounts) {
            if (account.getUsername().equalsIgnoreCase(username.trim())) {
                return account;
            }
        }
        return null;
    }

    // creates the account and returns its recovery code (null if taken)
    String register(String username, String password) {
        if (usernameExists(username)) return null;
        AdminAccount account = new AdminAccount(username, password);
        String code = newCode();
        account.setRecoveryCode(code);
        accounts.add(account);
        save();
        return code;
    }

    // ---------- forgot password (works offline, no email needed) ----------

    boolean needsRecoveryCode(String username) {
        AdminAccount a = find(username);
        return a != null && !a.hasRecoveryCode();
    }

    // makes a NEW recovery code (the old one stops working)
    String issueRecoveryCode(String username) {
        AdminAccount a = find(username);
        if (a == null) return null;
        String code = newCode();
        a.setRecoveryCode(code);
        save();
        return code;
    }

    // true if username + recovery code match, then sets the new password
    boolean resetPassword(String username, String code,
                          String newPassword) {
        AdminAccount a = find(username);
        if (a == null || !a.recoveryCodeMatches(code)) return false;
        a.setPassword(newPassword);
        save();
        return true;
    }

    private static String newCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // no 0/O/1/I
        SecureRandom rnd = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            if (i == 4) sb.append('-');
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private void save() {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(FILE_NAME))) {
            out.writeObject(this);
        } catch (IOException ex) {
            System.err.println("Could not save admin accounts: "
                    + ex.getMessage());
        }
    }
}
// =====================================================================
//  LOGIN + REGISTER  (glass card design)
// =====================================================================

class LoginFrame extends JFrame {

    private final AdminStore adminStore;

    private final HintField username = new HintField("User Name");
    private final PasswordBox password = new PasswordBox("Password");
    private final FlatCheck remember = new FlatCheck("Remember me");

    private final java.util.prefs.Preferences prefs =
            java.util.prefs.Preferences.userNodeForPackage(
                    LoginFrame.class);

    LoginFrame() {
        this(new AdminStore(), null, null);
    }

    LoginFrame(AdminStore store, String prefillUser,
               Rectangle bounds) {

        this.adminStore = store;

        setTitle("AcadBook | Sign in");
        setSize(1150, 760);
        setMinimumSize(new Dimension(900, 650));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        if (bounds != null) setBounds(bounds);
        else setLocationRelativeTo(null);

        String saved = prefs.get("savedUsername", "");

        if (prefillUser != null) username.setText(prefillUser);
        else username.setText(saved);

        remember.setSelected(!saved.isEmpty());

        // ---------- CARD ----------

        GlassCard card = new GlassCard(418, 340, 60);

        card.add(username);
        card.add(Box.createVerticalStrut(15));
        card.add(password);
        card.add(Box.createVerticalStrut(12));

        JPanel options = AuthUI.row(22);

        JButton forgot = new LinkButton("Forgot password?",
                Color.WHITE, AuthUI.MAGENTA_HOVER, Font.PLAIN, 12);
        forgot.addActionListener(e -> showForgotPassword());

        options.add(remember, BorderLayout.WEST);
        options.add(forgot, BorderLayout.EAST);
        card.add(options);

        card.add(Box.createVerticalStrut(25));

        FlatButton signIn = AuthUI.primary("Sign In");
        signIn.addActionListener(e -> signIn());
        card.add(signIn);

        card.add(Box.createVerticalStrut(20));

        JButton signUp = new LinkButton("Sign Up",
                AuthUI.MAGENTA, AuthUI.MAGENTA_HOVER, Font.BOLD, 13);
        signUp.addActionListener(e -> openRegister());

        card.add(AuthUI.textWithLink("Don't have an account?", signUp));

        setContentPane(AuthUI.screen("Sign in to continue", card));
        getRootPane().setDefaultButton(signIn);
    }

    private void openRegister() {
        new RegisterFrame(adminStore, getBounds()).setVisible(true);
        dispose();
    }

    // LOGIN VALIDATION

    private void signIn() {

        String user = username.getText().trim();
        String pass = password.getPasswordText();

        if (user.isEmpty() || pass.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please enter your username and password.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        if (adminStore.authenticate(user, pass)) {

            if (remember.isSelected()) {
                prefs.put("savedUsername", user);
            } else {
                prefs.remove("savedUsername");
            }

            // accounts made before this feature get a recovery code now
            if (adminStore.needsRecoveryCode(user)) {
                AuthUI.showRecoveryCode(this,
                        adminStore.issueRecoveryCode(user));
            }

            dispose();

            new MainFrame(new LibraryData()).setVisible(true);

        } else {

            JOptionPane.showMessageDialog(this,
                    "Incorrect username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);

            password.clear();
        }
    }

    // FORGOT PASSWORD (username + recovery code -> new password)

    private void showForgotPassword() {

        JTextField user = new JTextField(username.getText().trim(), 18);
        JTextField code = new JTextField(18);
        JPasswordField pass = new JPasswordField(18);
        JPasswordField conf = new JPasswordField(18);

        Object[] form = {
                "Username", user,
                "Recovery code (e.g. K7M2-9QXA)", code,
                "New password (6+ characters)", pass,
                "Confirm new password", conf
        };

        if (JOptionPane.showConfirmDialog(this, form,
                "Reset Password", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        String u = user.getText().trim();
        String c = code.getText().trim();
        String p1 = new String(pass.getPassword());
        String p2 = new String(conf.getPassword());

        if (u.isEmpty() || c.isEmpty() || p1.isEmpty()) {
            forgotWarn("Please complete all fields.");
            return;
        }
        if (p1.length() < 6) {
            forgotWarn("Password must be at least 6 characters.");
            return;
        }
        if (!p1.equals(p2)) {
            forgotWarn("Passwords do not match.");
            return;
        }

        if (!adminStore.resetPassword(u, c, p1)) {
            forgotWarn("Username or recovery code is incorrect.");
            return;
        }

        // the used code is replaced by a fresh one
        String fresh = adminStore.issueRecoveryCode(u);
        JOptionPane.showMessageDialog(this,
                "Password reset successfully. You can now sign in.",
                "Password Reset", JOptionPane.INFORMATION_MESSAGE);
        AuthUI.showRecoveryCode(this, fresh);

        username.setText(u);
        password.clear();
    }

    private void forgotWarn(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Password Recovery", JOptionPane.WARNING_MESSAGE);
    }
}

// ---------------------------------------------------------------------
//  REGISTER PAGE (same design as login)
// ---------------------------------------------------------------------

class RegisterFrame extends JFrame {

    private final AdminStore adminStore;

    private final HintField username = new HintField("User Name");
    private final PasswordBox password = new PasswordBox("Password");
    private final PasswordBox confirm =
            new PasswordBox("Confirm Password");

    RegisterFrame(AdminStore store, Rectangle bounds) {

        this.adminStore = store;

        setTitle("AcadBook | Create admin account");
        setSize(1150, 760);
        setMinimumSize(new Dimension(900, 650));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        if (bounds != null) setBounds(bounds);
        else setLocationRelativeTo(null);

        GlassCard card = new GlassCard(418, 380, 52);

        card.add(username);
        card.add(Box.createVerticalStrut(15));
        card.add(password);
        card.add(Box.createVerticalStrut(15));
        card.add(confirm);
        card.add(Box.createVerticalStrut(8));

        JLabel rules = AuthUI.centeredLabel(
                "Username: 4+ characters   |   Password: 6+ characters",
                12, AuthUI.HINT);
        card.add(rules);
        card.add(Box.createVerticalStrut(20));

        FlatButton create = AuthUI.primary("Create Account");
        create.addActionListener(e -> register());
        card.add(create);

        card.add(Box.createVerticalStrut(20));

        JButton signIn = new LinkButton("Sign In",
                AuthUI.MAGENTA, AuthUI.MAGENTA_HOVER, Font.BOLD, 13);
        signIn.addActionListener(e -> backToLogin(null));

        card.add(AuthUI.textWithLink("Already have an account?", signIn));

        setContentPane(AuthUI.screen("Create your admin account", card));
        getRootPane().setDefaultButton(create);
    }

    private void backToLogin(String prefillUser) {
        new LoginFrame(adminStore, prefillUser, getBounds())
                .setVisible(true);
        dispose();
    }

    private void register() {

        String user = username.getText().trim();
        String pass = password.getPasswordText();
        String conf = confirm.getPasswordText();

        if (user.isEmpty() || pass.isEmpty() || conf.isEmpty()) {
            warn("Please complete all fields.");
            return;
        }

        if (user.length() < 4) {
            warn("Username must be at least 4 characters.");
            return;
        }

        if (pass.length() < 6) {
            warn("Password must be at least 6 characters.");
            return;
        }

        if (!pass.equals(conf)) {
            warn("Passwords do not match.");
            return;
        }

        if (adminStore.usernameExists(user)) {
            warn("That username is already registered.");
            return;
        }

        String recovery = adminStore.register(user, pass);

        if (recovery != null) {

            JOptionPane.showMessageDialog(this,
                    "Admin account created successfully! "
                    + "You can now sign in.",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE);

            AuthUI.showRecoveryCode(this, recovery);

            backToLogin(user);
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Registration", JOptionPane.WARNING_MESSAGE);
    }
}

// ---------------------------------------------------------------------
//  SHARED HELPERS FOR THE AUTH SCREENS
// ---------------------------------------------------------------------

class AuthUI {

    static final Color MAGENTA = new Color(224, 48, 255);
    static final Color MAGENTA_HOVER = new Color(238, 110, 255);
    static final Color BORDER = new Color(165, 55, 210);
    static final Color FIELD_FILL = new Color(80, 24, 130, 90);
    static final Color HINT = new Color(214, 190, 240);

    static final int FORM_W = 320;

    private static String family;

    // Uses Rajdhani if it is installed, otherwise Segoe UI
    static Font font(int style, float size) {
        if (family == null) {
            family = "Segoe UI";

            // Optional: put Rajdhani-*.ttf next to AcadBook to use it
            for (String f : new String[]{"Rajdhani-Regular.ttf",
                    "Rajdhani-Medium.ttf", "Rajdhani-SemiBold.ttf",
                    "Rajdhani-Bold.ttf"}) {
                try {
                    File ff = new File(f);
                    if (ff.exists()) {
                        GraphicsEnvironment.getLocalGraphicsEnvironment()
                                .registerFont(Font.createFont(
                                        Font.TRUETYPE_FONT, ff));
                    }
                } catch (Exception ignored) { }
            }

            try {
                String[] names = GraphicsEnvironment
                        .getLocalGraphicsEnvironment()
                        .getAvailableFontFamilyNames();
                for (String n : names) {
                    if (n.equalsIgnoreCase("Rajdhani")) {
                        family = n;
                        break;
                    }
                }
            } catch (Exception ignored) { }
        }
        return new Font(family, style, Math.round(size));
    }

    static void fixSize(JComponent c, int w, int h) {
        Dimension d = new Dimension(w, h);
        c.setPreferredSize(d);
        c.setMinimumSize(d);
        c.setMaximumSize(d);
    }

    static void paintHint(Graphics g0, JComponent c, String hint,
                          int left) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(HINT);
        g.setFont(c.getFont());
        FontMetrics fm = g.getFontMetrics();
        int y = (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(hint, left, y);
        g.dispose();
    }

    // Whole screen: background + title + card, centered
    static AuthBackground screen(String title, JPanel card) {

        AuthBackground bg = new AuthBackground();
        bg.setLayout(new GridBagLayout());

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        AuthTitle t = new AuthTitle();

        JLabel sub = new JLabel(title, SwingConstants.CENTER);
        sub.setFont(font(Font.PLAIN, 17));
        sub.setForeground(HINT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(t);
        content.add(Box.createVerticalStrut(2));
        content.add(sub);
        content.add(Box.createVerticalStrut(26));
        content.add(card);

        bg.add(content);
        return bg;
    }

    // shows a recovery code in a field the admin can select and copy
    static void showRecoveryCode(Component parent, String code) {
        JTextField box = new JTextField(code);
        box.setEditable(false);
        box.setHorizontalAlignment(SwingConstants.CENTER);
        box.setFont(new Font("Monospaced", Font.BOLD, 22));

        JOptionPane.showMessageDialog(parent, new Object[]{
                "Your RECOVERY CODE is below.\n"
                + "Write it down and keep it safe. You need it\n"
                + "to reset your password if you forget it.",
                box},
                "Save your recovery code",
                JOptionPane.INFORMATION_MESSAGE);
    }

    static JPanel row(int height) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        fixSize(p, FORM_W, height);
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        return p;
    }

    static JLabel centeredLabel(String text, int size, Color color) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(font(Font.PLAIN, size));
        l.setForeground(color);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        fixSize(l, FORM_W, size + 8);
        return l;
    }

    static JPanel textWithLink(String text, JButton link) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        fixSize(p, FORM_W, 22);

        JLabel l = new JLabel(text);
        l.setFont(font(Font.PLAIN, 13));
        l.setForeground(new Color(235, 220, 250));

        p.add(l);
        p.add(link);
        return p;
    }

    static FlatButton primary(String text) {
        FlatButton b = new FlatButton(text, MAGENTA, MAGENTA_HOVER,
                new Color(50, 10, 90));
        b.setFont(font(Font.PLAIN, 14));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        fixSize(b, FORM_W, 40);
        return b;
    }
}

// "AcadBook" brand title shown on the login / register pages
class AuthTitle extends JComponent {

    AuthTitle() {
        setOpaque(false);
        setAlignmentX(Component.CENTER_ALIGNMENT);
        AuthUI.fixSize(this, 420, 64);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setFont(AuthUI.font(Font.BOLD, 50)
                .deriveFont(Font.BOLD | Font.ITALIC));
        FontMetrics fm = g.getFontMetrics();

        int total = fm.stringWidth("AcadBook");
        int x = (getWidth() - total) / 2;
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

        g.setColor(Color.WHITE);
        g.drawString("Acad", x, y);
        g.setColor(Theme.VIOLET);
        g.drawString("Book", x + fm.stringWidth("Acad"), y);

        g.dispose();
    }
}

// ---------------------------------------------------------------------
//  BACKGROUND: dark purple gradient + blurred glossy ribbon
// ---------------------------------------------------------------------

class AuthBackground extends JPanel {

    private java.awt.image.BufferedImage cache;
    private int cw = -1, ch = -1;

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        if (cache == null || cw != w || ch != h) {
            cache = render(w, h);
            cw = w;
            ch = h;
        }
        g.drawImage(cache, 0, 0, null);
    }

    private java.awt.image.BufferedImage render(int w, int h) {

        java.awt.image.BufferedImage out =
                new java.awt.image.BufferedImage(w, h,
                        java.awt.image.BufferedImage.TYPE_INT_RGB);

        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        java.awt.image.BufferedImage photo = LoginBgData.get();

        if (photo != null) {
            // scale to cover the window, centered
            double sc = Math.max(w / (double) photo.getWidth(),
                    h / (double) photo.getHeight());
            int iw = (int) Math.ceil(photo.getWidth() * sc);
            int ih = (int) Math.ceil(photo.getHeight() * sc);

            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(photo, (w - iw) / 2, (h - ih) / 2, iw, ih, null);
            g.dispose();
            return out;
        }

        // fallback: painted gradient + blurred ribbon
        // base gradient
        g.setPaint(new LinearGradientPaint(0, 0, w, h,
                new float[]{0f, 0.55f, 1f},
                new Color[]{
                        new Color(26, 6, 84),
                        new Color(52, 8, 112),
                        new Color(74, 16, 138)}));
        g.fillRect(0, 0, w, h);

        // ribbon is drawn small, then scaled up = soft blur
        int sw = Math.max(1, w / 9);
        int sh = Math.max(1, h / 9);

        java.awt.image.BufferedImage small =
                new java.awt.image.BufferedImage(sw, sh,
                        java.awt.image.BufferedImage.TYPE_INT_ARGB);

        Graphics2D s = small.createGraphics();
        s.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        drawRibbon(s, sw, sh);
        s.dispose();

        small = blur(small, 3);
        small = blur(small, 3);

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(small, 0, 0, w, h, null);

        // vignette
        g.setPaint(new RadialGradientPaint(
                w / 2f, h / 2f, Math.max(w, h) * 0.75f,
                new float[]{0.45f, 1f},
                new Color[]{new Color(10, 2, 40, 0),
                        new Color(10, 2, 40, 130)}));
        g.fillRect(0, 0, w, h);

        g.dispose();
        return out;
    }

    // simple box blur (soft, out-of-focus look)
    private java.awt.image.BufferedImage blur(
            java.awt.image.BufferedImage src, int radius) {

        int size = radius * 2 + 1;
        float[] data = new float[size * size];
        java.util.Arrays.fill(data, 1f / (size * size));

        java.awt.image.ConvolveOp op = new java.awt.image.ConvolveOp(
                new java.awt.image.Kernel(size, size, data),
                java.awt.image.ConvolveOp.EDGE_NO_OP, null);

        return op.filter(src, null);
    }

    private void drawRibbon(Graphics2D g, int w, int h) {

        BasicStroke wide = new BasicStroke(w * 0.13f,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        BasicStroke mid = new BasicStroke(w * 0.095f,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        BasicStroke thin = new BasicStroke(w * 0.022f,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);

        // left loop that sweeps behind the card to the ring
        Path2D band = new Path2D.Double();
        band.moveTo(w * 0.16, h * 0.90);
        band.curveTo(w * 0.08, h * 0.60, w * 0.12, h * 0.34,
                w * 0.25, h * 0.34);
        band.curveTo(w * 0.40, h * 0.34, w * 0.38, h * 0.62,
                w * 0.52, h * 0.74);
        band.curveTo(w * 0.64, h * 0.84, w * 0.74, h * 0.86,
                w * 0.80, h * 0.74);

        g.setStroke(wide);
        g.setColor(new Color(34, 10, 100, 235));
        g.draw(band);

        g.setStroke(mid);
        g.setColor(new Color(82, 50, 185, 235));
        g.draw(band);

        g.translate(-w * 0.012, -h * 0.014);
        g.setStroke(thin);
        g.setColor(new Color(150, 124, 224, 190));
        g.draw(band);
        g.translate(w * 0.012, h * 0.014);

        // right ring
        double cx = w * 0.78, cy = h * 0.52;
        double rx = w * 0.10, ry = h * 0.31;

        AffineTransform old = g.getTransform();
        g.rotate(Math.toRadians(-10), cx, cy);

        Ellipse2D ring = new Ellipse2D.Double(
                cx - rx, cy - ry, rx * 2, ry * 2);

        g.setStroke(wide);
        g.setColor(new Color(40, 12, 110, 240));
        g.draw(ring);

        g.setStroke(mid);
        g.setColor(new Color(92, 60, 190, 240));
        g.draw(ring);

        // light right side of the ring
        Arc2D arc = new Arc2D.Double(cx - rx, cy - ry, rx * 2, ry * 2,
                -58, 122, Arc2D.OPEN);
        g.setStroke(new BasicStroke(w * 0.06f,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(170, 140, 205, 215));
        g.draw(arc);

        g.setTransform(old);
    }
}

// ---------------------------------------------------------------------
//  GLASS CARD
// ---------------------------------------------------------------------

class GlassCard extends JPanel {

    GlassCard(int width, int height, int topPadding) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(topPadding,
                (width - AuthUI.FORM_W) / 2, 0,
                (width - AuthUI.FORM_W) / 2));
        AuthUI.fixSize(this, width, height);
    }

    @Override
    protected void paintComponent(Graphics graphics) {

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        g.setPaint(new GradientPaint(0, 0, new Color(58, 14, 112, 150),
                0, h, new Color(48, 22, 122, 120)));
        g.fillRect(0, 0, w, h);

        g.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 14),
                w, h, new Color(255, 255, 255, 0)));
        g.fillRect(0, 0, w, h);

        g.setColor(new Color(150, 45, 195, 190));
        g.setStroke(new BasicStroke(1f));
        g.drawRect(0, 0, w - 1, h - 1);

        // magenta corner ticks
        g.setColor(AuthUI.MAGENTA);
        g.setStroke(new BasicStroke(3f));
        g.drawLine(6, 1, 20, 1);
        g.drawLine(w - 20, 1, w - 6, 1);
        g.drawLine(6, h - 2, 20, h - 2);
        g.drawLine(w - 20, h - 2, w - 6, h - 2);

        g.dispose();
    }
}

// ---------------------------------------------------------------------
//  INPUTS
// ---------------------------------------------------------------------

class HintField extends JTextField {

    private final String hint;

    HintField(String hint) {
        this.hint = hint;

        setOpaque(false);
        setForeground(Color.WHITE);
        setCaretColor(Color.WHITE);
        setSelectionColor(new Color(224, 48, 255, 140));
        setSelectedTextColor(Color.WHITE);
        setFont(AuthUI.font(Font.PLAIN, 13));
        setBorder(new CompoundBorder(
                new LineBorder(AuthUI.BORDER, 1),
                new EmptyBorder(0, 14, 0, 14)));
        setAlignmentX(Component.CENTER_ALIGNMENT);
        AuthUI.fixSize(this, AuthUI.FORM_W, 40);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setColor(AuthUI.FIELD_FILL);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.dispose();

        super.paintComponent(g0);

        if (getText().isEmpty()) {
            AuthUI.paintHint(g0, this, hint, 15);
        }
    }
}

class PasswordBox extends JPanel {

    private final HintPassword field;
    private boolean shown = false;

    private static class HintPassword extends JPasswordField {
        private final String hint;

        HintPassword(String hint) {
            this.hint = hint;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getPassword().length == 0) {
                AuthUI.paintHint(g, this, hint, 14);
            }
        }
    }

    PasswordBox(String hint) {

        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new LineBorder(AuthUI.BORDER, 1));
        setAlignmentX(Component.CENTER_ALIGNMENT);
        AuthUI.fixSize(this, AuthUI.FORM_W, 40);

        field = new HintPassword(hint);
        field.setOpaque(false);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setSelectionColor(new Color(224, 48, 255, 140));
        field.setSelectedTextColor(Color.WHITE);
        field.setFont(AuthUI.font(Font.PLAIN, 13));
        field.setBorder(new EmptyBorder(0, 14, 0, 4));
        field.setEchoChar('\u2022');

        JButton eye = new JButton() {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
                        RenderingHints.VALUE_STROKE_PURE);

                double cx = getWidth() / 2.0, cy = getHeight() / 2.0;

                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(1.6f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                Path2D eyeShape = new Path2D.Double();
                eyeShape.moveTo(cx - 8, cy);
                eyeShape.quadTo(cx, cy - 10, cx + 8, cy);
                eyeShape.quadTo(cx, cy + 10, cx - 8, cy);
                g.draw(eyeShape);

                g.fill(new Ellipse2D.Double(cx - 2.6, cy - 2.6, 5.2, 5.2));

                if (!shown) {   // slashed eye = password hidden
                    g.draw(new Line2D.Double(cx - 8, cy + 8,
                            cx + 8, cy - 8));
                }
                g.dispose();
            }
        };

        eye.setPreferredSize(new Dimension(42, 38));
        eye.setContentAreaFilled(false);
        eye.setBorderPainted(false);
        eye.setFocusPainted(false);
        eye.setOpaque(false);
        eye.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        eye.setToolTipText("Show / hide password");
        eye.addActionListener(e -> {
            shown = !shown;
            field.setEchoChar(shown ? (char) 0 : '\u2022');
            eye.repaint();
        });

        add(field, BorderLayout.CENTER);
        add(eye, BorderLayout.EAST);
    }

    String getPasswordText() {
        return new String(field.getPassword());
    }

    void clear() {
        field.setText("");
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setColor(AuthUI.FIELD_FILL);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.dispose();
        super.paintComponent(g0);
    }
}

// ---------------------------------------------------------------------
//  BUTTONS
// ---------------------------------------------------------------------

class FlatButton extends JButton {

    private final Color base, over;
    private boolean hover;

    FlatButton(String text, Color base, Color over, Color fg) {
        super(text);
        this.base = base;
        this.over = over;

        setForeground(fg);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setColor(hover ? over : base);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.dispose();
        super.paintComponent(g0);
    }
}

class LinkButton extends JButton {

    LinkButton(String text, Color normal, Color hover,
               int style, int size) {
        super(text);
        setFont(AuthUI.font(style, size));
        setForeground(normal);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setMargin(new Insets(0, 0, 0, 0));
        setBorder(new EmptyBorder(0, 0, 0, 0));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setForeground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setForeground(normal);
            }
        });
    }
}

class FlatCheck extends JCheckBox {

    FlatCheck(String text) {
        super(text);

        setOpaque(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setForeground(Color.WHITE);
        setFont(AuthUI.font(Font.PLAIN, 12));
        setIconTextGap(6);
        setBorder(new EmptyBorder(0, 0, 0, 0));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Icon box = new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g0,
                                  int x, int y) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g.setColor(new Color(110, 36, 156));
                g.fillRoundRect(x, y, 19, 19, 4, 4);
                g.setColor(new Color(175, 75, 225));
                g.drawRoundRect(x, y, 19, 19, 4, 4);

                if (((AbstractButton) c).isSelected()) {
                    g.setColor(Color.WHITE);
                    g.setStroke(new BasicStroke(2f,
                            BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND));
                    g.drawLine(x + 5, y + 10, x + 8, y + 13);
                    g.drawLine(x + 8, y + 13, x + 14, y + 6);
                }
                g.dispose();
            }

            @Override public int getIconWidth() { return 20; }
            @Override public int getIconHeight() { return 20; }
        };

        setIcon(box);
        setSelectedIcon(box);
        setRolloverIcon(box);
        setRolloverSelectedIcon(box);
        setPressedIcon(box);
    }
}

class MainFrame extends JFrame {

    private final MainShell shell;

    MainFrame(LibraryData data) {

        Theme.dialogs(true);

        setTitle("AcadBook | Library Management");
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        shell = new MainShell(data, () -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        setContentPane(shell);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                SwingUtilities.invokeLater(shell::playIntro);
            }
        });
    }

    @Override
    public void dispose() {
        shell.stop();
        Theme.dialogs(false);
        super.dispose();
    }
}

// ---------------------------------------------------------------------
//  ADMIN SHELL: same dark purple photo background + glass cards as login
// ---------------------------------------------------------------------

class PageBackground extends AuthBackground {

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);

        Graphics2D g = (Graphics2D) g0.create();
        int w = getWidth(), h = getHeight();

        // darker in the middle (readable), neon corners stay visible
        g.setPaint(new RadialGradientPaint(
                w / 2f, h / 2f, Math.max(w, h) * 0.75f,
                new float[]{0.2f, 1f},
                new Color[]{new Color(10, 3, 36, 222),
                        new Color(14, 5, 48, 150)}));
        g.fillRect(0, 0, w, h);
        g.dispose();
    }
}

class GlassSurface extends JPanel {

    GlassSurface() {
        super();
        setOpaque(false);
    }

    GlassSurface(LayoutManager lm) {
        super(lm);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        drawGlass(g, getWidth(), getHeight());
        g.dispose();
    }

    static void drawGlass(Graphics2D g, int w, int h) {

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g.setPaint(new GradientPaint(0, 0, new Color(52, 14, 104, 225),
                0, h, new Color(40, 18, 104, 205)));
        g.fillRect(0, 0, w, h);

        g.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 16),
                w, h, new Color(255, 255, 255, 0)));
        g.fillRect(0, 0, w, h);

        g.setColor(new Color(150, 45, 195, 190));
        g.setStroke(new BasicStroke(1f));
        g.drawRect(0, 0, w - 1, h - 1);

        // magenta corner ticks (same as the login card)
        g.setColor(AuthUI.MAGENTA);
        g.setStroke(new BasicStroke(3f));
        g.drawLine(6, 1, 20, 1);
        g.drawLine(w - 20, 1, w - 6, 1);
        g.drawLine(6, h - 2, 20, h - 2);
        g.drawLine(w - 20, h - 2, w - 6, h - 2);
    }
}

interface PageHooks {
    default void prepare() { }
    default void onShown() { }
}

class MainShell extends PageBackground {

    private final LibraryData data;
    private final Runnable logoutAction;

    private final SlidePane slide = new SlidePane();
    private final SwapLabel pageTitle = new SwapLabel();
    private final SideBar side = new SideBar();
    private final Map<String, NavButton> navs = new LinkedHashMap<>();
    private final List<String> pageOrder = new ArrayList<>();
    private String currentPage;

    private javax.swing.Timer clock;

    private DashboardPanel dashboard;
    private BooksPanel booksPanel;
    private BorrowersPanel borrowersPanel;
    private LoansPanel loansPanel;

    MainShell(LibraryData data, Runnable logoutAction) {

        this.data = data;
        this.logoutAction = logoutAction;

        setLayout(new BorderLayout(16, 0));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMain(), BorderLayout.CENTER);

        refreshAll();
        showPage("Dashboard");
    }

    void stop() {
        if (clock != null) clock.stop();
    }

    // runs once when the window opens
    void playIntro() {
        side.playIntro();
        slide.replay();
    }

    private JComponent buildSidebar() {

        side.setBorder(new EmptyBorder(26, 14, 18, 14));
        side.setPreferredSize(new Dimension(250, 0));

        BrandLabel brand = new BrandLabel();

        JLabel sub = new JLabel("LIBRARY SYSTEM");
        sub.setFont(AuthUI.font(Font.PLAIN, 12));
        sub.setForeground(AuthUI.HINT);
        sub.setBorder(new EmptyBorder(0, 3, 0, 0));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        side.add(brand);
        side.add(Box.createVerticalStrut(2));
        side.add(sub);
        side.add(Box.createVerticalStrut(30));

        addNav("▦", "Dashboard", "Dashboard");
        addNav("▤", "Library Items", "Books");
        addNav("♙", "Borrowers", "Borrowers");
        addNav("⇄", "Borrow / Return", "Loans");

        side.add(Box.createVerticalGlue());
        side.add(new AdminBadge());
        side.add(Box.createVerticalStrut(12));

        AnimButton logout = new AnimButton("Log out",
                new Color(70, 28, 130), new Color(124, 40, 178),
                Color.WHITE);
        logout.setFont(AuthUI.font(Font.BOLD, 14));
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setBorder(new EmptyBorder(11, 16, 11, 16));
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        logout.addActionListener(e -> logoutAction.run());
        side.add(logout);

        return side;
    }

    private void addNav(String icon, String text, String page) {

        NavButton b = new NavButton(icon, text);
        b.addActionListener(e -> showPage(page));

        navs.put(page, b);
        pageOrder.add(page);
        side.register(b);

        side.add(b);
        side.add(Box.createVerticalStrut(6));
    }

    private JComponent buildMain() {

        JPanel col = new JPanel(new BorderLayout(0, 16));
        col.setOpaque(false);

        GlassSurface top = new GlassSurface(new BorderLayout());
        top.setBorder(new EmptyBorder(0, 26, 0, 26));
        top.setPreferredSize(new Dimension(0, 66));

        JLabel date = new JLabel();
        date.setFont(AuthUI.font(Font.PLAIN, 15));
        date.setForeground(AuthUI.HINT);

        java.time.format.DateTimeFormatter fmt =
                java.time.format.DateTimeFormatter.ofPattern(
                        "MMMM dd, yyyy   |   hh:mm:ss a");

        date.setText(java.time.LocalDateTime.now().format(fmt));

        clock = new javax.swing.Timer(1000, e ->
                date.setText(java.time.LocalDateTime.now().format(fmt)));
        clock.start();

        top.add(pageTitle, BorderLayout.WEST);
        top.add(date, BorderLayout.EAST);

        dashboard = new DashboardPanel(data);
        booksPanel = new BooksPanel(data, this::refreshAll);
        borrowersPanel = new BorrowersPanel(data, this::refreshAll);
        loansPanel = new LoansPanel(data, this::refreshAll);

        slide.addPage("Dashboard", dashboard);
        slide.addPage("Books", booksPanel);
        slide.addPage("Borrowers", borrowersPanel);
        slide.addPage("Loans", loansPanel);

        col.add(top, BorderLayout.NORTH);
        col.add(slide, BorderLayout.CENTER);

        return col;
    }

    void showPage(String page) {

        String title = page.equals("Loans")
                ? "Borrowing & Returns"
                : page.equals("Books")
                ? "Library Items"
                : page;

        int dir = (currentPage == null
                || pageOrder.indexOf(page) >= pageOrder.indexOf(currentPage))
                ? 1 : -1;

        currentPage = page;

        pageTitle.setText(title, dir);
        side.select(navs.get(page));
        slide.show(page);
    }

    void refreshAll() {

        data.save();

        if (dashboard != null) dashboard.refresh();
        if (booksPanel != null) booksPanel.refresh();
        if (borrowersPanel != null) borrowersPanel.refresh();
        if (loansPanel != null) loansPanel.refresh();
    }
}

// ---------------------------------------------------------------------
//  PAGE TRANSITION: old page slides + fades out, new page slides in
// ---------------------------------------------------------------------

class SlidePane extends JPanel {

    private static final int MS = 380;
    private static final int SHIFT = 64;

    private final Map<String, JComponent> pages = new LinkedHashMap<>();
    private final List<String> order = new ArrayList<>();

    private String current, target;
    private java.awt.image.BufferedImage fromImg, toImg;
    private boolean animating;
    private int dir = 1;
    private long start;

    private final javax.swing.Timer timer =
            new javax.swing.Timer(15, e -> tick());

    SlidePane() {
        setOpaque(false);
        setLayout(new LayoutManager() {
            public void addLayoutComponent(String n, Component c) { }
            public void removeLayoutComponent(Component c) { }

            public Dimension preferredLayoutSize(Container p) {
                return new Dimension(400, 300);
            }

            public Dimension minimumLayoutSize(Container p) {
                return new Dimension(0, 0);
            }

            public void layoutContainer(Container p) {
                for (Component c : p.getComponents())
                    c.setBounds(0, 0, p.getWidth(), p.getHeight());
            }
        });
    }

    void addPage(String name, JComponent page) {
        pages.put(name, page);
        order.add(name);
        page.setVisible(false);
        add(page);
    }

    void show(String name) {

        if (!pages.containsKey(name)) return;

        String effective = animating ? target : current;
        if (name.equals(effective)) return;

        if (current == null || !isShowing()
                || getWidth() <= 0 || getHeight() <= 0) {
            cancel();
            setCurrent(name);
            return;
        }

        begin(name, false);
    }

    // play the "enter" animation again for the current page
    void replay() {
        if (current == null || !isShowing()
                || getWidth() <= 0 || getHeight() <= 0) return;
        begin(current, true);
    }

    void begin(String name, boolean fromBlank) {

        if (animating) finish();

        JComponent next = pages.get(name);
        JComponent cur = current == null ? null : pages.get(current);

        dir = (!fromBlank && current != null
                && order.indexOf(name) < order.indexOf(current)) ? -1 : 1;

        fromImg = (fromBlank || cur == null) ? null : snap(cur);

        if (next instanceof PageHooks) ((PageHooks) next).prepare();

        next.setVisible(true);
        next.setBounds(0, 0, getWidth(), getHeight());
        next.validate();
        toImg = snap(next);

        for (JComponent c : pages.values()) c.setVisible(false);

        target = name;
        start = System.nanoTime();
        animating = true;

        timer.start();
        repaint();
    }

    private void cancel() {
        timer.stop();
        animating = false;
        fromImg = toImg = null;
        target = null;
    }

    private void finish() {
        String t = target;
        cancel();
        if (t != null) setCurrent(t);
    }

    private void setCurrent(String name) {

        current = name;

        for (Map.Entry<String, JComponent> e : pages.entrySet())
            e.getValue().setVisible(e.getKey().equals(name));

        revalidate();
        repaint();

        JComponent c = pages.get(name);
        if (c instanceof PageHooks) ((PageHooks) c).onShown();
    }

    private void tick() {
        if (progress() >= 1f) finish();
        else repaint();
    }

    private float progress() {
        return Anim.clamp((System.nanoTime() - start) / (MS * 1_000_000f));
    }

    private double scale() {
        GraphicsConfiguration gc = getGraphicsConfiguration();
        return gc == null ? 1.0 : gc.getDefaultTransform().getScaleX();
    }

    private java.awt.image.BufferedImage snap(JComponent c) {

        double sc = scale();
        int iw = Math.max(1, (int) Math.ceil(getWidth() * sc));
        int ih = Math.max(1, (int) Math.ceil(getHeight() * sc));

        java.awt.image.BufferedImage img =
                new java.awt.image.BufferedImage(iw, ih,
                        java.awt.image.BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = img.createGraphics();
        g.scale(sc, sc);
        c.paint(g);
        g.dispose();

        return img;
    }

    @Override
    protected void paintComponent(Graphics g0) {

        if (!animating) return;

        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int w = getWidth(), h = getHeight();

        float p = progress();
        float e = Anim.easeOut(p);

        if (fromImg != null) {
            g.setComposite(Anim.alpha(1f - p * 2.2f));
            g.drawImage(fromImg, Math.round(-dir * SHIFT * e), 0, w, h, null);
        }

        if (toImg != null) {
            float a = Anim.easeOut((p - 0.08f) / 0.92f);
            g.setComposite(Anim.alpha(a));
            g.drawImage(toImg, Math.round(dir * SHIFT * (1f - e)), 0,
                    w, h, null);
        }

        g.dispose();
    }
}

// Page title: old text slides out, new text slides in
class SwapLabel extends JComponent {

    private static final int MS = 320;

    private String text = "", old;
    private int dir = 1;
    private long start = -1;

    private final javax.swing.Timer timer = new javax.swing.Timer(15, e -> {
        repaint();
        if (progress() >= 1f) {
            old = null;
            start = -1;
            ((javax.swing.Timer) e.getSource()).stop();
        }
    });

    SwapLabel() {
        setOpaque(false);
        setFont(AuthUI.font(Font.PLAIN, 30));
        setForeground(Color.WHITE);
        setPreferredSize(new Dimension(520, 60));
    }

    void setText(String s, int dir) {

        if (s.equals(text)) return;

        if (text.isEmpty() || !isShowing()) {
            text = s;
            old = null;
            repaint();
            return;
        }

        this.dir = dir;
        old = text;
        text = s;
        start = System.nanoTime();
        timer.start();
    }

    private float progress() {
        return start < 0 ? 1f
                : Anim.clamp((System.nanoTime() - start) / (MS * 1_000_000f));
    }

    @Override
    protected void paintComponent(Graphics g0) {

        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(getFont());
        g.setColor(getForeground());

        FontMetrics fm = g.getFontMetrics();
        int base = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

        float p = progress();
        float e = Anim.easeOut(p);

        if (old != null) {
            g.setComposite(Anim.alpha(1f - p * 1.6f));
            g.drawString(old, 0, base - Math.round(dir * 22 * e));
        }

        g.setComposite(Anim.alpha(old == null ? 1f : p));
        g.drawString(text, 0, base + Math.round(dir * 22 * (1f - e)));

        g.dispose();
    }
}

class BrandLabel extends JComponent {

    BrandLabel() {
        setOpaque(false);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setPreferredSize(new Dimension(200, 42));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
    }

    @Override
    protected void paintComponent(Graphics g0) {

        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setFont(AuthUI.font(Font.BOLD, 32)
                .deriveFont(Font.BOLD | Font.ITALIC));

        FontMetrics fm = g.getFontMetrics();
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

        g.setColor(Color.WHITE);
        g.drawString("Acad", 3, y);

        g.setColor(Theme.VIOLET);
        g.drawString("Book", 3 + fm.stringWidth("Acad"), y);

        g.dispose();
    }
}

// Sidebar button: glow + nudge on hover, slides in when the window opens
class NavButton extends JButton {

    private static final int INTRO_MS = 420;

    private final String icon, label;
    private float hover, intro = 1f;
    private boolean hovering, active;
    private long introStart = -1;

    private final javax.swing.Timer timer =
            new javax.swing.Timer(15, e -> tick());

    NavButton(String icon, String label) {
        super(label);
        this.icon = icon;
        this.label = label;

        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setPreferredSize(new Dimension(200, 46));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovering = true;
                timer.start();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovering = false;
                timer.start();
            }
        });
    }

    void setActive(boolean a) {
        active = a;
        repaint();
    }

    void playIntro(int delayMs) {
        intro = 0f;
        introStart = System.nanoTime() + delayMs * 1_000_000L;
        timer.start();
        repaint();
    }

    private void tick() {

        boolean busy = false;

        float target = hovering ? 1f : 0f;
        hover += (target - hover) * 0.28f;
        if (Math.abs(target - hover) < 0.01f) hover = target;
        else busy = true;

        if (introStart >= 0) {
            long now = System.nanoTime();
            if (now < introStart) {
                intro = 0f;
                busy = true;
            } else {
                float p = (now - introStart) / (INTRO_MS * 1_000_000f);
                if (p >= 1f) {
                    intro = 1f;
                    introStart = -1;
                } else {
                    intro = p;
                    busy = true;
                }
            }
        }

        repaint();
        if (!busy) timer.stop();
    }

    @Override
    protected void paintComponent(Graphics g0) {

        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        float e = Anim.easeOut(intro);
        g.setComposite(Anim.alpha(e));
        g.translate(Math.round((1f - e) * -38f), 0);

        int w = getWidth(), h = getHeight();

        if (hover > 0.01f && !active) {
            g.setColor(new Color(224, 48, 255, Math.round(34 * hover)));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(224, 48, 255, Math.round(170 * hover)));
            g.fillRect(0, 0, Math.round(3 * hover), h);
        }

        int shift = Math.round(5 * hover);

        Color fg = active ? Color.WHITE
                : Anim.lerp(AuthUI.HINT, Color.WHITE, hover);

        g.setFont(new Font("Dialog", Font.BOLD, 16));
        g.setColor(active ? AuthUI.MAGENTA_HOVER
                : Anim.lerp(AuthUI.HINT, AuthUI.MAGENTA_HOVER, hover));
        FontMetrics im = g.getFontMetrics();
        g.drawString(icon, 16 + shift,
                (h - im.getHeight()) / 2 + im.getAscent());

        g.setFont(AuthUI.font(Font.BOLD, 15));
        g.setColor(fg);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(label, 48 + shift,
                (h - fm.getHeight()) / 2 + fm.getAscent());

        g.dispose();
    }
}

// Glass sidebar with a highlight bar that slides to the selected item
class SideBar extends GlassSurface {

    private static final int MS = 320;

    private final List<NavButton> items = new ArrayList<>();
    private NavButton active;
    private float indY, indH, fromY, fromH;
    private long start = -1;

    private final javax.swing.Timer timer =
            new javax.swing.Timer(15, e -> repaint());

    SideBar() {
        super();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    void register(NavButton b) {
        items.add(b);
    }

    void playIntro() {
        for (int i = 0; i < items.size(); i++)
            items.get(i).playIntro(140 + i * 85);
    }

    void select(NavButton b) {

        if (b == null || b == active) return;

        NavButton old = active;
        active = b;

        if (old != null) old.setActive(false);
        b.setActive(true);

        if (old != null && getHeight() > 0 && isShowing()) {
            fromY = indY;
            fromH = indH;
            start = System.nanoTime();
            timer.start();
        } else {
            start = -1;
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {

        super.paintComponent(g0);

        if (active == null || active.getHeight() <= 0) return;

        float ty = active.getY(), th = active.getHeight();

        if (start >= 0) {
            float p = Anim.clamp((System.nanoTime() - start)
                    / (MS * 1_000_000f));
            if (p >= 1f) {
                start = -1;
                timer.stop();
                indY = ty;
                indH = th;
            } else {
                float e = Anim.easeOut(p);
                indY = fromY + (ty - fromY) * e;
                indH = fromH + (th - fromH) * e;
            }
        } else {
            indY = ty;
            indH = th;
        }

        Graphics2D g = (Graphics2D) g0.create();
        int x = active.getX(), w = active.getWidth();
        int y = Math.round(indY), h = Math.round(indH);

        g.setPaint(new GradientPaint(x, 0, new Color(224, 48, 255, 70),
                x + w, 0, new Color(224, 48, 255, 12)));
        g.fillRect(x, y, w, h);

        g.setColor(new Color(224, 48, 255, 110));
        g.drawRect(x, y, w - 1, h - 1);

        g.setColor(AuthUI.MAGENTA);
        g.fillRect(x, y, 4, h);

        g.dispose();
    }
}

// "Administrator" with a softly pulsing status dot
class AdminBadge extends JComponent {

    private final javax.swing.Timer timer =
            new javax.swing.Timer(40, e -> repaint());

    AdminBadge() {
        setOpaque(false);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setPreferredSize(new Dimension(200, 30));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
    }

    @Override
    public void addNotify() {
        super.addNotify();
        timer.start();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g0) {

        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        float ph = (System.nanoTime() / 1_000_000L % 1800L) / 1800f;
        int cx = 18, cy = getHeight() / 2;

        int r = Math.round(4 + ph * 9);
        g.setColor(new Color(110, 240, 170, Math.round((1f - ph) * 150)));
        g.setStroke(new BasicStroke(1.5f));
        g.drawOval(cx - r, cy - r, r * 2, r * 2);

        g.setColor(new Color(110, 240, 170));
        g.fillOval(cx - 4, cy - 4, 8, 8);

        g.setFont(AuthUI.font(Font.BOLD, 14));
        g.setColor(new Color(235, 220, 250));
        FontMetrics fm = g.getFontMetrics();
        g.drawString("Administrator", 38,
                (getHeight() - fm.getHeight()) / 2 + fm.getAscent());

        g.dispose();
    }
}

// =====================================================================
//  DASHBOARD
// =====================================================================

// Stat card: number counts up and the accent bar grows when shown
class StatCard extends JComponent {

    private static final int MS = 900;

    private final String title, icon;
    private final int value;
    private final Color accent;

    private float prog = 1f;
    private long started = -1;

    private final javax.swing.Timer timer =
            new javax.swing.Timer(15, e -> tick());

    StatCard(String title, int value, String icon, Color accent) {
        this.title = title;
        this.value = value;
        this.icon = icon;
        this.accent = accent;
        setOpaque(false);
    }

    void reset() {
        timer.stop();
        started = -1;
        prog = 0f;
        repaint();
    }

    void play(int delayMs) {
        prog = 0f;
        started = System.nanoTime() + delayMs * 1_000_000L;
        timer.start();
    }

    private void tick() {
        long now = System.nanoTime();
        if (now < started) {
            prog = 0f;
        } else {
            prog = Anim.clamp((now - started) / (MS * 1_000_000f));
            if (prog >= 1f) timer.stop();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {

        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        float e = Anim.easeOut(prog);

        GlassSurface.drawGlass(g, w, h);

        g.setFont(AuthUI.font(Font.BOLD, 13));
        g.setColor(Theme.MUTED);
        g.drawString(title, 22, 32);

        g.setFont(AuthUI.font(Font.PLAIN, 46));
        g.setColor(Color.WHITE);
        g.drawString(String.valueOf(Math.round(value * e)), 22, h - 24);

        // icon "pops" in
        Font f = new Font("Dialog", Font.BOLD, 30);
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        int ix = w - 22 - fm.stringWidth(icon);
        int iy = h / 2 + fm.getAscent() / 2;
        float s = 0.55f + 0.45f * e;

        Graphics2D gi = (Graphics2D) g.create();
        gi.translate(ix + fm.stringWidth(icon) / 2.0, h / 2.0);
        gi.scale(s, s);
        gi.translate(-(ix + fm.stringWidth(icon) / 2.0), -h / 2.0);
        gi.setComposite(Anim.alpha(e));
        gi.setColor(accent);
        gi.drawString(icon, ix, iy);
        gi.dispose();

        // accent bar
        g.setColor(new Color(150, 45, 195, 80));
        g.fillRect(0, h - 3, w, 3);
        g.setColor(accent);
        g.fillRect(0, h - 3, Math.round(w * 0.45f * e), 3);

        g.dispose();
    }
}

class DashboardPanel extends TablePanel implements PageHooks {

    private final LibraryData data;

    private final JPanel stats =
            new JPanel(new GridLayout(1, 4, 16, 16));

    private final List<StatCard> cards = new ArrayList<>();

    private final DefaultTableModel model =
            tableModel("Loan ID", "Item Title", "Type",
                    "Borrower", "Due Date", "Status");

    DashboardPanel(LibraryData data) {

        this.data = data;

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(0, 118));
        add(stats, BorderLayout.NORTH);

        GlassSurface recent = new GlassSurface(new BorderLayout(10, 14));
        recent.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("Recent Borrowing Transactions");
        title.setFont(AuthUI.font(Font.BOLD, 19));
        title.setForeground(Color.WHITE);

        recent.add(title, BorderLayout.NORTH);

        JTable t = new JTable(model);
        styleTable(t);

        recent.add(tableScroll(t), BorderLayout.CENTER);
        add(recent, BorderLayout.CENTER);

        refresh();
    }

    @Override
    public void prepare() {
        for (StatCard c : cards) c.reset();
    }

    @Override
    public void onShown() {
        for (int i = 0; i < cards.size(); i++)
            cards.get(i).play(i * 110);
    }

    void refresh() {

        stats.removeAll();
        cards.clear();

        addCard("TOTAL ITEMS", data.items.size(), "▤",
                AuthUI.MAGENTA);

        addCard("AVAILABLE", (int) data.availableItems(), "✓",
                new Color(110, 240, 170));

        addCard("BORROWED", (int) data.borrowedItems(), "⇄",
                new Color(170, 130, 255));

        addCard("OVERDUE", (int) data.overdueLoans(), "!",
                new Color(255, 110, 150));

        model.setRowCount(0);

        for (int i = data.loans.size() - 1;
             i >= 0 && i >= data.loans.size() - 8; i--) {

            Loan l = data.loans.get(i);

            model.addRow(new Object[]{
                    l.getLoanId(),
                    l.getItem().getTitle(),
                    l.getItem().getItemType(),
                    l.getBorrower().getFullName(),
                    l.getDueDate(),
                    l.getStatus()
            });
        }

        revalidate();
        repaint();
    }

    private void addCard(String title, int value, String icon, Color c) {
        StatCard card = new StatCard(title, value, icon, c);
        cards.add(card);
        stats.add(card);
    }
}


// LIBRARY ITEM MANAGEMENT (Book / Magazine / Thesis)

class BooksPanel extends TablePanel {

    private final LibraryData data;
    private final Runnable changed;

    private final DefaultTableModel model =
            tableModel("Item ID", "Type", "Title", "Author",
                    "Category", "Details", "Status");

    private final JTextField search = Theme.field(20);

    BooksPanel(LibraryData d, Runnable c) {

        data = d;
        changed = c;

        setLayout(new BorderLayout(14, 14));
        setOpaque(false);

        setBorder(
                new EmptyBorder(0, 0, 0, 0));

        JPanel bar = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));

        bar.setOpaque(false);

        search.setToolTipText(
                "Search title, author, category, or type");

        JButton find = Theme.button("Search");
        JButton add = Theme.button("+ Add Item");
        JButton edit = Theme.button("Edit Selected");
        JButton del = Theme.button("Delete Selected");

        bar.add(search);
        bar.add(find);
        bar.add(add);
        bar.add(edit);
        bar.add(del);

        add(bar, BorderLayout.NORTH);

        JTable table = new JTable(model);

        styleTable(table);

        add(tableCard(table), BorderLayout.CENTER);

        find.addActionListener(e -> refresh());
        search.addActionListener(e -> refresh());

        add.addActionListener(e -> addItem());

        edit.addActionListener(
                e -> editItem(table.getSelectedRow()));

        del.addActionListener(
                e -> deleteItem(table.getSelectedRow()));

        refresh();
    }

    void refresh() {

        model.setRowCount(0);

        String q = search.getText().trim().toLowerCase();

        // every element is used through the parent type LibraryItem
        for (LibraryItem b : data.items) {

            String all = (
                    b.getTitle() + " " +
                    b.getAuthor() + " " +
                    b.getCategory() + " " +
                    b.getId() + " " +
                    b.getItemType()
            ).toLowerCase();

            if (all.contains(q)) {

                model.addRow(new Object[]{
                        b.getId(),
                        b.getItemType(),     // polymorphic
                        b.getTitle(),
                        b.getAuthor(),
                        b.getCategory(),
                        b.getDetails(),      // polymorphic
                        b.isBorrowed()
                                ? "Borrowed" : "Available"
                });
            }
        }
    }

    private void addItem() {

        JComboBox<String> typeBox = new JComboBox<>(ItemFactory.TYPES);

        if (JOptionPane.showConfirmDialog(this,
                new Object[]{"Item type", typeBox},
                "Select Item Type",
                JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return;

        String type = (String) typeBox.getSelectedItem();

        // probe object: only asked for its labels and id prefix
        LibraryItem probe = ItemFactory.create(type, "", "", "", "");

        JTextField title = Theme.field(20);
        JTextField author = Theme.field(20);
        JTextField category = Theme.field(20);

        List<Object> form = new ArrayList<>(Arrays.asList(
                "Title", title,
                "Author", author,
                "Category", category));

        String[] labels = probe.getExtraLabels();   // polymorphic
        JTextField[] extra = new JTextField[labels.length];

        for (int i = 0; i < labels.length; i++) {
            extra[i] = Theme.field(20);
            form.add(labels[i]);
            form.add(extra[i]);
        }

        if (JOptionPane.showConfirmDialog(this, form.toArray(),
                "Add New " + type, JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return;

        if (title.getText().trim().isEmpty()
                || author.getText().trim().isEmpty()) {

            msg("Title and author are required.");
            return;
        }

        LibraryItem item = ItemFactory.create(type,
                data.nextItemId(probe.getIdPrefix()),
                title.getText().trim(),
                author.getText().trim(),
                category.getText().trim());

        String[] vals = new String[extra.length];
        for (int i = 0; i < extra.length; i++)
            vals[i] = extra[i].getText().trim();
        item.setExtraValues(vals);

        data.items.add(item);
        changed.run();
    }

    private LibraryItem selected(int row) {

        if (row < 0 || row >= model.getRowCount()) {
            msg("Please select an item first.");
            return null;
        }

        String id = model.getValueAt(row, 0).toString();

        return data.items.stream()
                .filter(b -> b.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    private void editItem(int row) {

        LibraryItem b = selected(row);

        if (b == null) return;

        if (b.isBorrowed()) {
            msg("Return this item before editing its details.");
            return;
        }

        JTextField title = Theme.field(20);
        JTextField author = Theme.field(20);
        JTextField category = Theme.field(20);

        title.setText(b.getTitle());
        author.setText(b.getAuthor());
        category.setText(b.getCategory());

        List<Object> form = new ArrayList<>(Arrays.asList(
                "Title", title,
                "Author", author,
                "Category", category));

        String[] labels = b.getExtraLabels();      // polymorphic
        String[] current = b.getExtraValues();     // polymorphic
        JTextField[] extra = new JTextField[labels.length];

        for (int i = 0; i < labels.length; i++) {
            extra[i] = Theme.field(20);
            extra[i].setText(current[i]);
            form.add(labels[i]);
            form.add(extra[i]);
        }

        if (JOptionPane.showConfirmDialog(this, form.toArray(),
                "Edit " + b.getItemType(),
                JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION) {

            b.setTitle(title.getText());
            b.setAuthor(author.getText());
            b.setCategory(category.getText());

            String[] vals = new String[extra.length];
            for (int i = 0; i < extra.length; i++)
                vals[i] = extra[i].getText();
            b.setExtraValues(vals);

            changed.run();
        }
    }

    private void deleteItem(int row) {

        LibraryItem b = selected(row);

        if (b == null) return;

        if (b.isBorrowed()) {
            msg("Cannot delete a borrowed item.");
            return;
        }

        if (JOptionPane.showConfirmDialog(
                this,
                "Delete '" + b.getTitle() + "'?",
                "Confirm",
                JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION) {

            data.items.remove(b);
            changed.run();
        }
    }

    private void msg(String s) {
        JOptionPane.showMessageDialog(this, s,
                "AcadBook", JOptionPane.INFORMATION_MESSAGE);
    }
}


// BORROWER MANAGEMENT

class BorrowersPanel extends TablePanel {

    private final LibraryData data;
    private final Runnable changed;

    private final DefaultTableModel model =
            tableModel("Student ID", "Full Name",
                    "Course", "Year Level", "Contact");

    BorrowersPanel(LibraryData d, Runnable c) {

        data = d;
        changed = c;

        setLayout(new BorderLayout(14, 14));
        setOpaque(false);

        setBorder(
                new EmptyBorder(0, 0, 0, 0));

        JButton add = Theme.button("+ Register Borrower");
        JButton edit = Theme.button("Edit Selected");
        JButton del = Theme.button("Delete Selected");

        JPanel bar = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));

        bar.setOpaque(false);

        bar.add(add);
        bar.add(edit);
        bar.add(del);

        add(bar, BorderLayout.NORTH);

        JTable t = new JTable(model);

        styleTable(t);

        add(tableCard(t), BorderLayout.CENTER);

        add.addActionListener(e -> addBorrower());

        edit.addActionListener(
                e -> editBorrower(t.getSelectedRow()));

        del.addActionListener(
                e -> deleteBorrower(t.getSelectedRow()));

        refresh();
    }

    void refresh() {

        model.setRowCount(0);

        for (Borrower b : data.borrowers) {

            model.addRow(new Object[]{
                    b.getBorrowerId(),
                    b.getFullName(),
                    b.getCourse(),
                    b.getYearLevel(),
                    b.getContact()
            });
        }
    }

    private void addBorrower() {

        JTextField name = Theme.field(20);
        JTextField course = Theme.field(20);
        JTextField year = Theme.field(20);
        JTextField contact = Theme.field(20);

        Object[] f = {
                "Full name", name,
                "Course", course,
                "Year level", year,
                "Contact number", contact
        };

        if (JOptionPane.showConfirmDialog(
                this, f, "Register Borrower",
                JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION) {

            if (name.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(
                        this, "Full name is required.");

                return;
            }

            data.borrowers.add(new Borrower(
                    data.nextBorrowerId(),
                    name.getText().trim(),
                    course.getText().trim(),
                    year.getText().trim(),
                    contact.getText().trim()
            ));

            changed.run();
        }
    }

    private Borrower selected(int row) {

        if (row < 0 || row >= model.getRowCount()) {

            JOptionPane.showMessageDialog(
                    this, "Select a borrower first.");

            return null;
        }

        String id = model.getValueAt(row, 0).toString();

        return data.borrowers.stream()
                .filter(b -> b.getBorrowerId().equals(id))
                .findFirst()
                .orElse(null);
    }

    private void editBorrower(int row) {

        Borrower b = selected(row);

        if (b == null) return;

        JTextField name = Theme.field(20);
        JTextField course = Theme.field(20);
        JTextField year = Theme.field(20);
        JTextField contact = Theme.field(20);

        name.setText(b.getFullName());
        course.setText(b.getCourse());
        year.setText(b.getYearLevel());
        contact.setText(b.getContact());

        Object[] f = {
                "Full name", name,
                "Course", course,
                "Year level", year,
                "Contact", contact
        };

        if (JOptionPane.showConfirmDialog(
                this, f, "Edit Borrower",
                JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION) {

            b.setFullName(name.getText());
            b.setCourse(course.getText());
            b.setYearLevel(year.getText());
            b.setContact(contact.getText());

            changed.run();
        }
    }

    private void deleteBorrower(int row) {

        Borrower b = selected(row);

        if (b == null) return;

        boolean active = data.loans.stream()
                .anyMatch(l ->
                        l.getBorrower() == b && !l.isReturned());

        if (active) {

            JOptionPane.showMessageDialog(this,
                    "Borrower has an active loan and cannot be deleted.");

            return;
        }

        if (JOptionPane.showConfirmDialog(
                this,
                "Delete borrower record?",
                "Confirm",
                JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION) {

            data.borrowers.remove(b);
            changed.run();
        }
    }
}


// BORROW AND RETURN

class LoansPanel extends TablePanel {

    private final LibraryData data;
    private final Runnable changed;

    private final DefaultTableModel model =
            tableModel("Loan ID", "Item", "Type", "Borrower",
                    "Borrow Date", "Due Date",
                    "Return Date", "Status", "Fine");

    LoansPanel(LibraryData d, Runnable c) {

        data = d;
        changed = c;

        setLayout(new BorderLayout(14, 14));
        setOpaque(false);

        setBorder(
                new EmptyBorder(0, 0, 0, 0));

        JButton borrow = Theme.button("+ Borrow an Item");
        JButton ret = Theme.button("Return Selected Item");

        JPanel bar = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));

        bar.setOpaque(false);

        bar.add(borrow);
        bar.add(ret);

        add(bar, BorderLayout.NORTH);

        JTable t = new JTable(model);

        styleTable(t);

        add(tableCard(t), BorderLayout.CENTER);

        borrow.addActionListener(e -> borrowItem());

        ret.addActionListener(
                e -> returnItem(t.getSelectedRow()));

        refresh();
    }

    void refresh() {

        model.setRowCount(0);

        for (int i = data.loans.size() - 1; i >= 0; i--) {

            Loan l = data.loans.get(i);

            model.addRow(new Object[]{
                    l.getLoanId(),
                    l.getItem().getTitle(),
                    l.getItem().getItemType(),
                    l.getBorrower().getFullName(),
                    l.getBorrowDate(),
                    l.getDueDate(),
                    l.getReturnDate() == null
                            ? "—" : l.getReturnDate(),
                    l.getStatus(),
                    String.format("₱%.2f", l.getFine())
            });
        }
    }

    private void borrowItem() {

        List<LibraryItem> available = new ArrayList<>();

        for (LibraryItem b : data.items) {
            if (!b.isBorrowed()) {
                available.add(b);
            }
        }

        if (available.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "No items are currently available.");

            return;
        }

        if (data.borrowers.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Register a borrower first.");

            return;
        }

        JComboBox<LibraryItem> itemBox =
                new JComboBox<>(
                        available.toArray(new LibraryItem[0]));

        // toString() already shows type + loan days (differs per subclass)
        itemBox.setRenderer(
                (list, value, index, selected, focus) ->
                        Theme.comboLabel(value == null ? ""
                                : value.toString(), selected));

        JComboBox<Borrower> borrowerBox =
                new JComboBox<>(
                        data.borrowers.toArray(new Borrower[0]));

        Object[] f = {
                "Select item", itemBox,
                "Select borrower", borrowerBox,
                "Loan period",
                "Depends on item type (shown in the list)"
        };

        if (JOptionPane.showConfirmDialog(
                this, f, "Borrow Item",
                JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION) {

            LibraryItem b = (LibraryItem) itemBox.getSelectedItem();

            Borrower br =
                    (Borrower) borrowerBox.getSelectedItem();

            if (b != null && br != null && b.borrow()) {

                data.loans.add(
                        new Loan(data.nextLoanId(), b, br));

                changed.run();

                JOptionPane.showMessageDialog(this,
                        b.getItemType() + " borrowed successfully. "
                        + "Due date: "
                        + LocalDate.now().plusDays(
                                b.getLoanPeriod()));
            }
        }
    }

    private void returnItem(int row) {

        if (row < 0 || row >= model.getRowCount()) {

            JOptionPane.showMessageDialog(
                    this, "Select a borrowing record first.");

            return;
        }

        String id =
                model.getValueAt(row, 0).toString();

        Loan loan = data.loans.stream()
                .filter(l -> l.getLoanId().equals(id))
                .findFirst()
                .orElse(null);

        if (loan == null || loan.isReturned()) {

            JOptionPane.showMessageDialog(
                    this, "This item has already been returned.");

            return;
        }

        if (JOptionPane.showConfirmDialog(
                this,
                "Confirm return of '"
                + loan.getItem().getTitle() + "'?",
                "Return Item",
                JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION) {

            loan.getItem().giveBack();
            loan.markReturned();

            changed.run();

            String note = loan.getFine() > 0
                    ? "\nLate fine: ₱"
                      + String.format("%.2f", loan.getFine())
                    : "";

            JOptionPane.showMessageDialog(this,
                    loan.getItem().getItemType()
                    + " return recorded." + note);
        }
    }
}


// TABLE DESIGN

class TablePanel extends JPanel {

    protected static DefaultTableModel tableModel(
            String... columns) {

        return new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };
    }

    protected static void styleTable(JTable table) {

        table.setRowHeight(38);
        table.setFont(AuthUI.font(Font.PLAIN, 15));
        table.setForeground(Theme.TEXT);
        table.setBackground(Theme.TABLE_ROW);
        table.setGridColor(new Color(70, 32, 130));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(Theme.TABLE_SEL);
        table.setSelectionForeground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 42));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc,
                    int r, int c) {

                super.getTableCellRendererComponent(
                        t, v, false, false, r, c);

                setText(v == null ? "" : v.toString().toUpperCase());
                setOpaque(true);
                setBackground(Theme.TABLE_HEAD);
                setForeground(Color.WHITE);
                setFont(AuthUI.font(Font.BOLD, 13));
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(new CompoundBorder(
                        new MatteBorder(0, 0, 2, 0, AuthUI.MAGENTA),
                        new EmptyBorder(0, 12, 0, 12)));
                return this;
            }
        });

        // row hover highlight
        table.putClientProperty("hoverRow", -1);

        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint());
                Object old = table.getClientProperty("hoverRow");
                if (old == null || ((Integer) old).intValue() != r) {
                    table.putClientProperty("hoverRow", r);
                    table.repaint();
                }
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                table.putClientProperty("hoverRow", -1);
                table.repaint();
            }
        });

        table.setDefaultRenderer(Object.class,
                new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc,
                    int r, int c) {

                super.getTableCellRendererComponent(
                        t, v, sel, false, r, c);

                setBorder(new EmptyBorder(0, 12, 0, 12));
                setOpaque(true);

                Object hr = t.getClientProperty("hoverRow");
                boolean hover = hr instanceof Integer
                        && ((Integer) hr).intValue() == r;

                setBackground(sel ? Theme.TABLE_SEL
                        : hover ? Theme.TABLE_HOVER
                        : (r % 2 == 0 ? Theme.TABLE_ROW
                                      : Theme.TABLE_ALT));

                String s = v == null ? "" : v.toString();
                Color fg = Theme.TEXT;

                if (!sel) {
                    if (s.equals("Overdue")) fg = new Color(255, 130, 160);
                    else if (s.equals("Available")
                            || s.equals("Returned"))
                        fg = new Color(130, 240, 190);
                    else if (s.equals("Borrowed"))
                        fg = new Color(255, 200, 120);
                } else {
                    fg = Color.WHITE;
                }

                setForeground(fg);
                setFont(AuthUI.font(
                        s.equals("Overdue") || s.equals("Available")
                        || s.equals("Returned") || s.equals("Borrowed")
                                ? Font.BOLD : Font.PLAIN, 15));
                return this;
            }
        });
    }

    // dark scroll pane that matches the glass theme
    protected static JScrollPane tableScroll(JTable table) {

        JScrollPane sp = new JScrollPane(table);

        sp.setBorder(new LineBorder(new Color(150, 45, 195, 120), 1));
        sp.setBackground(Theme.TABLE_HEAD);
        sp.getViewport().setBackground(Theme.TABLE_ROW);

        sp.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        sp.getVerticalScrollBar().setUnitIncrement(18);

        sp.getHorizontalScrollBar().setUI(new DarkScrollBarUI());
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));

        return sp;
    }

    // glass card + table, used by the Items / Borrowers / Loans pages
    protected static JComponent tableCard(JTable table) {

        GlassSurface card = new GlassSurface(new BorderLayout());
        card.setBorder(new EmptyBorder(14, 14, 14, 14));
        card.add(tableScroll(table), BorderLayout.CENTER);
        return card;
    }
}

class DarkScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {

    @Override
    protected void configureScrollBarColors() {
        thumbColor = new Color(150, 45, 195);
        trackColor = new Color(30, 10, 70);
    }

    private JButton zero() {
        JButton b = new JButton();
        Dimension d = new Dimension(0, 0);
        b.setPreferredSize(d);
        b.setMinimumSize(d);
        b.setMaximumSize(d);
        return b;
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return zero();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return zero();
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        g.setColor(trackColor);
        g.fillRect(r.x, r.y, r.width, r.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) return;
        g.setColor(isDragging || isThumbRollover()
                ? AuthUI.MAGENTA : thumbColor);
        g.fillRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4);
    }
}

// ---------------------------------------------------------------------
//  BACKGROUND IMAGE DATA (glossy purple ribbon, embedded JPEG 1440x776)
//  Clean version: no login card and no "Welcome back" text inside the
//  picture, so it does not double up with the real card drawn by the app.
// ---------------------------------------------------------------------

class LoginBgData {

    private static java.awt.image.BufferedImage image;
    private static boolean tried;

    static synchronized java.awt.image.BufferedImage get() {
        if (!tried) {
            tried = true;
            try {
                byte[] bytes = java.util.Base64.getDecoder()
                        .decode(String.join("", PARTS));
                image = javax.imageio.ImageIO.read(
                        new java.io.ByteArrayInputStream(bytes));
            } catch (Exception ex) {
                System.err.println("Could not load background: "
                        + ex.getMessage());
            }
        }
        return image;
    }

    private static final String[] PARTS = {
        "/9j/4AAQSkZJRgABAQAAAQABAAD/2wBDAAQDAwMDAgQDAwMEBAQFBgoGBgUFBgwICQcKDgwPDg4MDQ0PERYTDxAVEQ0NExoTFRcYGRkZDxIbHRsYHRYYGRj/2wBDAQQEBAYF",
        "BgsGBgsYEA0QGBgYGBgYGBgYGBgYGBgYGBgYGBgYGBgYGBgYGBgYGBgYGBgYGBgYGBgYGBgYGBgYGBj/wAARCAMIBaADASIAAhEBAxEB/8QAHwAAAQUBAQEBAQEAAAAAAAAA",
        "AAECAwQFBgcICQoL/8QAtRAAAgEDAwIEAwUFBAQAAAF9AQIDAAQRBRIhMUEGE1FhByJxFDKBkaEII0KxwRVS0fAkM2JyggkKFhcYGRolJicoKSo0NTY3ODk6Q0RFRkdISUpT",
        "VFVWV1hZWmNkZWZnaGlqc3R1dnd4eXqDhIWGh4iJipKTlJWWl5iZmqKjpKWmp6ipqrKztLW2t7i5usLDxMXGx8jJytLT1NXW19jZ2uHi4+Tl5ufo6erx8vP09fb3+Pn6/8QA",
        "HwEAAwEBAQEBAQEBAQAAAAAAAAECAwQFBgcICQoL/8QAtREAAgECBAQDBAcFBAQAAQJ3AAECAxEEBSExBhJBUQdhcRMiMoEIFEKRobHBCSMzUvAVYnLRChYkNOEl8RcYGRom",
        "JygpKjU2Nzg5OkNERUZHSElKU1RVVldYWVpjZGVmZ2hpanN0dXZ3eHl6goOEhYaHiImKkpOUlZaXmJmaoqOkpaanqKmqsrO0tba3uLm6wsPExcbHyMnK0tPU1dbX2Nna4uPk",
        "5ebn6Onq8vP09fb3+Pn6/9oADAMBAAIRAxEAPwD4hooor9EKCiiigAooooAKKKKACiinUANoop22gAWnUUUFBRRRQAUUUUAFFFFABRRRQAUUUUAFOoooKCiiigAooooAKKKK",
        "DQKKKKACiiigAooooAKKKKACiiigAooooAKKKdQUFFFFABRRRQAUUUUAFFFFADqKKKCgooooAKKKKACiiigAp1FFUUFFFFABRRRQAUUUUAFFFFABRRRQUFFFFABRRRQAUUUU",
        "AFFFOoAKKKKCgooooAKKKKACiiigAooooAdRRRQUFFFFABRRRQAUUUUAFFFFABTqbTqACnfdptFADt1NanUbaACiiipAdRTadQUFFFNoAdRTaKAHUUUUAFFFFABRRRQAUUUU",
        "GgUUUUAFFFFABRRTqoAooooKCiiigAooooKCiiigAooooAKKKKACiiigAooooAKKKKACinUUAFFOptBQ6m0U6gBtOoooAKKKKACiiigAooooAKKKKACiinUFBRRRQUFFFFAB",
        "RRRQAUUUUAFFFFABRRRQAUUUUAYNFFFSfNhRRRQAUUUUAFFFOoAKbRRQA5adTdtOoKCiiigAooooAKKKKACiiigAooooAKKKdQAUUUUFBRRRQAUUUUGgUUUUAFFFFABRRRQA",
        "UUUUAFFFFABRRRQAUUUUFDqKKKACiiigAooooAKKKKACnUUUFBRRRQAUUUUAFFFFABTqbTqooKKKKACiiigAooooAKKKKACiiigoKKKKACiiigAooooAKKKKAHUUUUFBRRRQ",
        "AUUUUAFFFFABRRRQAU6iigoKKKKACiiigAooooAKKKKACiiigAp1FG6gAooo20AOp1N/goqQHUU2igoKdRRQAU2nU2gAp1FFABRRRQAUUUUAFFFFBoFFFFABRRRQAUUUUAOo",
        "ptOqigooooAKKKKCgooooAKKKKACiiigAooooAKKKKACiiigAoop1ADadtop1BQUUUUANp1FFABRRRQAUUUUAFFFFABRRRQAUUU6goKKKKACiiigoKKKKACiiigAooooAKKK",
        "KACiiigAoooqgMGiiisz5sKKKKACiinUAFFNooAKdtoWnUAFFFFBQUUUUAFFFFABRRRQAUUUUAFFFOoAKKKKCgooooAKKKKDQKKKKACiiigAooooAKKKKACiiigAooooKCii",
        "igAp1FFABRRRQAUUUUAFFFFABRRTqCgooooAKKKKACiiigAoop1UUFFFFABRRRQAUUUUAFFFFABRRRQUFFFFABRRRQAUUUUAFFFFABTqKKCgooooAKKKKACiiigAooooAKdR",
        "RQAUUUUFBRRRQAUUUUAFFFFABRTqbQAU7+Om06gAooooAKdRTqAG0U6m1JQ6iiigAoptOoAKKbTqACiiigAooooAKKKKDQKKKKACiiigAooooAKdTadVFBRRRQAUUUUFBRRR",
        "QAUUUUAFFFFABRRRQAUUUUAFFFOoAbTqbTqAChaKKCh1Np1FABTaKdQAUUUUAFFFFABRRRQAUUUUAFFFOoKG06iigAooooKCiiigAooooAKKKKACiiigAooooAKKKKoAp1FF",
        "AHP0UUVmfNhRRTqACim0UAFOWhaKAHUUUUFBRRRQAUUUUAFFFFABRRRQAUUUUAFOoooKCiiigAooooAKKKKDQKKKKACiiigAooooAKKKKACiiigAooooAKdRRQUFFFFABRRR",
        "QAUUUUAFFFOoKCiiigAooooAKKKKACiilNABR2ooqig96KKKACiiigAoo70UAFFFFBQUUUUAFFFFABRR3ooAKKO9FABS0UtABRRRQUAooooAKKKO9ABRRRQAU6iigAooooKC",
        "iiigAooooAO9FFFABR3ooxQALzTttH8VO/76oAbto605qOKAG9KctFH8VAC0UtFSUHem06igApKWkoAKXtSUtABRRRQAUUUUAFAoooNAo7UUUAFFFFAC0UlLQAUUU6qKCiii",
        "gAooooKCiiigAooooAKKKKACiiigAooooAKKKKACiinUANp1FFABRTqbQUFOptOoAKKKKACiiigAooooAKKKKCgop1NoAdRRRQAUUUUFBRRRQAUUUUAFFFFABRRRQAUUUUAF",
        "FFFABRRTqoAooooA5+iiisz5sKKdTaAHU2inbaABfuU6m06goKKKKACiiigAooooAKKKKACiiigAp1FFBQUUUUAFFFFABRRRQaBRRRQAUUUUAFFFFABRRRQAUUUUFBRRRQAU",
        "UU6gAooooAKKKKACiiigAoop1BQUUUUAFFFFABRRRQAUUUUAOpDS0hqigoo70UAFFFFABRRRQAUUfSigAooo7UFBRRRQAUUUUAFFFFABRR2p1ABRRRQUFFFHegAooooAKKKK",
        "ACiindqACjvRRQUFFFFABRRRQAUdqKKACiiigAooooAdS7qTpRQA403/AIFTqNtAAv3aWkWlqShaSl7U2gB1FFJQAtNpaWgBKWiigAooooAKKKKDQKKKKACiiigAooooAKWk",
        "p9UUFFFFABRRRQAUUUUFBRRRQAUUUUAFFFFABRRRQAUUUUAFFFFABRRTqACiinUFDadRRQAUUUUAFFFFABRRRQAUUUUAFFFFBQU6m06gAooooKCiiigAooooAKKKKACiiigA",
        "ooooAKKKKACiinVQBRRRQAUUUVRRz9OptFYnzIUUU6gAWnUUUFBRRRQAUUUUAFFFFABRRRQAUUUUAFOptOoKCiiigAooooAKKKKDQKKKKACiiigAooooAKKKKACiiigAoooo",
        "AKKKdQUFFFFABRRRQAUUUUAFFFFADqKKKCgooooAKKKKACiiigAp1Np1UUFIetLSd6ACiiigAooooAKO9GaO/agAHWjFH1xmjj8KADtR2oo5NA0HU0e9B9KBntzQFw/CijHU",
        "Dn6UHJHpQFwNFJ1/xoB570DHUv40Dpz0o9u5oABijrRR6CgA9elHYUdKD60DuFHaigc8D+VAXCij/wDVRQMO9O7Ug64zS44yfSgA/Cijv1oHAxigLhRS/hik6jigdwoo/Dmj",
        "qKAuFHNGDjIoPr2oC4dKO9LSccECgYvWl+tAoHFArhQO2KMdMmgZPXigY7vS0mD0459KMcVIC0Unfnj3pCTkCgocaKT6Uds0AHSlHSk69B+NBOTg/pQA40UHnPajr60AHaj9",
        "KWk6tnFABRRnPQUYzQOwd6KMfj6Uduo9KCrh2opcdRRigYlFFHagAo70UUFBT6SlqgCiiigAooooKCiiigAooooAKKKKACiiigAooooAKKKKACnUUUAFOptFBQUU6m0AOooo",
        "oAKKKKACiiigAooooAKKKKCgoop1ABRRRQAUUUUFBRRRQAUUUUAFFFFABRRRQAUUUUAFFFFUA6iiigoKKKKoAooooA5+nU2isT5kdRTqKCgooooAKKKKACiiigAooooAKKKK",
        "ACiinUAFFFFBQUUUUAFFFFBoFFFFABRRRQAUUUUAFFFFABRRRQAUUUUAFFFFBQ6iiigAooooAKKKKACiiigAp1Np1BQUUUUAFFFFABRRRQAUU6iqKCiiigApO9LSd6ACiiig",
        "AoooHWgAPtRxjAoo6c4FABz1zR9enrSZ5z+tL60ABxmjjqOlHGaOcemaCgHvR7jOaOi+1H4UEh+VHbJHWjr0oNAB/Kj6UnHrS85NBQo6dKX6fnSDp3pee1AAOuPajpQaCMnv",
        "QAHP/wBag0AZPHWjkDrQAd+aCPTv70mMHjmlzxjNAAcUDGeaABnpij8aCkKPvY9aXBGQKQZzwKXigAxz1/Kjtx0o6DNA+tAB/Kj/ADijt1o4JPNAAc4yD+tB6cUEDPakHXig",
        "BaOCCKO3SjHY/WgAPA5oyc8Ud/ejk9BQNDhgqOKO1HSjnp/OgEGOc0AZ96OvpQOW4/WgYo/l7Uvc9qDjk9KToOmaTAX8KO/XBoxxjNHc8dfWkUH4Gijnb1oHfmgABP496B1o",
        "J4zR/F1NADj+lHHTFGQRj+VHA5FAB7DrSjGSRSZFBx3NAC8HjJ+lIfY0DrijmgoPelA/OkHJpw4GMGgaD/ODRigdORx70H1oGJ2yaSlpKBoWkp1JVDFpaSloAKKKKCgooooA",
        "KKKKACiiigAooooAKKKKAHU2iigAop1NoAdTqbRQUOooooAbTqKKACiiigAooooAKKKKACiiigoKKKKACnUUUAFFFFBQUUUUAFFFFABRRRQAUUUUAFFFFABRRRVAFOoooAKK",
        "KKCgoooqgCiiigDn6cv36NtOrE+ZCiiigoKKKKACiiigAooooAKKKKACiiigB1FFFBQUUUUAFFFFBoFFFFABRRRQAUUUUAFFFFABRRRQAUUUUAFFFFBQU6m06gAooooAKKKK",
        "ACiiigAp1Np1BQUUUUAFFFFABRRRQAUUU6gAoooqigooooAKTvS0lABRRRQAUUUUDDHGaOc/zo4/CigQUcf/AK6DgHpR34oAAR6e1Hpig/5NGecD9DQO4vak/L8aOMHFH1FA",
        "gz1z+lHUcE0dDS9vegBByc9KBx3PPNA5+tH480FDhjHtSZG32pB1+nejqaBpC7jyc0bu+eRSUentQMXJznIpOc0dTRyMUAHbrRk/pRjHOaOtACrkg0uSOtIPwpeaAAHjI60A",
        "n1oz6jH40evFNDQZOBzQSTxzRzmjtTGGSOnNKcjvSY9qTt0FADsn1oB55pOfSj3xQAZIxk+/SlBPekOcdKO5xQA7vjrQQBxRn8aTtipEhy5paTvS9M9jTYdQPuaVeDSDHQdq",
        "O/pSGOB45BowRQff9KT9akBe5/xo/WjqOTRn8qCg4o59aO3Sjnt2oAMH8+1HU/zo7eoo5wOMUAO7elHGcfyoHftRz0FAATg9CaX8OaTp0xR70DQe59KX3GaTp3o4x60DAE56",
        "U4dMnNNxnFOOcUDQlB+nNL3z6e1B78UDEpaMUVRQUUUUAFLSUtBQUUUUAFFFFABRRRQAUUUUAFFFFABRRRQAUU6m0AFOoooKCnUU2gB1FFFABRRRQAUUUUAFFFFABRRRQUFF",
        "OptADqKKKACiiigoKKKKACiiigAooooAKKKKACiiigAoooqgCnU2igB1FFFBQUUUVQBRRRQAU6iigDBooorE+bCiiigAooooAKKKKACiiigAooooAKdTadQUFFFFABRRRQAU",
        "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"
    };
}