<p align="center">
  <img src="docs/portada.webp" alt="Rakku: tres mapaches en una azotea de noche, rodeados de globos">
</p>

<p align="center">
  <b>Los globos de la feria van a por la pizza de los mapaches. ¡Reviéntalos!</b>
</p>

<p align="center">
  <a href="https://github.com/hectoormv/Rakku/releases/latest/download/Rakku.apk"><img src="docs/descargar.webp" width="320" alt="Descargar para Android"></a>
</p>

<p align="center">
  <img src="docs/inicio.webp" width="31%" alt="Portada del juego">
  <img src="docs/playa.webp" width="31%" alt="Partida en la playa">
  <img src="docs/luna.webp" width="31%" alt="Partida en la luna">
</p>

## 15 defensores

Empiezas con cuatro y consigues los demás al subir de nivel.

<p align="center">
  <img src="docs/defensores.webp" alt="Los 15 defensores del juego">
</p>

## 25 niveles

🏙️ Ciudad · 🎪 Feria · 🏖️ Playa · ❄️ Nieve · 🌙 Luna · 🏜️ Desierto · 🌋 Volcán

Cuando hay una versión nueva, el juego te avisa y se actualiza solo con pulsar un botón.

<details>
<summary>Para desarrolladores</summary>

- **El juego** está en `index.html` y **la app de Android** en `android/`.
- Cada subida a `main` crea una versión con su APK. El título del commit es el texto del aviso que ven los jugadores.
- Para publicar la versión web, elige **GitHub Actions** en **Settings > Pages**.
- El secreto `FIRMA` guarda la firma de la app. Sin él, un APK nuevo no se instala encima del anterior.
- Hecho con [Three.js](https://threejs.org) (MIT). Tipografías Titan One y Baloo 2 (SIL OFL).

</details>
