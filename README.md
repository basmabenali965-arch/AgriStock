# AgriStock

Application Android native (Java 17, minSdk 24) pour les petits agriculteurs : gérer les produits,
enregistrer les ventes et suivre les revenus. Room (Produit 1—N Vente), ViewModel + LiveData,
RecyclerView + ListAdapter + DiffUtil, ViewBinding, FR/EN, portrait/paysage, SharedPreferences.

## Ouvrir et lancer
1. Android Studio > File > Open > dossier `AgriStock`, attendre la synchronisation Gradle.
2. Si Android Studio propose de créer/mettre à jour le Gradle Wrapper ou de choisir le JDK : accepter (JDK 17).
3. Run sur émulateur/téléphone. APK : Build > Build Bundle(s)/APK(s) > Build APK(s) -> `app/build/outputs/apk/debug/app-debug.apk`.

## Package racine : tn.isim.agristock
ui (activités, adapters) · data (entity, dao, database, AgriRepository) · viewmodel · util

## Plan de commits Git (>= 10, 3 sprints)
Sprint 1 : init projet + Gradle · Splash + thème · entités Produit/Vente · DAO + AppDatabase · Repository + ViewModel · liste produits + formulaire (CRUD parent)
Sprint 2 : liste des ventes liée au produit · calcul revenu/moyenne/part · intents implicites (partage, e-mail, appel) · réglages SharedPreferences
Sprint 3 : strings FR/EN · layout-land · validations et correction de bogues · rapport + démo
