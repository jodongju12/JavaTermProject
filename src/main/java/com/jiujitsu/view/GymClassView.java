package com.jiujitsu.view;

import com.jiujitsu.dao.GymClassDAO;
import com.jiujitsu.model.GymClass;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class GymClassView extends JFrame {
    private final GymClassDAO dao = new GymClassDAO();
    private JTextField txtNo, txtName, txtDay, txtTime, txtInstructorNo;
    private JTable table;
    private DefaultTableModel model;

    public GymClassView() {
        setTitle("주짓수 도장 수업 관리 시스템");
        setSize(1050, 680);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        createUI();
        loadClasses();
    }

    private void createUI() {
        setLayout(new BorderLayout(10, 10));
        JLabel title = new JLabel("주짓수 도장 수업 관리", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 26));
        title.setForeground(new Color(35, 65, 100));
        title.setBorder(BorderFactory.createEmptyBorder(18, 0, 18, 0));

        JPanel input = new JPanel(new GridLayout(5, 2, 12, 8));
        input.setBorder(BorderFactory.createTitledBorder("수업 정보"));
        txtNo = new JTextField(); txtName = new JTextField(); txtDay = new JTextField();
        txtTime = new JTextField(); txtInstructorNo = new JTextField();
        addField(input, "수업번호", txtNo);
        addField(input, "수업명", txtName);
        addField(input, "수업 요일", txtDay);
        addField(input, "수업 시간", txtTime);
        addField(input, "담당 강사번호", txtInstructorNo);

        JPanel buttons = new JPanel(new GridLayout(1, 5, 10, 10));
        JButton insert = button("수업 등록"), update = button("정보 수정"), delete = button("수업 삭제");
        JButton refresh = button("새로고침"), clear = button("입력 초기화");
        buttons.add(insert); buttons.add(update); buttons.add(delete); buttons.add(refresh); buttons.add(clear);

        JPanel header = new JPanel(new BorderLayout(10, 12));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        header.add(title, BorderLayout.NORTH); header.add(input, BorderLayout.CENTER); header.add(buttons, BorderLayout.SOUTH);

        String[] columns = {"수업번호", "수업명", "수업 요일", "수업 시간", "담당 강사번호"};
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(29);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("수업 목록"));
        add(header, BorderLayout.NORTH); add(scroll, BorderLayout.CENTER);

        insert.addActionListener(e -> insertClass());
        update.addActionListener(e -> updateClass());
        delete.addActionListener(e -> deleteClass());
        refresh.addActionListener(e -> loadClasses());
        clear.addActionListener(e -> clearFields());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) fillFields(table.getSelectedRow());
        });
    }

    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("맑은 고딕", Font.BOLD, 13));
        b.setBackground(new Color(45, 80, 115)); b.setForeground(Color.WHITE); b.setFocusPainted(false);
        return b;
    }
    private void addField(JPanel panel, String label, JComponent field) {
        panel.add(new JLabel(label)); panel.add(field);
    }
    private void loadClasses() {
        model.setRowCount(0);
        List<GymClass> classes = dao.findAll();
        for (GymClass c : classes) model.addRow(new Object[]{c.getClassNo(), c.getClassName(), c.getClassDay(), c.getClassTime(), c.getInstructorNo()});
    }
    private GymClass readFields() {
        String no = txtNo.getText().trim(), name = txtName.getText().trim();
        String day = txtDay.getText().trim(), time = txtTime.getText().trim(), instructor = txtInstructorNo.getText().trim();
        if (no.isEmpty() || name.isEmpty() || instructor.isEmpty())
            throw new IllegalArgumentException("수업번호, 수업명, 담당 강사번호는 필수 입력 항목입니다.");
        return new GymClass(no, name, day, time, instructor);
    }
    private void insertClass() {
        try {
            if (dao.insert(readFields())) { message("수업 등록이 완료되었습니다."); loadClasses(); clearFields(); }
            else message("수업 등록에 실패했습니다. 수업번호 중복 또는 담당 강사번호를 확인해 주세요.");
        } catch (Exception e) { message("입력값을 확인해 주세요.\n" + e.getMessage()); }
    }
    private void updateClass() {
        try {
            if (dao.update(readFields())) { message("수업 정보 수정이 완료되었습니다."); loadClasses(); clearFields(); }
            else message("수정할 수업을 찾지 못했거나 수정에 실패했습니다.");
        } catch (Exception e) { message("입력값을 확인해 주세요.\n" + e.getMessage()); }
    }
    private void deleteClass() {
        String no = txtNo.getText().trim();
        if (no.isEmpty()) { message("삭제할 수업을 선택해 주세요."); return; }
        int result = JOptionPane.showConfirmDialog(this, "선택한 수업을 삭제하시겠습니까?", "수업 삭제", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            if (dao.delete(no)) { message("수업 삭제가 완료되었습니다."); loadClasses(); clearFields(); }
            else message("수업 삭제에 실패했습니다. 수강 신청(ENROLLMENT)에서 참조 중인지 확인해 주세요.");
        }
    }
    private void fillFields(int row) {
        txtNo.setText(value(row, 0)); txtName.setText(value(row, 1)); txtDay.setText(value(row, 2));
        txtTime.setText(value(row, 3)); txtInstructorNo.setText(value(row, 4)); txtNo.setEditable(false);
    }
    private String value(int row, int col) { Object v = model.getValueAt(row, col); return v == null ? "" : v.toString(); }
    private void clearFields() {
        txtNo.setText(""); txtName.setText(""); txtDay.setText(""); txtTime.setText(""); txtInstructorNo.setText("");
        txtNo.setEditable(true); table.clearSelection();
    }
    private void message(String text) { JOptionPane.showMessageDialog(this, text); }
}
