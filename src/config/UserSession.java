package config;

public class UserSession {
    public static int idUser = 0;
    public static String namaLengkap = "";
    public static String role = ""; // "pembeli" atau "penjual"

    public static void setSession(int id, String nama, String userRole) {
        idUser = id;
        namaLengkap = nama;
        role = userRole;
    }

    public static void clearSession() {
        idUser = 0;
        namaLengkap = "";
        role = "";
    }
}