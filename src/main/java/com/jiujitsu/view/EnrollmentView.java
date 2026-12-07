package com.jiujitsu.view;

import com.jiujitsu.dao.EnrollmentDAO;
import com.jiujitsu.model.Enrollment;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class EnrollmentView extends JFrame {
    private final EnrollmentDAO dao = new EnrollmentDAO();
    private JTextField txtNo, txtDate, txtMemberNo, txtClassNo;
    private JTable table;
    private DefaultTableModel model;

    public EnrollmentView() {
        setTitle("주짓수 도장 수강 관리");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        createUI();
        loadEnrollments();
    }

    private void createUI() {
        setLayout(new BorderLayout(10, 10));
        JLabel title = new JLabel("주짓수 도장 수강 관리", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 26));
        title.setForeground(new Color(35, 65, 100));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 15, 0));

        JPanel input = new JPanel(new GridLayout(4, 2, 10, 8));
        input.setBorder(BorderFactory.createTitledBorder("수강 정보"));
        txtNo = new JTextField();
        txtDate = new JTextField(LocalDate.now().toString());
        txtMemberNo = new JTextField();
        txtClassNo = new JTextField();
        addField(input, "수강번호", txtNo);
        addField(input, "신청일 (YYYY-MM-DD)", txtDate);
        addField(input, "회원번호", txtMemberNo);
        addField(input, "수업번호", txtClassNo);

        JPanel buttons = new JPanel(new GridLayout(1, 5, 10, 10));
        JButton insert = button("수강 등록");
        JButton update = button("정보 수정");
        JButton delete = button("수강 삭제");
        JButton refresh = button("새로고침");
        JButton clear = button("입력 초기화");
        buttons.add(insert); buttons.add(update); buttons.add(delete); buttons.add(refresh); buttons.add(clear);
        insert.addActionListener(e -> insertEnrollment());
        update.addActionListener(e -> updateEnrollment());
        delete.addActionListener(e -> deleteEnrollment());
        refresh.addActionListener(e -> loadEnrollments());
        clear.addActionListener(e -> clearFields());

        JPanel header = new JPanel(new BorderLayout(10, 12));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        header.add(title, BorderLayout.NORTH);
        header.add(input, BorderLayout.CENTER);
        header.add(buttons, BorderLayout.SOUTH);

        model = new DefaultTableModel(new String[]{"수강번호", "신청일", "회원번호", "수업번호"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                txtNo.setText(String.valueOf(model.getValueAt(row, 0)));
                txtDate.setText(String.valueOf(model.getValueAt(row, 1)));
                txtMemberNo.setText(String.valueOf(model.getValueAt(row, 2)));
                txtClassNo.setText(String.valueOf(model.getValueAt(row, 3)));
            }
        });
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("수강 목록"));
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
    }

    private void addField(JPanel panel, String label, JTextField field) {
        panel.add(new JLabel(label)); panel.add(field);
    }
    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(35, 65, 100)); b.setForeground(Color.WHITE);
        return b;
    }
    private Enrollment readForm() {
        String no = txtNo.getText().trim();
        String memberNo = txtMemberNo.getText().trim();
        String classNo = txtClassNo.getText().trim();
        if (no.isEmpty() || memberNo.isEmpty() || classNo.isEmpty() || txtDate.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "모든 항목을 입력해 주세요."); return null;
        }
        try {
            return new Enrollment(no, LocalDate.parse(txtDate.getText().trim()), memberNo, classNo);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "신청일은 YYYY-MM-DD 형식으로 입력해 주세요."); return null;
        }
    }
    private void insertEnrollment() {
        Enrollment enrollment = readForm(); if (enrollment == null) return;
        if (dao.insert(enrollment)) { JOptionPane.showMessageDialog(this, "수강 등록이 완료되었습니다."); loadEnrollments(); clearFields(); }
        else JOptionPane.showMessageDialog(this, "등록에 실패했습니다. 수강번호 중복 또는 회원번호·수업번호를 확인해 주세요.");
    }
    private void updateEnrollment() {
        Enrollment enrollment = readForm(); if (enrollment == null) return;
        if (dao.update(enrollment)) { JOptionPane.showMessageDialog(this, "수강 정보가 수정되었습니다."); loadEnrollments(); }
        else JOptionPane.showMessageDialog(this, "수정할 수강 정보를 찾지 못했거나 수정에 실패했습니다.");
    }
    private void deleteEnrollment() {
        String no = txtNo.getText().trim();
        if (no.isEmpty()) { JOptionPane.showMessageDialog(this, "삭제할 수강번호를 입력하거나 목록에서 선택해 주세요."); return; }
        int answer = JOptionPane.showConfirmDialog(this, "수강번호 " + no + "을(를) 삭제할까요?", "삭제 확인", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            if (dao.delete(no)) { JOptionPane.showMessageDialog(this, "수강 정보가 삭제되었습니다."); loadEnrollments(); clearFields(); }
            else JOptionPane.showMessageDialog(this, "삭제에 실패했습니다. 해당 수강 내역에 출석 기록이 있는지 확인해 주세요.");
        }
    }
    private void loadEnrollments() {
        model.setRowCount(0);
        for (Enrollment e : dao.findAll()) model.addRow(new Object[]{e.getEnrollmentNo(), e.getEnrollDate(), e.getMemberNo(), e.getClassNo()});
    }
    private void clearFields() {
        txtNo.setText(""); txtDate.setText(LocalDate.now().toString()); txtMemberNo.setText(""); txtClassNo.setText(""); table.clearSelection();
    }
}
