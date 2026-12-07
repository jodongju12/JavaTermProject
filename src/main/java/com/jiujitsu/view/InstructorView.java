package com.jiujitsu.view;

import com.jiujitsu.dao.InstructorDAO;
import com.jiujitsu.model.Instructor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InstructorView extends JFrame {
    private final InstructorDAO dao = new InstructorDAO();
    private JTextField txtNo, txtName, txtPhone, txtPosition;
    private JTable table;
    private DefaultTableModel model;

    public InstructorView() {
        setTitle("주짓수 도장 강사 관리 시스템");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        createUI();
        loadInstructors();
    }

    private void createUI() {
        setLayout(new BorderLayout(10, 10));
        JLabel title = new JLabel("주짓수 도장 강사 관리", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 26));
        title.setForeground(new Color(35, 65, 100));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 12, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("강사 정보"));
        txtNo = new JTextField();
        txtName = new JTextField();
        txtPhone = new JTextField();
        txtPosition = new JTextField();
        addField(inputPanel, "강사번호", txtNo);
        addField(inputPanel, "이름", txtName);
        addField(inputPanel, "전화번호", txtPhone);
        addField(inputPanel, "직책", txtPosition);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        JButton btnInsert = createButton("강사 등록");
        JButton btnUpdate = createButton("정보 수정");
        JButton btnDelete = createButton("강사 삭제");
        JButton btnRefresh = createButton("새로고침");
        JButton btnClear = createButton("입력 초기화");
        buttonPanel.add(btnInsert);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnClear);

        JPanel header = new JPanel(new BorderLayout(10, 15));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        header.add(title, BorderLayout.NORTH);
        header.add(inputPanel, BorderLayout.CENTER);
        header.add(buttonPanel, BorderLayout.SOUTH);

        String[] columns = {"강사번호", "이름", "전화번호", "직책"};
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("맑은 고딕", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(45, 80, 115));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("강사 목록"));

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        btnInsert.addActionListener(e -> insertInstructor());
        btnUpdate.addActionListener(e -> updateInstructor());
        btnDelete.addActionListener(e -> deleteInstructor());
        btnRefresh.addActionListener(e -> loadInstructors());
        btnClear.addActionListener(e -> clearFields());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                fillFields(table.getSelectedRow());
            }
        });
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("맑은 고딕", Font.BOLD, 13));
        button.setBackground(new Color(45, 80, 115));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(130, 38));
        return button;
    }

    private void addField(JPanel panel, String label, JComponent component) {
        JLabel jLabel = new JLabel(label);
        jLabel.setFont(new Font("맑은 고딕", Font.BOLD, 13));
        panel.add(jLabel);
        panel.add(component);
    }

    private void loadInstructors() {
        model.setRowCount(0);
        List<Instructor> instructors = dao.findAll();
        for (Instructor i : instructors) {
            model.addRow(new Object[]{i.getInstructorNo(), i.getName(), i.getPhone(), i.getPosition()});
        }
    }

    private Instructor getInstructorFromFields() {
        String no = txtNo.getText().trim();
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String position = txtPosition.getText().trim();
        if (no.isEmpty() || name.isEmpty()) {
            throw new IllegalArgumentException("강사번호와 이름은 필수 입력 항목입니다.");
        }
        return new Instructor(no, name, phone, position);
    }

    private void insertInstructor() {
        try {
            if (dao.insert(getInstructorFromFields())) {
                showMessage("강사 등록이 완료되었습니다.");
                loadInstructors();
                clearFields();
            } else showMessage("강사 등록에 실패했습니다. 입력값과 DB 제약조건을 확인해 주세요.");
        } catch (Exception e) { showMessage("입력값을 확인해 주세요.\n" + e.getMessage()); }
    }

    private void updateInstructor() {
        try {
            if (dao.update(getInstructorFromFields())) {
                showMessage("강사 정보 수정이 완료되었습니다.");
                loadInstructors();
                clearFields();
            } else showMessage("수정할 강사를 찾지 못했거나 수정에 실패했습니다.");
        } catch (Exception e) { showMessage("입력값을 확인해 주세요.\n" + e.getMessage()); }
    }

    private void deleteInstructor() {
        String no = txtNo.getText().trim();
        if (no.isEmpty()) { showMessage("삭제할 강사를 선택해 주세요."); return; }
        int result = JOptionPane.showConfirmDialog(this, "정말 삭제하시겠습니까?", "강사 삭제", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            if (dao.delete(no)) {
                showMessage("강사 삭제가 완료되었습니다.");
                loadInstructors();
                clearFields();
            } else showMessage("강사 삭제에 실패했습니다. 담당 수업(GYM_CLASS)에서 참조 중인지 확인해 주세요.");
        }
    }

    private void fillFields(int row) {
        txtNo.setText(model.getValueAt(row, 0).toString());
        txtName.setText(model.getValueAt(row, 1).toString());
        txtPhone.setText(model.getValueAt(row, 2) == null ? "" : model.getValueAt(row, 2).toString());
        txtPosition.setText(model.getValueAt(row, 3) == null ? "" : model.getValueAt(row, 3).toString());
        txtNo.setEditable(false);
    }

    private void clearFields() {
        txtNo.setText("");
        txtName.setText("");
        txtPhone.setText("");
        txtPosition.setText("");
        txtNo.setEditable(true);
        table.clearSelection();
    }

    private void showMessage(String message) { JOptionPane.showMessageDialog(this, message); }
}
