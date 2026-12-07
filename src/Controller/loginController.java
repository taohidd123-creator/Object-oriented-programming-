package Controller;

import View.loginView;
import dao.petugasDao;
import model.petugas;
import javax.swing.JOptionPane;
import View.mainView;


public class loginController {
    private loginView view;
    private petugasDao dao;

    public loginController(loginView view){
        this.view = view;
        dao = new petugasDao();
    }
    public void login(){
        String username = view.getTxtusername().getText();
        String password = view.getTxtpassword().getText();
        if (username.isEmpty() || password.isEmpty()){
            JOptionPane.showMessageDialog(null, "Username dan Password tidak boleh Kosong!");
            return;
        }
        petugas p = dao.login(username, password);
        if (p != null){
            JOptionPane.showMessageDialog(null, "login Berhasil dan Selamat datang " + p.getNamaPetugas());
            new mainView().setVisible(true);
            view.dispose();
        } else {
            JOptionPane.showMessageDialog(null, "Username dan Passowrd salah");
        }
    }
}