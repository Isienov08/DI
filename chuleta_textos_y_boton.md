# Chuleta: textos de ejemplo + activar botón (Swing / NetBeans)

## Idea
- Campo vacío → texto de ejemplo en **gris**.
- Al hacer clic (**focusGained**) → se borra el texto de ejemplo y se escribe en **negro**.
- Al salir vacío (**focusLost**) → vuelve el texto de ejemplo en gris.
- Cada tecla (**keyReleased**) → se comprueba si los dos campos están rellenos para activar el botón.

## Propiedades (Design)
- `EscritorContraseña` → text: `********` · echoChar: `*`

## Constantes y método de comprobación
```java
private static final String TEXTO_USUARIO = "Ingrese su nombre de usuario";
private static final String TEXTO_CONTRASEÑA = "********";
private static final Color GRIS = new Color(153, 153, 153);

private void comprobarCampos() {
    String usuario = EscritorUsuario.getText();
    String contraseña = new String(EscritorContraseña.getPassword());
    boolean usuarioOk = !usuario.isEmpty() && !usuario.equals(TEXTO_USUARIO);
    boolean contraseñaOk = !contraseña.isEmpty() && !contraseña.equals(TEXTO_CONTRASEÑA);
    setBotonActivo(usuarioOk && contraseñaOk);
}
```

## Eventos de un JTextField (usuario)
```java
// focusGained
if (EscritorUsuario.getText().equals(TEXTO_USUARIO)) {
    EscritorUsuario.setText("");
    EscritorUsuario.setForeground(Color.BLACK);
}
// focusLost
if (EscritorUsuario.getText().isEmpty()) {
    EscritorUsuario.setText(TEXTO_USUARIO);
    EscritorUsuario.setForeground(GRIS);
}
// keyReleased
comprobarCampos();
```

## Eventos de un JPasswordField (contraseña)
> En un JPasswordField se usa `getPassword()` (devuelve `char[]`), no `getText()`.
```java
// focusGained
if (new String(EscritorContraseña.getPassword()).equals(TEXTO_CONTRASEÑA)) {
    EscritorContraseña.setText("");
    EscritorContraseña.setForeground(Color.BLACK);
}
// focusLost
if (EscritorContraseña.getPassword().length == 0) {
    EscritorContraseña.setText(TEXTO_CONTRASEÑA);
    EscritorContraseña.setForeground(GRIS);
}
// keyReleased
comprobarCampos();
```

## Que el campo no coja el foco al abrir
Al abrir la ventana, Swing pone el foco en el primer campo y el texto de ejemplo se borraría.
En el JFrame → **windowOpened**:
```java
jPanel5.requestFocusInWindow();
```

## Ventana emergente al pulsar "Iniciar sesión"
Import:
```java
import javax.swing.JOptionPane;
```
Evento **mouseClicked** del botón (`BotonInicioOpaco`):
```java
if (botonActivo) {
    String usuario = EscritorUsuario.getText();
    String contraseña = new String(EscritorContraseña.getPassword());

    JOptionPane.showMessageDialog(this,
            "Datos del login:\nUsuario: " + usuario + "\nPassword: " + contraseña);

    setBotonActivo(true); // devuelve el botón a rosa al cerrar la ventana emergente
}
```
- `if (botonActivo)` → con algún campo vacío el clic no hace nada.
- `showMessageDialog(this, ...)` → ventana centrada sobre la nuestra, con icono de información y título "Mensaje". `\n` = salto de línea.
- `setBotonActivo(true)` → al cerrar la ventana emergente, Swing no siempre avisa de que el ratón salió del botón, así que lo devolvemos a rosa a mano.

## Fuente Roboto metida en el proyecto
Así se ve bien en cualquier PC, aunque no tenga Roboto instalada.

1. Archivos en `src/fuentes/`: `Roboto-Regular.ttf` y `Roboto-Bold.ttf` (del repo oficial `googlefonts/roboto`).
2. Imports:
```java
import java.awt.Font;
import java.io.InputStream;
```
3. Métodos:
```java
private Font cargarFuente(String ruta) {
    try (InputStream is = getClass().getResourceAsStream(ruta)) {
        return Font.createFont(Font.TRUETYPE_FONT, is);
    } catch (Exception e) {
        logger.log(java.util.logging.Level.WARNING, "No se pudo cargar la fuente " + ruta, e);
        return new Font("SansSerif", Font.PLAIN, 12); // fuente de reserva
    }
}

private void aplicarFuentes() {
    Font normal = cargarFuente("/fuentes/Roboto-Regular.ttf");
    Font negrita = cargarFuente("/fuentes/Roboto-Bold.ttf");

    botonX.setFont(negrita.deriveFont(36f));
    Inicio.setFont(negrita.deriveFont(28f));
    Usuario.setFont(negrita.deriveFont(12f));
    Contraseña.setFont(negrita.deriveFont(12f));
    EscritorUsuario.setFont(normal.deriveFont(14f));
    EscritorContraseña.setFont(normal.deriveFont(14f));
    BotonInicioOpaco.setFont(negrita.deriveFont(20f));
    jLabel2.setFont(negrita.deriveFont(48f));
    jLabel3.setFont(negrita.deriveFont(48f));
}
```
4. En el constructor, justo después de `initComponents();`:
```java
aplicarFuentes();
```
- `getResourceAsStream("/fuentes/...")` → lee el `.ttf` desde dentro del proyecto (igual que las imágenes).
- `Font.createFont(...)` crea la fuente con tamaño 1 → `deriveFont(36f)` hace una copia con el tamaño que queramos (la `f` es porque pide un `float`).
- Dos archivos (Regular y Bold) porque son fuentes distintas; poner negrita a la Regular la "engorda" artificialmente y se ve peor.
- Si falla la carga, no se rompe el programa: usa una fuente de reserva y avisa en la consola.
- En el diseñador de NetBeans se sigue viendo Segoe UI; Roboto se ve **al ejecutar**.

## Trucos
- Si no ves los cambios al ejecutar → **Clean and Build (Shift+F11)**.
- Los eventos se añaden en **Design → Properties → Events**, no escribiendo el listener a mano (NetBeans regenera `initComponents()`).
