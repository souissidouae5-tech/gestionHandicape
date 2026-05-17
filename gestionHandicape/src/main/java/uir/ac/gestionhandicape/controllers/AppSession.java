package uir.ac.gestionhandicape.controllers;

public final class AppSession {

    private static int idCompte = 1;
    private static String login = "";
    private static String role = "";

    private AppSession() {
    }

    public static void ouvrir(int id, String loginCompte, String roleCompte) {
        idCompte = id > 0 ? id : 1;
        login = loginCompte == null ? "" : loginCompte;
        role = roleCompte == null ? "" : roleCompte;
    }

    public static int getIdCompte() {
        return idCompte;
    }

    public static String getLogin() {
        return login;
    }

    public static boolean isAdmin() {
        return role != null && role.toUpperCase().contains("ADMIN");
    }

    public static void fermer() {
        idCompte = 1;
        login = "";
        role = "";
    }
}
