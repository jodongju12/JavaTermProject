
package com.jiujitsu;

import com.jiujitsu.view.MemberView;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            MemberView view = new MemberView();

            view.setVisible(true);

        });
    }
}
