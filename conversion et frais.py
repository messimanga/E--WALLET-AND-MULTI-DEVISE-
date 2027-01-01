# ========================================================================
# PORTEFEUILLE NUMERIQUE 
# Module : Conversion et frais de transfert 
# ========================================================================

# Taux de change par rapport a l'euro.
# Les taux sont des valeurs fictives de demonstraction,
# sauf la partie fixe XAF/XOF avec l'euro.
# A actualiser avec des taux de change fiables.
TAUX_VERS_EURO ={
    "XAF":1/655.957,
    "EURO":1,
    "USD":0.92,
    "GBP":1.18,
    "CAD":0.68,
    "CHF":1.05,
    "JPY":0.0062,
    "CNY":0.13,
    "MAD":0.092,
    "NGN":0.00058,
    "GHS":0.066,
    "ZAR":0.050,
    "XOF":1/655.957,
    "INR":0.011,
}
# Noms des monnaies

MONNAIES = {
    "XAF":"Franc  CFA d'Afrique centrale",
    "EUR":"Euro",
    "USD":"Dollar canadien",
    "GBP":"Livre sterling",
    "CAD":"Dollar canadien",
    "CHF":"Franc suisse",
    "JPY":"Yen japonais",
    "CNY":"Yuan chinois",
    "MAD":"Dirham marocain",
    "NGN":"Naira nigerian",
    "GHS":"Cedi ghanéen",
    "ZAR":"Rand sud-africain",
    "XOF":"Franc CFA d'Afrique de l'Ouest",
    "INR":"Roupie indienne"
}

# Frais et taxes de demonstraction

TAUX_FRAIS =2
TAUX_TAXE =10


def afficher_monnaies():
    print("\n===== MONNAIES DISPONIBLES =====")
    for code, nom in MONNAIES.items():
        print(code, ":",nom)

def convertir(montant, devise_depart, devise_arrivee):
            montant_en_euros = montant * TAUX_VERS_EURO[devise_depart]
            montant_converti = montant_en_euros / TAUX_VERS_EURO [devise_arrivee]
            return round(montant_converti, 2)


def calculer_frais(montant):
    frais = montant * TAUX_FRAIS / 100
    taxe = frais * TAUX_TAXE /100
    total = montant + frais + taxe 
    return round(frais,2), round(taxe,2), round(total,2)

def simuler_transfert():
    print("\n===== PORTE_MONNAIE NUMERIQUE =====")
def afficher_monnaie():
 
    try:
        montant = float(input("\nEntrez le montant a envoyer:"))

        if montant <= 0:
            print("Erreur : le montant doit etre positif.")
            return
        devise_depart = input(
            "\nEntrez la devise de depart : "
        ).upper()

        devise_arrivee = input(
            "Entrez la devise d'arrivee : "
        ).upper()

        if devise_depart not in TAUX_VERS_EURO:
            print("Erreur : devise d'arrivee inconnue.")
            return

        # Conversion du montant

        montant_converti = convertir(
            montant,
            devise_depart,
            devise_arrivee
        )

        # Calcul des frai

        frais, taxe, total, = calculer_frais(montant)

        # Affichage des resultats 
        
        print("\n===== RESULTAT DU TRANSFERT =====")
        print("Montant envoyé:", montant, devise_depart)
        print("Montant recu :", montant_converti, devise_arrivee)
        print("Frais de transfert :", frais, devise_depart)
        print("taxe :", taxe, devise_depart)
        print("Total a debiter :", total, devise_depart)
        print("\nSimulation terminee.")
        print("Aucun argent reel n'a ete transfere.")

    except ValueError:
        print("Erreur : veuillez entrer un montant numerique.")

# Programme principal
simuler_transfert()