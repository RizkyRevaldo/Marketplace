package util;

public class UserSession {
    private static int idUser = -1;
    private static String namaLengkap;
    private static String role;

    public static void set(int id, String nama, String userRole) {
        idUser = id;
        namaLengkap = nama;
        role = userRole;
    }

    public static void clear() {
        idUser = -1;
        namaLengkap = null;
        role = null;
    }

    public static int getIdUser() { return idUser; }
    public static String getNamaLengkap() { return namaLengkap; }
    public static String getRole() { return role; }
    public static boolean isLoggedIn() { return idUser != -1; }
}