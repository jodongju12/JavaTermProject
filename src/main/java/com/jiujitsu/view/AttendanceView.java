package com.jiujitsu.view;

import com.jiujitsu.dao.AttendanceDAO;
import com.jiujitsu.model.Attendance;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class AttendanceView extends JFrame {
    private final AttendanceDAO dao = new AttendanceDAO();
    private JTextField txtNo, txtDate, txtEnrollmentNo;
    private JComboBox<String> cmbStatus;
    private JTable table;
    private DefaultTableModel model;

    public AttendanceView() {
        setTitle("주짓수 도장 출석 관리");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        createUI();
        loadAttendances();
    }

    private void createUI() {
        setLayout(new BorderLayout(10, 10));
        JLabel title = new JLabel("주짓수 도장 출석 관리", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 26));
        title.setForeground(new Color(35, 65, 100));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 15, 0));

        JPanel input = new JPanel(new GridLayout(4, 2, 10, 8));
        input.setBorder(BorderFactory.createTitledBorder("출석 정보"));
        txtNo = new JTextField();
        txtDate = new JTextField(LocalDate.now().toString());
        cmbStatus = new JComboBox<>(new String[]{"출석", "지각", "결석"});
        txtEnrollmentNo = new JTextField();
        addField(input, "출석번호", txtNo);
        addField(input, "출석일 (YYYY-MM-DD)", txtDate);
        addField(input, "출석 상태", cmbStatus);
        addField(input, "수강번호", txtEnrollmentNo);

        JPanel buttons = new JPanel(new GridLayout(1, 5, 10, 10));
        JButton insert = button("출석 등록");
        JButton update = button("정보 수정");
        JButton delete = button("출석 삭제");
        JButton refresh = button("새로고침");
        JButton clear = button("입력 초기화");
        buttons.add(insert); buttons.add(update); buttons.add(delete); buttons.add(refresh); buttons.add(clear);
        insert.addActionListener(e -> insertAttendance());
        update.addActionListener(e -> updateAttendance());
        delete.addActionListener(e -> deleteAttendance());
        refresh.addActionListener(e -> loadAttendances());
        clear.addActionListener(e -> clearFields());

        JPanel header = new JPanel(new BorderLayout(10, 12));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        header.add(title, BorderLayout.NORTH);
        header.add(input, BorderLayout.CENTER);
        header.add(buttons, BorderLayout.SOUTH);

        model = new DefaultTableModel(new String[]{"출석번호", "출석일", "출석 상태", "수강번호"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                txtNo.setText(String.valueOf(model.getValueAt(row, 0)));
                txtDate.setText(String.valueOf(model.getValueAt(row, 1)));
                cmbStatus.setSelectedItem(String.valueOf(model.getValueAt(row, 2)));
                txtEnrollmentNo.setText(String.valueOf(model.getValueAt(row, 3)));
            }
        });
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("출석 목록"));
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
    }

    private void addField(JPanel panel, String label, JComponent field) {
        panel.add(new JLabel(label)); panel.add(field);
    }

    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(35, 65, 100)); b.setForeground(Color.WHITE);
        return b;
    }

    private Attendance readForm() {
        String no = txtNo.getText().trim();
        String enrollmentNo = txtEnrollmentNo.getText().trim();
        String dateText = txtDate.getText().trim();
        if (no.isEmpty() || enrollmentNo.isEmpty() || dateText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "모든 항목을 입력해 주세요."); return null;
        }
        try {
            return new Attendance(no, LocalDate.parse(dateText), String.valueOf(cmbStatus.getSelectedItem()), enrollmentNo);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "출석일은 YYYY-MM-DD 형식으로 입력해 주세요."); return null;
        }
    }

    private void insertAttendance() {
        Attendance attendance = readForm(); if (attendance == null) return;
        if (dao.insert(attendance)) {
            JOptionPane.showMessageDialog(this, "출석 등록이 완료되었습니다."); loadAttendances(); clearFields();
        } else JOptionPane.showMessageDialog(this, "등록에 실패했습니다. 출석번호 중복 또는 수강번호를 확인해 주세요.");
    }

    private void updateAttendance() {
        Attendance attendance = readForm(); if (attendance == null) return;
        if (dao.update(attendance)) {
            JOptionPane.showMessageDialog(this, "출석 정보가 수정되었습니다."); loadAttendances();
        } else JOptionPane.showMessageDialog(this, "수정할 출석 정보를 찾지 못했거나 수정에 실패했습니다.");
    }

    private void deleteAttendance() {
        String no = txtNo.getText().trim();
        if (no.isEmpty()) { JOptionPane.showMessageDialog(this, "삭제할 출석번호를 입력하거나 목록에서 선택해 주세요."); return; }
        int answer = JOptionPane.showConfirmDialog(this, "출석번호 " + no + "을(를) 삭제할까요?", "삭제 확인", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            if (dao.delete(no)) { JOptionPane.showMessageDialog(this, "출석 정보가 삭제되었습니다."); loadAttendances(); clearFields(); }
            else JOptionPane.showMessageDialog(this, "삭제에 실패했습니다.");
        }
    }

    private void loadAttendances() {
        model.setRowCount(0);
        for (Attendance a : dao.findAll()) model.addRow(new Object[]{a.getAttendanceNo(), a.getAttendDate(), a.getAttendStatus(), a.getEnrollmentNo()});
    }

    private void clearFields() {
        txtNo.setText(""); txtDate.setText(LocalDate.now().toString()); cmbStatus.setSelectedIndex(0);
        txtEnrollmentNo.setText(""); table.clearSelection();
    }
}
