package com.studytrack.service;
import com.studytrack.model.User;
import com.studytrack.dao.UserDAO;

public class AuthService {

    private UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Method untuk login
     * @param email email user
     * @param password password user
     * @return true jika login berhasil, false jika gagal
     */
    public boolean login(String email, String password) {
        try {
            // Cari user berdasarkan email
            User user = userDAO.findByEmail(email);

            if (user != null) {
                // Cek password (gunakan hashing di production!)
                return user.getPassword().equals(password);
            }

            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Method untuk registrasi user baru
     */
    public boolean register(String email, String password, String nama) {
        try {
            User user = new User();
            user.setEmail(email);
            user.setPassword(password); // Hash password di production!
            user.setNama(nama);

            return userDAO.save(user);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    // Tambahkan di akhir class AuthService (sebelum kurung kurawal penutup)
    public User getUserByEmail(String email) {
        return userDAO.findByEmail(email);
    }
}