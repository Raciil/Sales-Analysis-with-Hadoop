# Hadoop HDFS et MapReduce

Cluster Hadoop (Docker) et job MapReduce qui calcule le **total des ventes par magasin** sur un fichier de 4 138 476 lignes.

## Contenu
- `docker-compose.yml` : 7 conteneurs (1 NameNode, 3 DataNodes, 1 ResourceManager, 2 NodeManagers)
- `config/` : fichiers de configuration Hadoop
- `wordcount/` : projet Maven (Java 8) avec WordCount et TotalSales
- `data/purchases.zip` : jeu de données (zip du fichier `purchases.txt`)

## Structure du projet
```
.
├── config/                  fichiers de configuration Hadoop
├── data/                    jeu de données (purchases.zip)
├── wordcount/               projet Maven (Java 8)
├── .gitignore
├── docker-compose.yml       cluster Hadoop (7 conteneurs)
└── README.md
```

## Utilisation (Windows, cmd, dans le dossier du projet)

1. Décompresser les données :
```
tar -xf data\purchases.zip -C data
```

2. Lancer le cluster (Docker Desktop démarré) :
```
docker compose up -d
```

3. Mettre le fichier dans HDFS :
```
docker cp .\data\purchases.txt namenode:/tmp/purchases.txt
docker exec namenode hdfs dfs -mkdir -p /user/root/input
docker exec namenode hdfs dfs -put -f /tmp/purchases.txt /user/root/input
```

4. Compiler (Java 8 dans Docker) :
```
docker run --rm -v "%cd%\wordcount:/app" -v maven-repo:/root/.m2 -w /app maven:3.9-eclipse-temurin-8 mvn package
```

5. Lancer le job et afficher le résultat :
```
docker cp wordcount\target\wordcount-1-jar-with-dependencies.jar resourcemanager:/root/wordcount.jar
docker exec resourcemanager hadoop jar /root/wordcount.jar hadoop.mapreduce.tp1.TotalSales /user/root/input /user/root/output
docker exec resourcemanager hdfs dfs -cat /user/root/output/part-r-00000
```

Le résultat contient le total des ventes de 103 magasins.

## Interfaces web
- NameNode (HDFS, liste des DataNodes, explorateur de fichiers) : http://localhost:9870
- ResourceManager (YARN, suivi des jobs) : http://localhost:8088