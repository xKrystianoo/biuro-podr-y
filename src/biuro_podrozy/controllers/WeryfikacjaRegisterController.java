package biuro_podrozy.controllers;

import java.util.regex.Pattern;

public class WeryfikacjaRegisterController {
    private static final String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    private static final String passwordRegex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&+=])(?=\\S+$).{8,}$";
    private static final String numerRegex = "^[0-9]{9}$";
    private static final String nameRegex = "^[A-Za-zĄąĆćĘęŁłŃńÓóŚśŹźŻż]{1,50}$";
    private static final String lastnameRegex = "^[A-Za-zĄąĆćĘęŁłŃńÓóŚśŹźŻż]{1,50}$";

    public static boolean checkEmail(String email) {
        return email != null & Pattern.matches(emailRegex, email);
    }

    public static boolean checkPassword(String password) {
        return password != null & Pattern.matches(passwordRegex, password);
    }

    public static boolean checkTelefon(String numer) {
        return numer != null & Pattern.matches(numerRegex, numer);
    }

    public static boolean checkName(String name) {
        return name != null & Pattern.matches(nameRegex, name);
    }

    public static boolean checkLastName(String name) {
        return name != null & Pattern.matches(lastnameRegex, name);
    }
}
