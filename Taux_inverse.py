# Sous Groupe 3 - Taux et Transfert
# Partie : Taux inverse
# Auteur : Hadassa

def calculer_taux_inverse(taux_direct):
    if taux_direct == 0:
        return 0
    return 1 / taux_direct

def convertir_avec_taux_inverse(montant, taux_direct):
    return montant * calculer_taux_inverse(taux_direct)

if __name__ == "__main__":
    print(calculer_taux_inverse(600))
    print(convertir_avec_taux_inverse(30000
