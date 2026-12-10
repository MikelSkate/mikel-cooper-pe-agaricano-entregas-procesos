# Práctica Tema 2 — Respuestas

## 1. Hilos

> ¿Qué hilos hay y cuántos de cada tipo? ¿Quién los crea y quién espera a quién?

**Respuesta:**

Tenemos 3 hilos seguros más el número de clientes que vaya a haber:
- Pizzero 1
- Bocatero 1
- Cliente N

Así que hay 2 + N hilos.

Los crea el main de Restaurante.

Los clientes esperan entre ellos si piden lo mismo. También puede llegar a ocurrir que el pizzero o el bocatero tenga que esperar a su cliente para que coja la pizza o el bocata, respectivamente.

---

## 2. Variables compartidas

> ¿Qué variables comparten varios hilos? Para cada una: quién la lee y quién la modifica.

**Respuesta:**

- numero de pizzas y bocadillos, la comparten Pizzero y cliente o Bocatero y cliente
- la caja, puede haber varios clientes sumando a la vez
- si esta abierto pizzero y bocatero

---

## 3. Semáforos

> ¿Cuántos semáforos necesitáis, con qué valor inicial, y qué protege cada uno?

**Respuesta:**

Va a ver un semaforo para cantidad de pizzas, otro para cantidad de bocatas, y otro para la caja, todos con valor 1

---

## 4. `run()` del cliente

> Escribid el `run()` del cliente en pseudocódigo y marcad dónde va cada `acquire()` y cada `release()`.

**Respuesta:**

```text
cliente run()
    int tipoProducto
    String Producto

    tipoProducto = random(0, 1)

    if tipoProducto == 1 {
        Producto = "pizza"
    } else {
        Producto = "bocata
    }

    if Producto == pizza and CantidadPizza > 0{
        sem.acquire()
        CantidadPizza--
        sem.release()
    }

    if Producto == bocata and CantidadBocata > 0{
        sem.acquire()
        CantidadBocata--
        sem.release()
    }


    

```

---

## 5. Espera del cliente

> El cliente al que le faltan productos espera 10 segundos. ¿Lo hace antes o después de soltar el mostrador? ¿Qué pasaría en el otro caso?

**Respuesta:**

---

## 6. Cierre del restaurante

> ¿Cómo se entera el pizzero de que el restaurante ha cerrado? ¿Cuándo y quién lo cierra?

**Respuesta:**
