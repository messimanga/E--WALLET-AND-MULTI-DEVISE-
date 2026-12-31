import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class AccountService2{

    private static final int MAX_FAILED_ATTEMPTS = 3;

    private final AccountRepository repository;
    private final PinHasher pinHasher;

    public AccountService2(AccountRepository repository, PinHasher pinHasher) {
        this.repository = Objects.requireNonNull(repository, "AccountRepository ne peut pas être nul.");
        this.pinHasher = Objects.requireNonNull(pinHasher, "PinHasher ne peut pas être nul.");
    }

    public User login(String userId, String secret) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Erreur : l'identifiant utilisateur est obligatoire.");
        }
        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException("Erreur : le code PIN ou mot de passe est obligatoire.");
        }
        String normalizedId = userId.trim().toUpperCase();
        try {
            User user = repository.findUserById(normalizedId)
                    .orElseThrow(() -> new IllegalArgumentException("Erreur : aucun compte trouvé avec l'identifiant " + normalizedId + "."));
            if (!user.isActive()) {
                throw new SecurityException("Accès refusé : ce compte est désactivé ou temporairement bloqué.");
            }
            if (!pinHasher.verify(secret, user.getPasswordHash())) {
                user.incrementFailedAttempts();
                if (user.getFailedAttempts() >= MAX_FAILED_ATTEMPTS) {
                    user.setActive(false);
                    repository.updateUserSecurityState(user.getId(), false, user.getFailedAttempts());
                    throw new SecurityException("Sécurité : compte bloqué après " + MAX_FAILED_ATTEMPTS + " tentatives erronées.");
                }
                repository.updateUserSecurityState(user.getId(), true, user.getFailedAttempts());
                int remaining = MAX_FAILED_ATTEMPTS - user.getFailedAttempts();
                throw new SecurityException("Identifiants incorrects. Tentatives restantes avant blocage : " + remaining + ".");
            }
            if (user.getFailedAttempts() > 0) {
                user.resetFailedAttempts();
                repository.updateUserSecurityState(user.getId(), true, 0);
            }
            return user;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de l'authentification.", e);
        }
    }

    public void requireAdmin(User currentUser) {
        if (currentUser == null || !currentUser.isActive()) {
            throw new SecurityException("Accès refusé : vous devez être connecté avec un compte actif.");
        }
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Accès refusé : cette opération est strictement réservée à l'administrateur.");
        }
    }

    public void requireClient(User currentUser) {
        if (currentUser == null || !currentUser.isActive()) {
            throw new SecurityException("Accès refusé : session invalide ou compte inactif.");
        }
        if (currentUser.getRole() != Role.CLIENT) {
            throw new SecurityException("Accès refusé : seul un compte client peut initier un transfert.");
        }
    }

    public boolean verifyTransactionPin(String senderId, String pinSaisi) {
        if (senderId == null || pinSaisi == null || !pinSaisi.matches("\\d{4}")) {
            return false;
        }
        try {
            Optional<User> optUser = repository.findUserById(senderId.trim().toUpperCase());
            if (optUser.isEmpty() || !optUser.get().isActive()) {
                return false;
            }
            User sender = optUser.get();
            boolean valid = pinHasher.verify(pinSaisi, sender.getPasswordHash());
            if (!valid) {
                sender.incrementFailedAttempts();
                boolean active = sender.getFailedAttempts() < MAX_FAILED_ATTEMPTS;
                sender.setActive(active);
                repository.updateUserSecurityState(sender.getId(), active, sender.getFailedAttempts());
                return false;
            }
            if (sender.getFailedAttempts() > 0) {
                sender.resetFailedAttempts();
                repository.updateUserSecurityState(sender.getId(), true, 0);
            }
            return true;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la vérification du PIN.", e);
        }
    }

    public User getValidRecipient(String senderId, String recipientId) {
        if (senderId == null || senderId.isBlank() || recipientId == null || recipientId.isBlank()) {
            throw new IllegalArgumentException("Erreur : les identifiants expéditeur et destinataire sont requis.");
        }
        String cleanSenderId = senderId.trim().toUpperCase();
        String cleanRecipientId = recipientId.trim().toUpperCase();
        if (cleanSenderId.equals(cleanRecipientId)) {
            throw new IllegalArgumentException("Opération refusée : vous ne pouvez pas effectuer un transfert vers votre propre compte.");
        }
        try {
            User recipient = repository.findUserById(cleanRecipientId)
                    .orElseThrow(() -> new IllegalArgumentException("Erreur : destinataire introuvable (" + cleanRecipientId + ")."));
            if (!recipient.isActive()) {
                throw new IllegalArgumentException("Opération refusée : le compte du destinataire est inactif.");
            }
            if (recipient.getRole() == Role.ADMIN) {
                throw new IllegalArgumentException("Opération refusée : il est interdit de transférer des fonds vers un administrateur.");
            }
            return recipient;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la vérification du destinataire.", e);
        }
    }

    public boolean isMerchantAccount(User user) {
        return user != null && user.getRole() == Role.MERCHANT;
    }

    public Wallet getWalletForUser(User requester, String targetUserId, Currency currency) {
        if (requester == null) {
            throw new SecurityException("Accès refusé : utilisateur non authentifié.");
        }
        if (targetUserId == null || targetUserId.isBlank()) {
            throw new IllegalArgumentException("L'identifiant cible est obligatoire.");
        }
        Objects.requireNonNull(currency, "La devise est obligatoire.");
        String normalizedTarget = targetUserId.trim().toUpperCase();
        if (requester.getRole() != Role.ADMIN && !requester.getId().equalsIgnoreCase(normalizedTarget)) {
            throw new SecurityException("Confidentialité : vous n'êtes pas autorisé à consulter le portefeuille d'un autre utilisateur.");
        }
        try {
            return repository.findWallet(normalizedTarget, currency)
                    .orElseThrow(() -> new IllegalArgumentException("Portefeuille introuvable pour la devise " + currency + "."));
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la lecture du portefeuille.", e);
        }
    }

    public List<Wallet> getWalletsForUser(User requester, String targetUserId) {
        if (requester == null) {
            throw new SecurityException("Accès refusé : utilisateur non authentifié.");
        }
        if (targetUserId == null || targetUserId.isBlank()) {
            throw new IllegalArgumentException("L'identifiant cible est obligatoire.");
        }
        String normalizedTarget = targetUserId.trim().toUpperCase();
        if (requester.getRole() != Role.ADMIN && !requester.getId().equalsIgnoreCase(normalizedTarget)) {
            throw new SecurityException("Confidentialité : vous n'êtes pas autorisé à consulter les portefeuilles d'un autre utilisateur.");
        }
        try {
            return repository.findWalletsByUserId(normalizedTarget);
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la lecture des portefeuilles.", e);
        }
    }
}