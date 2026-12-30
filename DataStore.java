import java.util.Arraylist;
import java.util.list;
import java.io.BufferedWriter;
import publicjava.io.FileWriter;
import java.io.IOException;
public class DataStore {
     private list<User>users;
     private list<Wallet>wallets;
     private list<transaction>transacions;
     private list<ExchangeRate>exchangerates;
public DataStore() {
    users=new Arraylist<>();
    wallets=new Arraylist<>();
    transactions=new Arraylist<>();
    exchangerates=new Arraylist<>();
}
 public void saveData() {
   try (BufferedWriter writer = new BufferedWriter(new fileWriter("wallet_data.txt"))) {
    writer.write("UTILISATEURS");
    writer.newLine();
    for (User user : users) {
        writer.write (String.valueOf (users));
        writer.newline();
   } 
   writer.write("PORTEFEUILLES");
   writer.newLine();
   for (Wallet wallet : wallets) {
       writer.write(String.valueOf(wallet));
       writer.newLine();
   }
   writer.write("TRANSACTIONS");
   writer.newLine();
   for (Transaction transaction : transactions) {
       writer.write(String.valueOf(transaction));
       writer.newLine();
   }
   writer.write("TAUX DE CHANGE");
   writer.newLine();
   for (ExchangeRate exchangerate : exchangerates) {
       writer.write(String.valueOf(exchangerate));
       writer.newLine();
   }
   System.out.println("Données sauvegardées avec succès dans le fichier wallet_data.txt");
} catch (IOException e) {
   System.out.println("Erreur lors de la sauvegarde des données : " + e.getMessage());
 }
}