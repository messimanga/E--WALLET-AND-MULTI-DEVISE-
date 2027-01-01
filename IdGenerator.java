import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.function.Predicate;

public class IdGenerator {

    private static final String RECEIPT_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int RECEIPT_LENGTH = 8;
    private final SecureRandom random = new SecureRandom();

    public String generateUserId(String prefix, Predicate<String> existsChecker) {
        if (prefix == null || (!prefix.equals("CL") && !prefix.equals("MA"))) {
            throw new IllegalArgumentException("Préfixe invalide : attendu CL ou MA.");
        }
        for (int attempt = 0; attempt < 10_000; attempt++) {
            int number = random.nextInt(10_000);
            String candidate = String.format("%s%04d", prefix, number);
            if (!existsChecker.test(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Impossible de générer un identifiant unique pour le préfixe " + prefix + ".");
    }

    public String generateUserId(String prefix, AccountRepository repository) {
        return generateUserId(prefix, candidate -> {
            try {
                return repository.existsUserById(candidate);
            } catch (SQLException e) {
                throw new IllegalStateException("Erreur SQL lors de la vérification d'identifiant.", e);
            }
        });
    }

    public String generateReceiptId(Predicate<String> existsChecker) {
        for (int attempt = 0; attempt < 10_000; attempt++) {
            StringBuilder sb = new StringBuilder(RECEIPT_LENGTH);
            for (int i = 0; i < RECEIPT_LENGTH; i++) {
                sb.append(RECEIPT_CHARS.charAt(random.nextInt(RECEIPT_CHARS.length())));
            }
            String candidate = sb.toString();
            if (!existsChecker.test(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Impossible de générer un identifiant de reçu unique.");
    }
}