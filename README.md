<p align="center"><img src="assets/logo.png" alt="LightCTF" width="200"></p>

# LightCTF

Plugin Paper de Capture the Flag : deux équipes (rouge et bleue), des kits choisis auprès d'un PNJ, et la première équipe à atteindre le score fixé gagne.

## Prérequis

- Paper 26.3
- Java 25

## Installation

1. Télécharge le `.jar` depuis les [Releases](../../releases) ou compile-le (voir plus bas).
2. Place-le dans le dossier `plugins/` du serveur, puis redémarre le serveur.
3. Configure `plugins/LightCTF/config.yml`.

## Utilisation

| Commande | Permission | Effet |
|----------|------------|-------|
| `/ctf` | `lightctf.admin` (op par défaut) | Lance la partie |

## Configuration

Tout se règle dans `config.yml`, dont chaque option est commentée :

- `world` : monde de la partie
- `score-to-win` : nombre de drapeaux à capturer pour gagner
- `end-delay` : délai avant le retour au lobby
- `lobby-spawn` : point d'apparition du lobby
- `teams` : points d'apparition des joueurs, du drapeau et du PNJ pour chaque équipe
- `kits` : objets, armure et effets de chaque kit

## Compilation

```sh
gradle build          # jar dans build/libs/
gradle runServer      # lance un serveur Paper de test avec le plugin
```
