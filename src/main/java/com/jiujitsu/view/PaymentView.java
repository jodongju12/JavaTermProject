package com.jiujitsu.view;

import com.jiujitsu.dao.PaymentDAO;
import com.jiujitsu.model.Payment;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class PaymentView extends JFrame {
    private final PaymentDAO dao = new PaymentDAO();
    private JTextField txtNo, txtAmount, txtDate, txtMemberNo;
    private JComboBox<String> cmbMethod;
    private JTable table;
    private DefaultTableModel model;

    public PaymentView() {
        setTitle("주짓수 도장 결제 관리"); setSize(1000, 650); setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); setLocationRelativeTo(null);
        createUI(); loadPayments();
    }
    private void createUI() {
        setLayout(new BorderLayout(10, 10));
        JLabel title = new JLabel("주짓수 도장 결제 관리", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 26)); title.setForeground(new Color(35,65,100));
        title.setBorder(BorderFactory.createEmptyBorder(20,0,15,0));
        JPanel input = new JPanel(new GridLayout(5,2,10,8)); input.setBorder(BorderFactory.createTitledBorder("결제 정보"));
        txtNo = new JTextField(); txtAmount = new JTextField(); txtDate = new JTextField(LocalDate.now().toString());
        cmbMethod = new JComboBox<>(new String[]{"현금", "카드", "계좌이체"}); txtMemberNo = new JTextField();
        addField(input,"결제번호",txtNo); addField(input,"결제금액",txtAmount); addField(input,"결제일 (YYYY-MM-DD)",txtDate); addField(input,"결제수단",cmbMethod); addField(input,"회원번호",txtMemberNo);
        JPanel buttons = new JPanel(new GridLayout(1,5,10,10));
        JButton insert=button("결제 등록"), update=button("정보 수정"), delete=button("결제 삭제"), refresh=button("새로고침"), clear=button("입력 초기화");
        buttons.add(insert); buttons.add(update); buttons.add(delete); buttons.add(refresh); buttons.add(clear);
        insert.addActionListener(e->insertPayment()); update.addActionListener(e->updatePayment()); delete.addActionListener(e->deletePayment()); refresh.addActionListener(e->loadPayments()); clear.addActionListener(e->clearFields());
        JPanel header=new JPanel(new BorderLayout(10,12)); header.setBorder(BorderFactory.createEmptyBorder(10,15,5,15)); header.add(title,BorderLayout.NORTH); header.add(input,BorderLayout.CENTER); header.add(buttons,BorderLayout.SOUTH);
        model=new DefaultTableModel(new String[]{"결제번호","결제금액","결제일","결제수단","회원번호"},0){@Override public boolean isCellEditable(int r,int c){return false;}};
        table=new JTable(model); table.setRowHeight(28); table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0){int r=table.getSelectedRow(); txtNo.setText(String.valueOf(model.getValueAt(r,0))); txtAmount.setText(String.valueOf(model.getValueAt(r,1))); txtDate.setText(String.valueOf(model.getValueAt(r,2))); cmbMethod.setSelectedItem(String.valueOf(model.getValueAt(r,3))); txtMemberNo.setText(String.valueOf(model.getValueAt(r,4)));}});
        JPanel tp=new JPanel(new BorderLayout()); tp.setBorder(BorderFactory.createTitledBorder("결제 목록")); tp.add(new JScrollPane(table),BorderLayout.CENTER); add(header,BorderLayout.NORTH); add(tp,BorderLayout.CENTER);
    }
    private void addField(JPanel p,String label,JComponent field){p.add(new JLabel(label));p.add(field);}
    private JButton button(String t){JButton b=new JButton(t);b.setBackground(new Color(35,65,100));b.setForeground(Color.WHITE);return b;}
    private Payment readForm(){String no=txtNo.getText().trim(), amount=txtAmount.getText().trim(), date=txtDate.getText().trim(), member=txtMemberNo.getText().trim(); if(no.isEmpty()||amount.isEmpty()||date.isEmpty()||member.isEmpty()){JOptionPane.showMessageDialog(this,"모든 항목을 입력해 주세요.");return null;} try{BigDecimal value=new BigDecimal(amount);if(value.signum()<=0)throw new NumberFormatException();return new Payment(no,value,LocalDate.parse(date),String.valueOf(cmbMethod.getSelectedItem()),member);}catch(NumberFormatException ex){JOptionPane.showMessageDialog(this,"결제금액은 0보다 큰 숫자로 입력해 주세요.");return null;}catch(DateTimeParseException ex){JOptionPane.showMessageDialog(this,"결제일은 YYYY-MM-DD 형식으로 입력해 주세요.");return null;}}
    private void insertPayment(){Payment p=readForm();if(p==null)return;if(dao.insert(p)){JOptionPane.showMessageDialog(this,"결제가 등록되었습니다.");loadPayments();clearFields();}else JOptionPane.showMessageDialog(this,"등록 실패: 결제번호 중복 또는 회원번호를 확인해 주세요.");}
    private void updatePayment(){Payment p=readForm();if(p==null)return;if(dao.update(p)){JOptionPane.showMessageDialog(this,"결제 정보가 수정되었습니다.");loadPayments();}else JOptionPane.showMessageDialog(this,"수정할 결제 정보를 찾지 못했습니다.");}
    private void deletePayment(){String no=txtNo.getText().trim();if(no.isEmpty()){JOptionPane.showMessageDialog(this,"삭제할 결제번호를 선택해 주세요.");return;}if(JOptionPane.showConfirmDialog(this,"결제번호 "+no+"을(를) 삭제할까요?","삭제 확인",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){if(dao.delete(no)){JOptionPane.showMessageDialog(this,"결제가 삭제되었습니다.");loadPayments();clearFields();}else JOptionPane.showMessageDialog(this,"삭제에 실패했습니다.");}}
    private void loadPayments(){model.setRowCount(0);for(Payment p:dao.findAll())model.addRow(new Object[]{p.getPaymentNo(),p.getPaymentAmount(),p.getPaymentDate(),p.getPaymentMethod(),p.getMemberNo()});}
    private void clearFields(){txtNo.setText("");txtAmount.setText("");txtDate.setText(LocalDate.now().toString());cmbMethod.setSelectedIndex(0);txtMemberNo.setText("");table.clearSelection();}
}
