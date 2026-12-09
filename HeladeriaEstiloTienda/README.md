# Mi Palito — material de práctica, no entregar como evaluación

1. Descomprimir. Abrir esta carpeta en IntelliJ como proyecto Maven (pom.xml). Seleccionar JDK 21.
2. Iniciar MySQL (XAMPP puede servir para práctica con MariaDB; la pauta exige MySQL u Oracle). Importar database/heladeria.sql en phpMyAdmin.
3. En terminal Windows ejecutar `mvnw.cmd javafx:run` (en PowerShell `./mvnw.cmd javafx:run`). También se puede ejecutar el objetivo Maven javafx:run desde IntelliJ. Maven requiere internet para dependencias.
4. Conexión local root sin contraseña por defecto; configurar DB_URL, DB_USER y DB_PASSWORD como variables de entorno si corresponde. No usar root en producción.

## Decisiones y límites
- 30 registros no descontinuados por tipo, incluye agotados.
- Aliado equivale a mixto; separar sabores con `/`. Chocolate y envase no agregan precio porque la ficha no define recargo. Precio base entero 1–1.000.000 CLP, rango elegido para práctica.
- Catálogo CRUD y asociación a trabajador; no incluye registro de ventas, autenticación ni caja.
- Sin historial Git inventado. El proyecto de evaluación debe ser creado por los estudiantes según las reglas del docente.
- Java 21 en lugar de 25 del ZIP de referencia; Maven no modular para simplificar.

## Practicar defensa
- Explicar por qué Helado es abstracta y cómo Calculable define el contrato.
- Comparar las dos implementaciones de calcularPrecioFinal y explicar el uso de List<Helado>.
- Seguir el flujo FXML → controlador → Repository → JDBC.
- Probar código duplicado, precio inválido, edición con código bloqueado, búsqueda, eliminación y persistencia al reiniciar.
- Registrar 30 de un tipo, intentar el 31, descontinuar uno y volver a intentar. Probar también cambio de tipo y reactivación.
- Explicar PreparedStatement y la transacción con bloqueo para R3.

- Variante de práctica sin DAO separado, a petición del usuario. La pauta escrita exige interfaz DAO e implementación concreta; confirmar la excepción con el docente.
