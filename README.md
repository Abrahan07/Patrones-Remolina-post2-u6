# apellido-post2-u6

**Patrones de Diseño de Software — Unidad 6: Antipatrones de Diseño**  
Post-Contenido 2 · Ingeniería de Sistemas · 2026

---

## Objetivo

Identificar y eliminar **Spaghetti Code** en un sistema de procesamiento de pedidos aplicando:

- **Patrón Strategy** → encapsula las reglas de descuento por tipo de cliente.
- **Patrón Command** → desacopla la solicitud de procesamiento de su ejecución.

---

## Estructura del proyecto

```
spaghetti-lab/
├── pom.xml
└── src/
    └── main/
        └── java/
            └── com/universidad/antipatrones/
                ├── Pedido.java
                ├── ProcesadorPedidos.java       ← Spaghetti Code (commit 1, eliminado en commit 3)
                ├── EstrategiaDescuento.java     ← Interfaz Strategy
                ├── DescuentoVIP.java
                ├── DescuentoPremium.java
                ├── DescuentoEstandar.java
                ├── ComandoPedido.java           ← Interfaz Command
                ├── ComandoProcesarPedido.java
                ├── SelectorEstrategia.java
                └── Main.java
```

---

## Arquitectura y patrones aplicados

### Diagrama de clases (versión refactorizada)

```
┌─────────────────────────────────────────────────────────────┐
│                        «interface»                          │
│                    EstrategiaDescuento                      │
│  + calcular(pedido: Pedido): double                         │
│  + getNombre(): String                                      │
└─────────────────┬───────────────────────────────────────────┘
                  │ implements
       ┌──────────┼──────────┐
       ▼          ▼          ▼
 DescuentoVIP  DescuentoPremium  DescuentoEstandar


┌─────────────────────────────────────────────┐
│                «interface»                  │
│               ComandoPedido                 │
│  + ejecutar(): void                         │
└──────────────────┬──────────────────────────┘
                   │ implements
                   ▼
      ┌────────────────────────────┐
      │   ComandoProcesarPedido    │
      │ - pedido: Pedido           │
      │ - estrategia:              │
      │     EstrategiaDescuento    │
      │ + ejecutar(): void         │
      └────────────────────────────┘
                   │ usa
                   ▼
            ┌────────────┐
            │   Pedido   │
            │ - id       │
            │ - tipo     │
            │ - total    │
            │ - promo    │
            └────────────┘

┌─────────────────────────────────┐
│       SelectorEstrategia        │
│  + seleccionar(tipo): Estrategia│
└─────────────────────────────────┘
```

### Patrón Strategy

`EstrategiaDescuento` define el contrato. Cada tipo de cliente tiene su propia clase con la lógica de cálculo completamente encapsulada. `SelectorEstrategia` actúa como único punto de decisión: recibe el tipo de cliente como `String` y devuelve la implementación correspondiente usando un `Map` inmutable.

### Patrón Command

`ComandoPedido` define la interfaz con el método `ejecutar()`. `ComandoProcesarPedido` agrupa el pedido y su estrategia, separando la *creación* del comando de su *ejecución*. En `Main`, los comandos se construyen con `stream().map(...)` y se ejecutan con `forEach(ComandoPedido::ejecutar)`, lo que hace trivial agregar colas, logs o reversión en el futuro.

---

## Comparación antes / después

| Aspecto | Spaghetti Code (`ProcesadorPedidos`) | Versión refactorizada |
|---|---|---|
| Niveles de anidamiento | **6** (`if` dentro de `if` dentro de `if`…) | **1–2** por método |
| Complejidad ciclomática | ~12 (un solo método) | ≤ 3 por clase |
| Clases involucradas | 1 | 8 (bien separadas) |
| Agregar nuevo tipo de cliente | Modificar el método principal | Crear nueva clase + registrar en el Map |
| Testabilidad | Imposible aislar una regla | Cada estrategia se prueba individualmente |
| Principio OCP | Violado | Respetado |
| Principio DRY | Lógica mezclada | Una responsabilidad por clase |

### Fragmento del Spaghetti Code (commit 1)

```java
// 6 niveles de anidamiento — difícil de leer, mantener y probar
if (tipo != null) {
    if (tipo.equals("VIP")) {
        if (total > 1000) {
            descuento = 0.35;
            if (promo != null && promo.equals("VIPEXTRA")) {
                descuento = 0.45;    // nivel 5
            }
        } else if (total > 500) {
            descuento = 0.25;
            if (promo != null && promo.startsWith("VIP")) {
                descuento = 0.30;    // nivel 5
            }
        }
        // ...
    }
}
```

### Equivalente refactorizado (versión final)

```java
// DescuentoVIP.java — máximo 2 niveles, lógica completamente encapsulada
public double calcular(Pedido pedido) {
    double base = pedido.getTotal() > 1000 ? 0.35 :
                  pedido.getTotal() > 500  ? 0.25 : 0.15;
    String promo = pedido.getCodigoPromo();
    if ("VIPEXTRA".equals(promo) && pedido.getTotal() > 1000) return 0.45;
    if (promo != null && promo.startsWith("VIP") && pedido.getTotal() > 500) return base + 0.05;
    return base;
}
```

---

## Salida de ejecución

```
Procesando pedido: P001
  Estrategia: VIP | Descuento: 45%
  Total final: $660.00
  [ALERTA] Pedido de alto valor: P001
Pedido P001 procesado.

Procesando pedido: P002
  Estrategia: VIP | Descuento: 30%
  Total final: $420.00
Pedido P002 procesado.

Procesando pedido: P003
  Estrategia: PREMIUM | Descuento: 15%
  Total final: $255.00
Pedido P003 procesado.

Procesando pedido: P004
  Estrategia: ESTANDAR | Descuento: 8%
  Total final: $138.00
Pedido P004 procesado.

Procesando pedido: P005
  Estrategia: ESTANDAR | Descuento: 0%
  Total final: $80.00
Pedido P005 procesado.
```

> La salida es equivalente a la del `ProcesadorPedidos` con Spaghetti Code para todos los casos de prueba.

---

## Cómo ejecutar el proyecto

**Requisitos:** Java JDK 17+, Maven 3.8+

```bash
# 1. Clonar el repositorio
git clone https://github.com/Abrahan07/Patrones-Remolina-post2-u6.git
cd Patrones-Remolina-post2-u6

# 2. Compilar
mvn compile

# 3. Ejecutar
mvn exec:java -Dexec.mainClass="com.universidad.antipatrones.Main"
```

---

## Salida de ejecución

![Captura de ejecución](docs/Captura-ejecución.png)
