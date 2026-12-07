
package com.jiujitsu.view;

import com.jiujitsu.dao.MemberDAO;
import com.jiujitsu.model.Member;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class MemberView extends JFrame {

    private final MemberDAO dao = new MemberDAO();

    private JTextField txtNo;
    private JTextField txtName;
    private JTextField txtBirth;
    private JTextField txtPhone;
    private JTextField txtAddress;
    private JTextField txtJoin;

    private JComboBox<String> cmbBelt;

    private JTable table;
    private DefaultTableModel model;

    public MemberView() {

        setTitle("주짓수 도장 회원 관리 시스템");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JMenuBar menuBar = new JMenuBar();
        JMenu managementMenu = new JMenu("관리 기능");
        JMenuItem instructorItem = new JMenuItem("강사 관리");
        instructorItem.addActionListener(e -> {
            InstructorView instructorView = new InstructorView();
            instructorView.setVisible(true);
        });
        JMenuItem classItem = new JMenuItem("수업 관리");
        classItem.addActionListener(e -> {
            GymClassView classView = new GymClassView();
            classView.setVisible(true);
        });
        JMenuItem enrollmentItem = new JMenuItem("수강 관리");
        enrollmentItem.addActionListener(e -> {
            EnrollmentView enrollmentView = new EnrollmentView();
            enrollmentView.setVisible(true);
        });
        managementMenu.add(instructorItem);
        managementMenu.add(classItem);
        JMenuItem attendanceItem = new JMenuItem("출석 관리");
        attendanceItem.addActionListener(e -> {
            AttendanceView attendanceView = new AttendanceView();
            attendanceView.setVisible(true);
        });
        managementMenu.add(enrollmentItem);
        managementMenu.add(attendanceItem);
        JMenuItem paymentItem = new JMenuItem("결제 관리");
        paymentItem.addActionListener(e -> {
            PaymentView paymentView = new PaymentView();
            paymentView.setVisible(true);
        });
        managementMenu.add(paymentItem);
        JMenuItem promotionItem = new JMenuItem("승급 관리");
        promotionItem.addActionListener(e -> {
            PromotionView promotionView = new PromotionView();
            promotionView.setVisible(true);
        });
        managementMenu.add(promotionItem);
        menuBar.add(managementMenu);
        setJMenuBar(menuBar);

        createUI();
        loadMembers();
    }

    // 화면 구성
    private void createUI() {

        setLayout(new BorderLayout(10, 10));

        // 상단 제목
        JLabel title = new JLabel(
                "주짓수 도장 회원 관리",
                SwingConstants.CENTER
        );

        title.setFont(new Font("맑은 고딕", Font.BOLD, 26));
        title.setForeground(new Color(35, 65, 100));

        title.setBorder(
                BorderFactory.createEmptyBorder(20, 0, 20, 0)
        );

        // 회원 정보 입력 영역
        JPanel inputPanel = new JPanel(
                new GridLayout(7, 2, 12, 10)
        );

        inputPanel.setBorder(
                BorderFactory.createTitledBorder("회원 정보")
        );

        inputPanel.setBackground(Color.WHITE);

        txtNo = new JTextField();
        txtName = new JTextField();
        txtBirth = new JTextField();
        txtPhone = new JTextField();
        txtAddress = new JTextField();
        txtJoin = new JTextField();

        cmbBelt = new JComboBox<>(
                new String[]{
                        "화이트",
                        "블루",
                        "퍼플",
                        "브라운",
                        "블랙"
                }
        );

        addField(inputPanel, "회원번호", txtNo);
        addField(inputPanel, "이름", txtName);
        addField(inputPanel, "생년월일 (YYYY-MM-DD)", txtBirth);
        addField(inputPanel, "전화번호", txtPhone);
        addField(inputPanel, "주소", txtAddress);
        addField(inputPanel, "가입일 (YYYY-MM-DD)", txtJoin);
        addField(inputPanel, "현재 띠", cmbBelt);

        // 버튼 영역
        JPanel buttonPanel = new JPanel(
                new GridLayout(1, 5, 10, 10)
        );

        JButton btnInsert = createButton("회원 등록");
        JButton btnUpdate = createButton("정보 수정");
        JButton btnDelete = createButton("회원 삭제");
        JButton btnRefresh = createButton("새로고침");
        JButton btnClear = createButton("입력 초기화");

        buttonPanel.add(btnInsert);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnClear);

        // 상단 패널
        JPanel headerPanel = new JPanel(
                new BorderLayout(10, 15)
        );

        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        );

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(inputPanel, BorderLayout.CENTER);
        headerPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 회원 목록 테이블
        String[] columns = {
                "회원번호",
                "이름",
                "생년월일",
                "전화번호",
                "주소",
                "가입일",
                "현재 띠"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column
            ) {
                return false;
            }
        };

        table = new JTable(model);

        table.setRowHeight(30);
        table.setFont(new Font("맑은 고딕", Font.PLAIN, 13));

        table.getTableHeader().setFont(
                new Font("맑은 고딕", Font.BOLD, 13)
        );

        table.getTableHeader().setBackground(
                new Color(45, 80, 115)
        );

        table.getTableHeader().setForeground(Color.WHITE);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createTitledBorder("회원 목록")
        );

        // 전체 화면 배치
        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // 버튼 이벤트
        btnInsert.addActionListener(e -> insertMember());

        btnUpdate.addActionListener(e -> updateMember());

        btnDelete.addActionListener(e -> deleteMember());

        btnRefresh.addActionListener(e -> loadMembers());

        btnClear.addActionListener(e -> clearFields());

        // 테이블 선택 이벤트
        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int row = table.getSelectedRow();

                if (row >= 0) {
                    fillFields(row);
                }
            }
        });
    }

    // 버튼 디자인
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("맑은 고딕", Font.BOLD, 13)
        );

        button.setBackground(new Color(45, 80, 115));
        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(130, 38));

        return button;
    }

    // 입력 항목 추가
    private void addField(
            JPanel panel,
            String label,
            JComponent component
    ) {

        JLabel jLabel = new JLabel(label);

        jLabel.setFont(
                new Font("맑은 고딕", Font.BOLD, 13)
        );

        panel.add(jLabel);
        panel.add(component);
    }

    // 회원 목록 조회
    private void loadMembers() {

        model.setRowCount(0);

        List<Member> members = dao.findAll();

        for (Member m : members) {

            model.addRow(new Object[]{
                    m.getMemberNo(),
                    m.getName(),
                    m.getBirthDate(),
                    m.getPhone(),
                    m.getAddress(),
                    m.getJoinDate(),
                    m.getCurrentBelt()
            });
        }
    }

    // 회원 등록
    private void insertMember() {

        try {

            Member member = getMemberFromFields();

            if (dao.insert(member)) {

                showMessage("회원 등록이 완료되었습니다.");

                loadMembers();
                clearFields();

            } else {

                showMessage("회원 등록에 실패했습니다.");
            }

        } catch (Exception e) {

            showMessage(
                    "입력값을 확인해 주세요.\n"
                            + e.getMessage()
            );
        }
    }

    // 회원 정보 수정
    private void updateMember() {

        try {

            Member member = getMemberFromFields();

            if (dao.update(member)) {

                showMessage("회원 정보 수정이 완료되었습니다.");

                loadMembers();
                clearFields();

            } else {

                showMessage("수정할 회원을 찾지 못했습니다.");
            }

        } catch (Exception e) {

            showMessage(
                    "입력값을 확인해 주세요.\n"
                            + e.getMessage()
            );
        }
    }

    // 회원 삭제
    private void deleteMember() {

        String memberNo = txtNo.getText().trim();

        if (memberNo.isEmpty()) {

            showMessage("삭제할 회원을 선택해 주세요.");
            return;
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                "정말 삭제하시겠습니까?",
                "회원 삭제",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {

            if (dao.delete(memberNo)) {

                showMessage("회원 삭제가 완료되었습니다.");

                loadMembers();
                clearFields();

            } else {

                showMessage(
                        "회원 삭제에 실패했습니다.\n"
                                + "다른 테이블의 참조 관계를 확인해 주세요."
                );
            }
        }
    }

    // 입력값을 Member 객체로 변환
    private Member getMemberFromFields() {

        String memberNo = txtNo.getText().trim();
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String address = txtAddress.getText().trim();

        if (memberNo.isEmpty()
                || name.isEmpty()
                || phone.isEmpty()
                || address.isEmpty()) {

            throw new IllegalArgumentException(
                    "회원번호, 이름, 전화번호, 주소는 필수입니다."
            );
        }

        LocalDate birthDate = LocalDate.parse(
                txtBirth.getText().trim()
        );

        LocalDate joinDate = LocalDate.parse(
                txtJoin.getText().trim()
        );

        return new Member(
                memberNo,
                name,
                birthDate,
                phone,
                address,
                joinDate,
                (String) cmbBelt.getSelectedItem()
        );
    }

    // 선택한 회원 정보 입력창에 표시
    private void fillFields(int row) {

        txtNo.setText(
                model.getValueAt(row, 0).toString()
        );

        txtName.setText(
                model.getValueAt(row, 1).toString()
        );

        txtBirth.setText(
                model.getValueAt(row, 2).toString()
        );

        txtPhone.setText(
                model.getValueAt(row, 3).toString()
        );

        txtAddress.setText(
                model.getValueAt(row, 4).toString()
        );

        txtJoin.setText(
                model.getValueAt(row, 5).toString()
        );

        cmbBelt.setSelectedItem(
                model.getValueAt(row, 6).toString()
        );

        txtNo.setEditable(false);
    }

    // 입력 초기화
    private void clearFields() {

        txtNo.setText("");
        txtName.setText("");
        txtBirth.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        txtJoin.setText("");

        cmbBelt.setSelectedIndex(0);

        txtNo.setEditable(true);

        table.clearSelection();
    }

    // 메시지 출력
    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
                this,
                message
        );
    }
}
