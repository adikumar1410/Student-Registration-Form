import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

public class StudentRegistrationForm extends JFrame implements ActionListener {
    JLabel lblTitle, lblName, lblRoll, lblDept, lblEmail, lblContact;
    JTextField txtName, txtRoll, txtDept, txtEmail, txtContact;
    JButton btnSubmit, btnReset, btnView;
    Connection con;
    PreparedStatement pst;

    StudentRegistrationForm() {
        setTitle("Student Registration Form");
        setSize(450, 400);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        lblTitle = new JLabel("STUDENT REGISTRATION FORM", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitle.setBounds(50, 10, 330, 30);

        lblName = new JLabel("Name:");
        lblRoll = new JLabel("Roll No:");
        lblDept = new JLabel("Department:");
        lblEmail = new JLabel("Email:");
        lblContact = new JLabel("Contact:");

        lblName.setBounds(50, 60, 100, 25);
        lblRoll.setBounds(50, 100, 100, 25);
        lblDept.setBounds(50, 140, 100, 25);
        lblEmail.setBounds(50, 180, 100, 25);
        lblContact.setBounds(50, 220, 100, 25);

        txtName = new JTextField();
        txtRoll = new JTextField();
        txtDept = new JTextField();
        txtEmail = new JTextField();
        txtContact = new JTextField();

        txtName.setBounds(150, 60, 200, 25);
        txtRoll.setBounds(150, 100, 200, 25);
        txtDept.setBounds(150, 140, 200, 25);
        txtEmail.setBounds(150, 180, 200, 25);
        txtContact.setBounds(150, 220, 200, 25);

        btnSubmit = new JButton("Submit");
        btnReset = new JButton("Reset");
        btnView = new JButton("View Records");

        btnSubmit.setBounds(50, 270, 100, 30);
        btnReset.setBounds(170, 270, 100, 30);
        btnView.setBounds(290, 270, 120, 30);

        add(lblTitle);
        add(lblName); add(txtName);
        add(lblRoll); add(txtRoll);
        add(lblDept); add(txtDept);
        add(lblEmail); add(txtEmail);
        add(lblContact); add(txtContact);
        add(btnSubmit); add(btnReset); add(btnView);

        btnSubmit.addActionListener(this);
        btnReset.addActionListener(this);
        btnView.addActionListener(this);

        connectDB();
    }

    void connectDB() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/studentdb", "root", "yourpassword");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database Connection Failed: " + e.getMessage());
        }
    }

    boolean validateFields() {
        if (txtName.getText().isEmpty() || txtRoll.getText().isEmpty() ||
            txtDept.getText().isEmpty() || txtEmail.getText().isEmpty() || txtContact.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!");
            return false;
        }
        if (!txtEmail.getText().contains("@")) {
            JOptionPane.showMessageDialog(this, "Invalid Email!");
            return false;
        }
        if (!txtContact.getText().matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Contact must be 10 digits!");
            return false;
        }
        return true;
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSubmit) {
            if (!validateFields()) return;
            try {
                pst = con.prepareStatement("INSERT INTO students(name, roll, dept, email, contact) VALUES(?,?,?,?,?)");
                pst.setString(1, txtName.getText());
                pst.setString(2, txtRoll.getText());
                pst.setString(3, txtDept.getText());
                pst.setString(4, txtEmail.getText());
                pst.setString(5, txtContact.getText());
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student Registered Successfully!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } 
        else if (e.getSource() == btnReset) {
            txtName.setText(""); txtRoll.setText("");
            txtDept.setText(""); txtEmail.setText(""); txtContact.setText("");
        } 
        else if (e.getSource() == btnView) {
            new ViewRecords();
        }
    }

    public static void main(String[] args) {
        new StudentRegistrationForm().setVisible(true);
    }
}

class ViewRecords extends JFrame {
    JTable table;
    Connection con;
    ViewRecords() {
        setTitle("Student Records");
        setSize(500, 300);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] cols = {"Name", "Roll", "Department", "Email", "Contact"};
        String[][] data = new String[50][5];
        int i = 0;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/studentdb", "root", "yourpassword");
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM students");
            while (rs.next()) {
                data[i][0] = rs.getString("name");
                data[i][1] = rs.getString("roll");
                data[i][2] = rs.getString("dept");
                data[i][3] = rs.getString("email");
                data[i][4] = rs.getString("contact");
                i++;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading records: " + e.getMessage());
        }

        table = new JTable(data, cols);
        add(new JScrollPane(table));
        setVisible(true);
    }
}
