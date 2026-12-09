# Modelo relacional de práctica

```mermaid
erDiagram
 TRABAJADOR ||--o{ HELADO : registra
 TRABAJADOR {
 int id PK
 string nombre
 string apellido
 string correo UK
 string rol
 }
 HELADO {
 string codigo PK
 int trabajador_id FK
 string tipo
 string nombre
 int precio
 string tamano
 date fecha
 string estado
 string sabor
 string mezcla
 boolean chocolate
 int bolas
 string base
 string envase
 }
 CONTROL_CAPACIDAD {
 int id PK
 }
```
Tabla única para la jerarquía; campos específicos no aplicables quedan NULL. Precio final derivado, no almacenado. Control_capacidad serializa altas y cambios de tipo.
