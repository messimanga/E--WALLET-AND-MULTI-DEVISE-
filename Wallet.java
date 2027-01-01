import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Wallet {
    private final String id;
    private final String proprietaire;   // à remplacer par la classe User du groupe
    private final String devise;         // "XAF", "EUR", "USD"...
    private BigDecimal solde = BigDecimal.ZERO;
    private final List<Transaction> historique = new ArrayList<>();

    public Wallet(String id, String proprietaire, String devise) {
        this.id = id;
        this.proprietaire = proprietaire;
        this.devise = devise;
    }

    public void deposer(BigDecimal montant) {
        verifierMontant(montant);
        solde = solde.add(montant);
        historique.add(new Transaction("DEPOT", montant, LocalDateTime.now()));
    }

    public void retirer(BigDecimal montant) {
        verifierSolde(montant);
        solde = solde.subtract(montant);
        historique.add(new Transaction("RETRAIT", montant, LocalDateTime.now()));
    }

    /** taux = valeur d'une unité de ma devise dans la devise du destinataire (1 si même devise). */
    public void envoyerArgent(Wallet destinataire, BigDecimal montant, BigDecimal taux) {
        if (destinataire == null || destinataire == this) {
            throw new IllegalArgumentException("Destinataire invalide");
        }
        verifierSolde(montant);
        verifierMontant(taux);
        BigDecimal recu = montant.multiply(taux).setScale(2, RoundingMode.HALF_UP);

        solde = solde.subtract(montant);
        historique.add(new Transaction("ENVOI", montant, LocalDateTime.now()));
        destinataire.solde = destinataire.solde.add(recu);
        destinataire.historique.add(new Transaction("RECEPTION", recu, LocalDateTime.now()));
    }

    public BigDecimal consulterSolde() {
        return solde;
    }

    public List<Transaction> consulterHistorique() {
        return Collections.unmodifiableList(historique);
    }

    public String getId() { return id; }
    public String getProprietaire() { return proprietaire; }
    public String getDevise() { return devise; }

    private void verifierMontant(BigDecimal montant) {
        if (montant == null || montant.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }
    }

    private void verifierSolde(BigDecimal montant) {
        verifierMontant(montant);
        if (montant.compareTo(solde) > 0) {
            throw new IllegalStateException("Solde insuffisant");
        }
    }
}

// Version provisoire : à remplacer par la classe Transaction du groupe
class Transaction {
    private final String type;
    private final BigDecimal montant;
    private final LocalDateTime date;

    Transaction(String type, BigDecimal montant, LocalDateTime date) {
        this.type = type;
        this.montant = montant;
        this.date = date;
    }

    @Override
    public String toString() {
        return date + " " + type + " " + montant;
    }
}