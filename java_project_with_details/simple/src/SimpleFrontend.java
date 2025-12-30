package simple;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.ArrayList;

public class SimpleFrontend {

    JFrame frame;
    JTextField nameField, rollField, branchField, collegeField;
    JTextArea outputArea;

    // Local storage
    ArrayList<String> studentList = new ArrayList<>();

    // JDBC Database Config
    String url = "jdbc:mysql://localhost:3306/studentdb"; // change DB name if needed
    String user = "root"; // your MySQL username
    String pass = "password"; // your MySQL password

    public SimpleFrontend() {

        frame = new JFrame("Student Management System");
        frame.setSize(520, 600);
        frame.setLayout(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(new Color(240, 248, 255));

        JLabel title = new JLabel("STUDENT MANAGEMENT SYSTEM", JLabel.CENTER);
        title.setBounds(50, 15, 420, 35);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(0, 70, 140));
        frame.add(title);

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);
        Border fieldBorder = new LineBorder(new Color(100, 149, 237), 1, true);

        JLabel label1 = new JLabel("Enter Name:");
        label1.setBounds(70, 70, 150, 30);
        label1.setFont(labelFont);
        frame.add(label1);

        nameField = new JTextField();
        nameField.setBounds(220, 70, 200, 30);
        nameField.setFont(fieldFont);
        nameField.setBorder(fieldBorder);
        frame.add(nameField);

        JLabel label2 = new JLabel("Enter Roll No:");
        label2.setBounds(70, 120, 150, 30);
        label2.setFont(labelFont);
        frame.add(label2);

        rollField = new JTextField();
        rollField.setBounds(220, 120, 200, 30);
        rollField.setFont(fieldFont);
        rollField.setBorder(fieldBorder);
        frame.add(rollField);

        JLabel label3 = new JLabel("Enter Branch:");
        label3.setBounds(70, 170, 150, 30);
        label3.setFont(labelFont);
        frame.add(label3);

        branchField = new JTextField();
        branchField.setBounds(220, 170, 200, 30);
        branchField.setFont(fieldFont);
        branchField.setBorder(fieldBorder);
        frame.add(branchField);

        JLabel label4 = new JLabel("Enter College:");
        label4.setBounds(70, 220, 150, 30);
        label4.setFont(labelFont);
        frame.add(label4);

        collegeField = new JTextField();
        collegeField.setBounds(220, 220, 200, 30);
        collegeField.setFont(fieldFont);
        collegeField.setBorder(fieldBorder);
        frame.add(collegeField);

        JButton button = new JButton("SUBMIT");
        button.setBounds(210, 280, 120, 35);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(new Color(0, 120, 215));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        frame.add(button);

        outputArea = new JTextArea();
        outputArea.setBounds(70, 330, 380, 200);
        outputArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        outputArea.setBorder(new TitledBorder("Student Details"));
        outputArea.setEditable(false);
        frame.add(outputArea);

        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = nameField.getText().trim();
                String roll = rollField.getText().trim();
                String branch = branchField.getText().trim();
                String college = collegeField.getText().trim();

                if (name.isEmpty() || roll.isEmpty() || branch.isEmpty() || college.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Please fill in all fields!", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                new Thread(() -> {
                    try {
                        String student = String.format("Name: %s | Roll: %s | Branch: %s | College: %s", name, roll, branch, college);
                        studentList.add(student);

                        SwingUtilities.invokeLater(() -> {
                            StringBuilder sb = new StringBuilder();
                            for (String s : studentList) sb.append(s).append("\n");
                            outputArea.setText(sb.toString());
                            nameField.setText("");
                            rollField.setText("");
                            branchField.setText("");
                            collegeField.setText("");
                        });

                        Class.forName("com.mysql.cj.jdbc.Driver");
                        Connection con = DriverManager.getConnection(url, user, pass);
                        String query = "INSERT INTO students(name, roll, branch, college) VALUES(?, ?, ?, ?)";
                        PreparedStatement stmt = con.prepareStatement(query);
                        stmt.setString(1, name);
                        stmt.setString(2, roll);
                        stmt.setString(3, branch);
                        stmt.setString(4, college);
                        stmt.executeUpdate();
                        con.close();

                        SwingUtilities.invokeLater(() ->
                                JOptionPane.showMessageDialog(frame, "Student saved to Database successfully!")
                        );

                    } catch (Exception ex) {
                        SwingUtilities.invokeLater(() ->
                                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage())
                        );
                    }
                }).start();
            }
        });
    }

    public void showWindow() {
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SimpleFrontend app = new SimpleFrontend();
        app.showWindow();
    }
}
