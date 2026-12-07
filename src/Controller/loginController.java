package Controller;

import View.loginView;
import View.mainView;
import dao.petugasDao;
import javax.swing.JOptionPane;
import model.petugas;

public class loginController {
    private final loginView view;
    private final petugasDao dao;

    public loginController(loginView view) {
        this.view = view;
        this.dao = new petugasDao();
    }

    public void login() {
        String username = view.getTxtusername().getText().trim();
        String password = view.getTxtpassword().getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Username dan Password tidak boleh kosong!");
            return;
        }

        petugas p = dao.login(username, password);
        if (p != null) {
            JOptionPane.showMessageDialog(view, "Login berhasil! Selamat datang, " + p.getNamaPetugas());
            new mainView().setVisible(true);
            view.dispose();
        } else {
            JOptionPane.showMessageDialog(view, "Username atau Password salah!");
        }
    }
}