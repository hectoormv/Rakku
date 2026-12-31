# Rakku

Juego de defensa por oleadas en 3D para móvil. Rakku y su banda de mapaches protegen su pizza de los globos que se han escapado de la feria.

- 25 niveles en 15 mapas
- 15 defensores que se desbloquean al subir de nivel, con ametralladora y láser
- Globos metalizados, de acero y estrellas de oro
- Avisa cuando hay una versión nueva

## Descargar para Android

[Descargar Rakku.apk](https://github.com/hectoormv/Rakku/releases/latest/download/Rakku.apk) y ábrelo en el móvil. Android pedirá permiso para instalar apps desde el navegador.

Las actualizaciones se descargan dentro del juego: sale un aviso y basta con pulsar **Actualizar**. Solo hace falta un APK nuevo si cambia la propia app (la carpeta `android`). Para poder instalarlo encima del anterior, el repositorio necesita un secreto `FIRMA` con la firma de la app; sin él, cada APK lleva una firma temporal.

## Jugar en la web

Abre la página del juego en el móvil. Para tenerlo como una app, usa «Añadir a pantalla de inicio» en el menú del navegador.

## Publicar

1. En el repositorio, entra en **Settings > Pages** y en **Source** elige **GitHub Actions**.
2. Sube cualquier cambio a la rama `main`. GitHub publica el juego solo.

## Actualizaciones

Cada subida a `main` crea una versión nueva (1.1, 1.2, 1.3...). Quien tenga el juego abierto verá el aviso con el botón **Actualizar** en unos minutos. El texto del aviso es el título del commit, así que escríbelo pensando en los jugadores.

No cambies `__VERSION__` a mano: lo rellena la acción al publicar.

## Hecho con

[Three.js](https://threejs.org) r128, con licencia MIT (`three-LICENSE.txt`). Tipografías Titan One y Baloo 2, con licencia SIL Open Font License.
