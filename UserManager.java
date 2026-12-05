import java.io.*;
import java.util.StringTokenizer;

public class UserManager extends UserAbstract {
    private static final String USER_FILE = "users.txt";
    private String currentUsername;
    private String currentRole;

    public UserManager() {
        this.currentRole = "Customer";
    }

    public String getCurrentUsername() {
        return currentUsername;
    }

    public String getCurrentRole() {
        return currentRole;
    }

    public void setRoleForRegistration(String role) {
        this.currentRole = role;
    }

    @Override
    public void registerUser(String username, String password, String email, String phone) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USER_FILE, true))) {
            bw.write(username + "," + password + "," + email + "," + phone + "," + currentRole);
            bw.newLine();
            System.out.println("Registration successful!");
        } catch (IOException e) {
            System.out.println("Error saving user: " + e.getMessage());
        }
    }

    @Override
    public boolean login(String username, String password) {
        File file = new File(USER_FILE);
        if (!file.exists()) {
            System.out.println("No users found. Please register first.");
            return false;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                StringTokenizer st = new StringTokenizer(line, ",");
                if (st.countTokens() >= 5) {
                    String savedUser = st.nextToken();
                    String savedPass = st.nextToken();
                    st.nextToken(); // skip email
                    st.nextToken(); // skip phone
                    String savedRole = st.nextToken();

                    if (savedUser.equals(username) && savedPass.equals(password)) {
                        this.currentUsername = savedUser;
                        this.currentRole = savedRole;
                        System.out.println("Login successful! Welcome " + currentUsername);
                        return true;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }

        System.out.println("Wrong username or password!");
        return false;
    }
        public void resetPassword(String username, String emailOrPhone, String newPassword) {
        File file = new File(USER_FILE);
        if (!file.exists()) {
            System.out.println("No registered users found!");
            return;
        }

        java.util.List<String> lines = new java.util.ArrayList<>();
        boolean updated = false;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                java.util.StringTokenizer st = new java.util.StringTokenizer(line, ",");
                if (st.countTokens() >= 5) {
                    String u = st.nextToken();
                    String p = st.nextToken();
                    String em = st.nextToken();
                    String ph = st.nextToken();
                    String role = st.nextToken();

                    if (u.equals(username) && (em.equalsIgnoreCase(emailOrPhone) || ph.equals(emailOrPhone))) {
                        lines.add(u + "," + newPassword + "," + em + "," + ph + "," + role);
                        updated = true;
                    } else {
                        lines.add(line);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
            return;
        }

        if (!updated) {
            System.out.println("Username or Email/Phone did not match!");
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
            System.out.println("Password reset successful! You can login now.");
        } catch (IOException e) {
            System.out.println("Error updating password: " + e.getMessage());
        }
    }

}
