package com.clothingstore.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordUtil {

    /**
     * Mã hóa mật khẩu chuỗi thường thành chuỗi Hash SHA-256.
     * @param password Mật khẩu gốc.
     * @return Chuỗi Hexadecimal đã được mã hóa.
     */
    public static String hashPassword(String password) {
        if (password == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(password.getBytes());
            
            // Chuyển đổi mảng byte thành chuỗi Hex
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Lỗi thuật toán mã hóa SHA-256", e);
        }
    }

    /**
     * Kiểm tra mật khẩu nhập vào có khớp với mật khẩu đã băm hay không.
     * @param inputPassword Mật khẩu người dùng nhập vào.
     * @param hashedPassword Mật khẩu đã mã hóa lưu trong CSDL.
     * @return true nếu khớp, ngược lại false.
     */
    public static boolean checkPassword(String inputPassword, String hashedPassword) {
        if (inputPassword == null || hashedPassword == null) {
            return false;
        }
        return hashPassword(inputPassword).equalsIgnoreCase(hashedPassword);
    }
}
