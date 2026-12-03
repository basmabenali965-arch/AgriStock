@echo off
REM === A lancer DANS le dossier AgriStock (celui qui contient app, gradle, build.gradle) ===
git init
git branch -M main

git add .gitignore README.md settings.gradle gradle.properties build.gradle app/build.gradle app/proguard-rules.pro gradle
git commit -m "Sprint 1: creation du projet et configuration Gradle"

git add app/src/main/java/tn/isim/agristock/data/entity
git commit -m "Sprint 1: entites Produit et Vente (relation 1-N)"

git add app/src/main/java/tn/isim/agristock/data/dao app/src/main/java/tn/isim/agristock/data/database
git commit -m "Sprint 1: DAO et AppDatabase Room"

git add app/src/main/java/tn/isim/agristock/data/AgriRepository.java app/src/main/java/tn/isim/agristock/viewmodel
git commit -m "Sprint 1: Repository et AgriViewModel"

git add app/src/main/AndroidManifest.xml app/src/main/java/tn/isim/agristock/AgriApp.java app/src/main/java/tn/isim/agristock/ui/SplashActivity.java app/src/main/java/tn/isim/agristock/ui/MainActivity.java app/src/main/java/tn/isim/agristock/ui/ProduitAdapter.java app/src/main/res/layout/activity_splash.xml app/src/main/res/layout/activity_main.xml app/src/main/res/layout/item_produit.xml app/src/main/res/menu app/src/main/res/drawable
git commit -m "Sprint 1: Splash, accueil et liste des produits"

git add app/src/main/java/tn/isim/agristock/ui/ProduitFormActivity.java app/src/main/res/layout/activity_produit_form.xml
git commit -m "Sprint 1: formulaire ajout et modification produit"

git add app/src/main/java/tn/isim/agristock/ui/ProduitDetailActivity.java app/src/main/java/tn/isim/agristock/ui/VenteFormActivity.java app/src/main/java/tn/isim/agristock/ui/VenteAdapter.java app/src/main/res/layout/activity_produit_detail.xml app/src/main/res/layout/activity_vente_form.xml app/src/main/res/layout/item_vente.xml
git commit -m "Sprint 2: ventes liees au produit et ecran detail"

git add app/src/main/java/tn/isim/agristock/util/CalcUtil.java app/src/main/java/tn/isim/agristock/util/Formats.java
git commit -m "Sprint 2: calculs metier (revenu, moyenne, pourcentage)"

git add app/src/main/java/tn/isim/agristock/util/IntentUtil.java
git commit -m "Sprint 2: intents implicites (partage, e-mail, appel)"

git add app/src/main/java/tn/isim/agristock/util/PrefsManager.java app/src/main/java/tn/isim/agristock/ui/SettingsActivity.java app/src/main/res/layout/activity_settings.xml
git commit -m "Sprint 2: reglages SharedPreferences (theme, tri, nom)"

git add app/src/main/res/values app/src/main/res/values-en
git commit -m "Sprint 3: ressources FR/EN, colors, dimens et themes"

git add app/src/main/res/layout-land
git commit -m "Sprint 3: layouts paysage (layout-land)"

git add .
git commit -m "Sprint 3: corrections finales"

git remote add origin https://github.com/basmabenali965-arch/AgriStock.git
git push -u origin main
pause
