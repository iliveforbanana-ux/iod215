СБОРКА
1. Установить JDK 21 (например, Temurin 21).
2. Распаковать архив, открыть терминал в папке nightstalker.
3. Windows: gradlew.bat build     Linux/macOS: ./gradlew build
   (первый раз долго: скачивается Minecraft, нужен интернет)
4. Готовый мод: build/libs/nightstalker-1.0.0.jar (не тот, что с -sources)
5. Положить его в папку mods вместе с Fabric API для 1.21.1.

ПРОВЕРКА
/summon nightstalker:stalker  или яйцо призыва в креативе.
Атакует только в выживании/приключении и не на мирной сложности.
Ломает блоки, только если /gamerule mobGriefing true.
