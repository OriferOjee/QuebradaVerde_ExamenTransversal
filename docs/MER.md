# Modelo entidad-relación de Quebrada Verde

```mermaid
erDiagram
    ESTABLECIMIENTO ||--o{ ACTIVIDAD : solicita
    ESTABLECIMIENTO {
        VARCHAR2 codigo PK "20 caracteres"
        VARCHAR2 nombre "100 caracteres, obligatorio"
    }
    ACTIVIDAD {
        VARCHAR2 codigo PK "AMB-0000"
        VARCHAR2 codigo_establecimiento FK "Obligatorio"
        VARCHAR2 tipo "Visita guiada o taller"
        VARCHAR2 descripcion "200 caracteres, obligatoria"
        DATE fecha_registro "Obligatoria"
        NUMBER participantes "1 a 40"
        NUMBER duracion_horas "1 a 6"
        VARCHAR2 estado "Registrado, En proceso, Listo o Cerrado"
        VARCHAR2 dificultad "Solo visita guiada"
        NUMBER longitud_km "Solo visita guiada, 1 a 5, un decimal"
        VARCHAR2 tema "Solo taller"
        VARCHAR2 kit "Solo taller"
    }
```

Un establecimiento puede solicitar cero o más actividades. Cada actividad debe
referenciar exactamente un establecimiento. La clave foránea se guarda en
`ACTIVIDAD.codigo_establecimiento`.

El nombre depende de la clave de `ESTABLECIMIENTO` y se consulta con un JOIN.
Los atributos de una actividad dependen de su código. Ambas claves son simples
y se mantiene el nombre del establecimiento fuera de `ACTIVIDAD`, sin dependencia
transitiva en esa tabla. El precio se calcula desde el modelo y no se almacena.

`ACTIVIDAD` representa la jerarquía con un discriminador `tipo`. El CHECK
`ck_act_atributos_tipo` asegura que los campos propios del subtipo estén
completos y que los del otro subtipo sean nulos. El detalle ejecutable del
esquema está en `sql/02_tablas.sql`.
