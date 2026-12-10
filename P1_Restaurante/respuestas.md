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

Además, el main espera con `join()` a que terminen todos los clientes, cierra el restaurante y después espera con `join()` al pizzero y al bocatero antes de sacar el resumen.

---

## 2. Variables compartidas

> ¿Qué variables comparten varios hilos? Para cada una: quién la lee y quién la modifica.

**Respuesta:**

- numero de pizzas y bocadillos en el mostrador (`disponibles`), la comparten Pizzero y cliente o Bocatero y cliente: el cocinero la suma al dejar un producto y el cliente la lee y la resta al coger
- la caja (`pizzasVendidas`, `bocadillosVendidos` y `recaudado`), puede haber varios clientes sumando a la vez; el main solo la lee al final
- si esta abierto (`abierto`): la cambia el main al cerrar y la leen pizzero y bocatero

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
    m = al azar pizzas o bocadillos
    quiero = al azar de 1 a 4
    tengo = 0
    dormir 10 segundos                      (se decide)

    mientras tengo < quiero
        m.sem.acquire()                     <-- entra al mostrador
        necesito = quiero - tengo
        si necesito > m.disponibles
            cojo = m.disponibles            (coge todos los que hay)
            tengo = tengo + m.disponibles
            m.disponibles = 0
        si no
            cojo = necesito                 (coge solo los que le faltan)
            tengo = tengo + necesito
            m.disponibles = m.disponibles - necesito
        m.sem.release()                     <-- sale del mostrador

        escribir cuántos ha cogido (cojo)   (fuera del semáforo)

        si tengo < quiero
            dormir 10 segundos              (fuera del semáforo)

    semCaja.acquire()                       <-- entra a la caja
    sumar quiero a pizzasVendidas o bocadillosVendidos
    recaudado = recaudado + quiero * m.precio
    semCaja.release()                       <-- sale de la caja

    escribir cuánto ha pagado y despedirse
```

La comprobación de cuántos hay se hace después del `acquire()`: si se mirase antes, otro cliente podría llevárselos entre la comprobación y el `acquire()`.

---

## 5. Espera del cliente

> El cliente al que le faltan productos espera 10 segundos. ¿Lo hace antes o después de soltar el mostrador? ¿Qué pasaría en el otro caso?

**Respuesta:**

Después de soltarlo (después del `release()`).

Si esperase con el mostrador cogido, nadie más podría entrar durante esos 10 segundos: ni los otros clientes, ni el cocinero para dejar productos. Así el cliente estaría esperando a que se llene un mostrador que él mismo está bloqueando, y los demás clientes se quedarían parados sin motivo.

---

## 6. Cierre del restaurante

> ¿Cómo se entera el pizzero de que el restaurante ha cerrado? ¿Cuándo y quién lo cierra?

**Respuesta:**

Lo cierra el main, poniendo `abierto = false`, cuando ya ha hecho `join()` de todos los clientes, es decir, cuando se ha ido el último.

El pizzero se entera porque su bucle es `while (abierto)`: cuando termina la pizza que tenía a medias vuelve a comprobar la condición, ve que es `false`, sale del bucle y se va a casa. Esa última pizza no se vende. Después el main hace `join()` del pizzero y del bocatero y saca el resumen.
