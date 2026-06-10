import org.mindrot.jbcrypt.BCrypt;

public class GenerateHash {
    public static void main(String[] args) {
        // Ganti "admin123" dengan password yang kamu inginkan
        String plainPassword = "admin123";

        // Generate hash dengan salt acak
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());

        // Tampilkan hasilnya di console
        System.out.println("=====================================");
        System.out.println("Plain Password : " + plainPassword);
        System.out.println("Generated Hash : " + hashedPassword);
        System.out.println("=====================================");
    }
}