from flask import Flask, request, jsonify
from flask_cors import CORS
import numpy as np
from sklearn.linear_model import LinearRegression

app = Flask(__name__)
CORS(app)  # Autorise les appels depuis le backend Java


# ============================================================
#  ENDPOINT 1 : PRÉVISION DU SOLDE (Machine Learning)
# ============================================================
@app.route('/api/prevision', methods=['POST'])
def prevision():
    """
    Reçoit l'historique des dépenses mensuelles et prédit
    les dépenses du mois prochain + le solde prévu.
    Utilise la régression linéaire (scikit-learn).
    """
    donnees = request.get_json()
    solde_actuel = donnees.get('soldeActuel', 0)
    depenses_par_mois = donnees.get('depensesParMois', [])

    if len(depenses_par_mois) < 2:
        return jsonify({
            'possible': False,
            'message': "Pas assez de données pour une prévision (au moins 2 mois nécessaires)."
        })

    # Préparer les données pour le modèle
    X = np.array(range(len(depenses_par_mois))).reshape(-1, 1)
    y = np.array([m['total'] for m in depenses_par_mois])

    # Entraîner le modèle de régression linéaire
    modele = LinearRegression()
    modele.fit(X, y)

    # Prédire le mois suivant
    prochain_mois_index = len(depenses_par_mois)
    depense_prevue = modele.predict([[prochain_mois_index]])[0]
    depense_prevue = max(0, depense_prevue)

    solde_prevu = solde_actuel - depense_prevue

    # Analyser la tendance (pente de la droite)
    pente = modele.coef_[0]
    if pente > 20:
        tendance = "hausse"
    elif pente < -20:
        tendance = "baisse"
    else:
        tendance = "stable"

    # Niveau de confiance : basé sur le nombre de mois de données
    if len(depenses_par_mois) >= 5:
        confiance = "élevée"
    elif len(depenses_par_mois) >= 3:
        confiance = "moyenne"
    else:
        confiance = "faible"

    return jsonify({
        'possible': True,
        'depensePrevue': round(depense_prevue, 2),
        'soldePrevu': round(solde_prevu, 2),
        'tendance': tendance,
        'confiance': confiance,
        'nbMoisAnalyses': len(depenses_par_mois),
        'message': f"Dépenses prévues le mois prochain : {round(depense_prevue, 2)} DT"
    })


# ============================================================
#  ENDPOINT 2 : RAPPORT COMPLET + CONSEILS INTELLIGENTS
# ============================================================
@app.route('/api/rapport', methods=['POST'])
def rapport():
    """
    Analyse complète des finances de l'utilisateur et génère
    un rapport détaillé + des conseils personnalisés.
    """
    d = request.get_json()

    solde = d.get('soldeActuel', 0)
    revenu_mensuel = d.get('revenuMensuel', 0)
    revenus_mois = d.get('revenusMois', 0)
    depenses_mois = d.get('depensesMois', 0)
    depenses_par_categorie = d.get('depensesParCategorie', {})
    depenses_mois_precedent = d.get('depensesMoisPrecedent', 0)
    budgets = d.get('budgets', [])
    objectifs = d.get('objectifs', [])

    rapport = {}
    conseils = []
    points_forts = []
    points_faibles = []

    # ---------- 1. BILAN DU MOIS ----------
    bilan = revenus_mois - depenses_mois
    rapport['bilan'] = round(bilan, 2)
    rapport['revenusMois'] = round(revenus_mois, 2)
    rapport['depensesMois'] = round(depenses_mois, 2)

    # Taux d'épargne (part du revenu non dépensée)
    if revenus_mois > 0:
        taux_epargne = ((revenus_mois - depenses_mois) / revenus_mois) * 100
    else:
        taux_epargne = 0
    rapport['tauxEpargne'] = round(taux_epargne, 1)

    # ---------- 2. PLUS GROSSE DÉPENSE ----------
    if depenses_par_categorie:
        cat_max = max(depenses_par_categorie, key=depenses_par_categorie.get)
        montant_max = depenses_par_categorie[cat_max]
        part = (montant_max / depenses_mois * 100) if depenses_mois > 0 else 0
        rapport['plusGrosseCategorie'] = cat_max
        rapport['plusGrosseMontant'] = round(montant_max, 2)
        rapport['plusGrossePart'] = round(part, 1)
    else:
        rapport['plusGrosseCategorie'] = None

    # ---------- 3. COMPARAISON MOIS PRÉCÉDENT ----------
    if depenses_mois_precedent > 0:
        variation = ((depenses_mois - depenses_mois_precedent) / depenses_mois_precedent) * 100
        rapport['variationDepenses'] = round(variation, 1)
    else:
        rapport['variationDepenses'] = None

    # ---------- 4. SCORE DE SANTÉ FINANCIÈRE (sur 100) ----------
    score = 50
    if taux_epargne >= 20:
        score += 25
        points_forts.append(f"Excellent taux d'épargne de {round(taux_epargne)}% ce mois-ci.")
    elif taux_epargne >= 10:
        score += 15
        points_forts.append(f"Bon taux d'épargne de {round(taux_epargne)}%.")
    elif taux_epargne < 0:
        score -= 20
        points_faibles.append("Vous avez dépensé plus que vos revenus ce mois-ci.")

    if solde > revenu_mensuel:
        score += 15
        points_forts.append("Votre solde est confortable (supérieur à un mois de revenu).")
    elif solde < 0:
        score -= 25
        points_faibles.append("Votre solde est négatif, attention aux découverts.")

    budgets_depasses = [b for b in budgets if b.get('utilise', 0) > b.get('limite', 0)]
    if budgets_depasses:
        score -= 10 * len(budgets_depasses)
        for b in budgets_depasses:
            points_faibles.append(f"Budget « {b['nom']} » dépassé.")
    elif budgets:
        points_forts.append("Tous vos budgets sont respectés.")

    score = max(0, min(100, score))
    rapport['score'] = score

    if score >= 75:
        rapport['scoreLabel'] = "Excellente santé financière"
    elif score >= 50:
        rapport['scoreLabel'] = "Santé financière correcte"
    else:
        rapport['scoreLabel'] = "Santé financière à surveiller"

    # ---------- 5. CONSEILS INTELLIGENTS ----------

    # Conseil sur la plus grosse dépense
    if rapport.get('plusGrosseCategorie') and rapport['plusGrossePart'] > 30:
        cat = rapport['plusGrosseCategorie']
        montant = rapport['plusGrosseMontant']
        economie = round(montant * 0.15, 2)
        conseils.append({
            'icone': 'bi-scissors',
            'titre': f"Réduire les dépenses en {cat}",
            'texte': f"« {cat} » représente {rapport['plusGrossePart']}% de vos dépenses ({montant} DT). "
                     f"En réduisant de 15%, vous économiseriez {economie} DT par mois."
        })

    # Conseils sur les objectifs (plan d'épargne adapté au temps restant)
    for o in objectifs:
        cible = o.get('cible', 0)
        actuel = o.get('actuel', 0)
        jours = o.get('joursRestants')
        reste = cible - actuel
        if reste > 0 and jours is not None and jours > 0:
            if jours >= 30:
                mois_restants = jours / 30
                par_mois = reste / mois_restants
                texte = (f"Il vous reste {round(reste)} DT à épargner en {jours} jours. "
                         f"Épargnez environ {round(par_mois)} DT par mois pour y arriver à temps.")
            elif jours >= 7:
                semaines = jours / 7
                par_semaine = reste / semaines
                texte = (f"Il vous reste {round(reste)} DT à épargner en {jours} jours. "
                         f"Épargnez environ {round(par_semaine)} DT par semaine pour y arriver à temps.")
            else:
                texte = (f"Il vous reste {round(reste)} DT à épargner en seulement {jours} jour(s). "
                         f"L'objectif est très proche de son échéance.")
            conseils.append({
                'icone': 'bi-piggy-bank',
                'titre': f"Plan d'épargne : {o['nom']}",
                'texte': texte
            })
        elif reste > 0 and jours is not None and jours <= 0:
            conseils.append({
                'icone': 'bi-exclamation-triangle',
                'titre': f"Objectif dépassé : {o['nom']}",
                'texte': f"La date limite est passée et il manquait {round(reste)} DT. "
                         f"Pensez à prolonger la date ou à ajuster votre objectif."
            })

    # Conseil sur les budgets presque atteints
    for b in budgets:
        limite = b.get('limite', 0)
        utilise = b.get('utilise', 0)
        if limite > 0:
            pct = (utilise / limite) * 100
            if 80 <= pct <= 100:
                reste_budget = limite - utilise
                conseils.append({
                    'icone': 'bi-shield-exclamation',
                    'titre': f"Attention au budget {b['nom']}",
                    'texte': f"Vous avez utilisé {round(pct)}% de ce budget. "
                             f"Il ne reste que {round(reste_budget)} DT pour finir le mois. Limitez ces dépenses."
                })

    # Conseil général sur le taux d'épargne
    if taux_epargne < 10 and revenus_mois > 0:
        conseils.append({
            'icone': 'bi-lightbulb',
            'titre': "Augmentez votre épargne",
            'texte': "Votre taux d'épargne est faible. Essayez la règle 50/30/20 : "
                     "50% pour les besoins, 30% pour les envies, 20% pour l'épargne."
        })

    # Si tout va bien
    if not conseils:
        conseils.append({
            'icone': 'bi-check-circle',
            'titre': "Continuez comme ça !",
            'texte': "Vos finances sont bien gérées ce mois-ci. Aucune action urgente nécessaire."
        })

    rapport['conseils'] = conseils
    rapport['pointsForts'] = points_forts
    rapport['pointsFaibles'] = points_faibles

    return jsonify(rapport)


@app.route('/api/sante', methods=['GET'])
def sante():
    return jsonify({'status': 'Le service IA fonctionne'})


if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
