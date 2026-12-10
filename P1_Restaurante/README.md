# Práctica 1 · Restaurante de comida rápida

Simulación con semáforos de un restaurante con un pizzero, un bocatero y clientes.

## Cómo ejecutarlo

```
java Restaurante.java
```

El programa pregunta cuántos clientes entran en el restaurante.

## Diseño

- **Hilos:** 2 + N. Un `Pizzero`, un `Bocatero` y N `Cliente` (N lo elige el usuario). Los crea y arranca el `main`, que espera con `join()` a que terminen todos los clientes, cierra el restaurante (`abierto = false`) y después espera con `join()` a los dos cocineros antes de mostrar el resumen.
- **Variables compartidas:**
  - `disponibles` de cada mostrador: la incrementa su cocinero al dejar un producto y la leen y decrementan los clientes al coger.
  - `pizzasVendidas`, `bocadillosVendidos` y `recaudado`: las modifican los clientes al pagar y las lee el `main` al final.
  - `abierto`: la modifica el `main` al cerrar y la leen los cocineros en su `while`.
- **Semáforos:** 3, todos con valor inicial 1 (una persona a la vez):
  - uno por mostrador (pizzas y bocadillos), que protege su `disponibles`;
  - `semCaja`, que protege `pizzasVendidas`, `bocadillosVendidos` y `recaudado`.

  Los mensajes y las esperas (`sleep`) del cliente van fuera de los semáforos del mostrador, para que la sección crítica sea corta y no se bloquee a nadie mientras se espera.

## Ejecución de ejemplo con 3 clientes

```
¿Cuántos clientes entran hoy? 3
CLIENTE 3: entro y miro la carta...
CLIENTE 1: entro y miro la carta...
CLIENTE 2: entro y miro la carta...
Bocatero: cortar el pan durante 1
Pizzero: estirar masa durante 2
Bocatero: poner mayonesa en el pan durante 1
Bocatero: poner resto de ingredientes durante 2
Pizzero: poner ingredientes durante 1
Pizzero: cocinar la pizza durante 5
Bocatero: envolver el bocadillo durante 3
BOCATERO: dejo un bocata en el mostrador, ahora hay 1
Bocatero: cortar el pan durante 1
PIZZERO: dejo una pizza en el mostrador, ahora hay 1
Pizzero: estirar masa durante 2
Bocatero: poner mayonesa en el pan durante 1
Bocatero: poner resto de ingredientes durante 2
CLIENTE 3, quiere 2 bocadillo
CLIENTE 1, quiere 3 bocadillo
CLIENTE 2, quiere 2 pizza
CLIENTE 2, cojo 1 pizza
CLIENTE 3, cojo 1 bocadillo
CLIENTE 1, cojo 0 bocadillo
CLIENTE 2: me faltan 1, espero 10 segundos
CLIENTE 3: me faltan 1, espero 10 segundos
CLIENTE 1: me faltan 3, espero 10 segundos
Pizzero: poner ingredientes durante 1
Bocatero: envolver el bocadillo durante 3
Pizzero: cocinar la pizza durante 5
BOCATERO: dejo un bocata en el mostrador, ahora hay 1
Bocatero: cortar el pan durante 1
Bocatero: poner mayonesa en el pan durante 1
PIZZERO: dejo una pizza en el mostrador, ahora hay 1
Pizzero: estirar masa durante 2
Bocatero: poner resto de ingredientes durante 2
Pizzero: poner ingredientes durante 1
Bocatero: envolver el bocadillo durante 3
Pizzero: cocinar la pizza durante 5
CLIENTE 3, cojo 1 bocadillo
CLIENTE 2, cojo 1 pizza
CLIENTE 1, cojo 0 bocadillo
CLIENTE 1: me faltan 3, espero 10 segundos
CLIENTE 3: ha pagado 12 € y se despide. ¡Adiós!
CLIENTE 2: ha pagado 24 € y se despide. ¡Adiós!
BOCATERO: dejo un bocata en el mostrador, ahora hay 1
Bocatero: cortar el pan durante 1
Bocatero: poner mayonesa en el pan durante 1
Bocatero: poner resto de ingredientes durante 2
PIZZERO: dejo una pizza en el mostrador, ahora hay 1
Pizzero: estirar masa durante 2
Bocatero: envolver el bocadillo durante 3
Pizzero: poner ingredientes durante 1
Pizzero: cocinar la pizza durante 5
BOCATERO: dejo un bocata en el mostrador, ahora hay 2
Bocatero: cortar el pan durante 1
Bocatero: poner mayonesa en el pan durante 1
CLIENTE 1, cojo 2 bocadillo
CLIENTE 1: me faltan 1, espero 10 segundos
Bocatero: poner resto de ingredientes durante 2
PIZZERO: dejo una pizza en el mostrador, ahora hay 2
Pizzero: estirar masa durante 2
Bocatero: envolver el bocadillo durante 3
Pizzero: poner ingredientes durante 1
Pizzero: cocinar la pizza durante 5
BOCATERO: dejo un bocata en el mostrador, ahora hay 1
Bocatero: cortar el pan durante 1
Bocatero: poner mayonesa en el pan durante 1
Bocatero: poner resto de ingredientes durante 2
Bocatero: envolver el bocadillo durante 3
CLIENTE 1, cojo 1 bocadillo
CLIENTE 1: ha pagado 18 € y se despide. ¡Adiós!
PIZZERO: dejo una pizza en el mostrador, ahora hay 3
PIZZERO: el restaurante ha cerrado, me voy a casa
BOCATERO: dejo un bocata en el mostrador, ahora hay 1
BOCATERO: el restaurante ha cerrado, me voy a casa

===== EL RESTAURANTE HA CERRADO =====
Pizzas vendidas:     2
Bocadillos vendidos: 5
Dinero recaudado:    54 €
```

Comprobación: 2 pizzas × 12 € + 5 bocadillos × 6 € = 54 €, igual que lo recaudado.
