# Organisation:
#  1) Les sources (*.java) se trouvent dans le répertoire src
#
#  2) Les bytecodes (*.class) sont générés dans le répertoire out
#     La hiérarchie des sources (par package) est conservée.
#  3) Les sources (*.sql) se trouve dans le repertoire sql
#
#  4) Une librairie gui.jar est distribuée pour l'interface graphique. 
#     Elle se trouve dans le sous-répertoire lib.

all_tests: client epicier creation population suppression

# Compilation de l'interface Client:
compile-client:
	javac -cp "lib/ojdbc6.jar" -d out src/InterfaceTextuelleClient.java

client: compile-client
	java -cp "out:lib/ojdbc6.jar" InterfaceTextuelleClient

# Compilation de l'interface Epicier:
compile-Epicier:
	javac -cp "lib/ojdbc6.jar" -d out src/InterfaceTextuelleEpicier.java

epicier: compile-Epicier
	java -cp "out:lib/ojdbc6.jar" InterfaceTextuelleEpicier

# Compilation de la creation des tables:
compile-Creation:
	javac -cp "lib/ojdbc6.jar" -d out src/Creation.java

creation: compile-Creation
	java -cp "out:lib/ojdbc6.jar" Creation

# Compilation de la population des tables:
compile-Population:
	javac -cp "lib/ojdbc6.jar" -d out src/Population.java

population: compile-Population
	java -cp "out:lib/ojdbc6.jar" Population

# Compilation de la suppression des tables:
compile-Suppression:
	javac -cp "lib/ojdbc6.jar" -d out src/Suppression.java

suppression: compile-Suppression
	java -cp "out:lib/ojdbc6.jar" Suppression

# Pour compiler tous les fichiers Java trouvés
compile-all:
	find src -name "*.java" > sources.txt
	javac -d out -classpath lib/ojdbc6.jar @sources.txt
	rm sources.txt

clean:
	rm -rf out/*

#Aide
help:
	@echo "Commandes disponibles:"
	@echo "  make compile-all    - Compile tous les fichiers Java"
	@echo "  make all_tests      - Execute tous les tests "
	@echo "  make clean          - Nettoie le dossier out"
	@echo "  make init           - Crée la structure des dossiers dans out"

init:
	mkdir -p out
	mkdir -p sql