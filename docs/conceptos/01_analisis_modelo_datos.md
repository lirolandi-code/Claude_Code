# Administrador de Conceptos de Cálculo: análisis del modelo de datos

Este análisis sale de la documentación funcional (`Liquidaciones_SV2400.pdf`), de la estructura de `milegajo` (MySQL 5.7.18) y de los datos de prueba de `sv_conpref0`, `sv_forpref0`, `sv_opepref0`, `estpref0`, `ddupref0` y `nr_infinite_tabpdat2`.

En cada regla se indica qué tan segura es:

- ✅ **Confirmado:** sale del PDF o de una correspondencia exacta en los datos.
- 🟡 **Inferido:** se deduce del uso en las fórmulas y hay que validarlo con el sistema actual.
- ❓ **Pendiente:** no se puede deducir y hay que consultarlo.

Todas las tablas son `latin1`. La aplicación PHP tiene que leer y grabar en ese charset (o convertir) para no romper caracteres como `Ñ` y `#`.

---

## 1. Tablas que intervienen

| Tabla | Rol | Registros (prueba) |
|---|---|---|
| `sv_conpref0` | Definición de conceptos (`CONCOF='C'`) y auxiliares (`CONCOF='X'`) | 695 C + 410 X |
| `sv_forpref0` | Líneas de fórmula (hasta 12 por concepto o auxiliar) | 4.880 |
| `sv_opepref0` | Diccionario de **operadores con nombre** y su definición codificada | 1.148 |
| `estpref0` | Estructuras de datos del legajo (una tabla `sv_usrp<cod>` por estructura) | 322 |
| `ddupref0` | Diccionario de campos (tipo, longitud, tabla asociada) | 1.679 |
| `nr_infinite_tabpdat2` | Tablas del sistema (`TABCOD` / `TABITE` → `TABNOM`, `TABNUM`) | 68.219 |

Ninguna de las tres tablas centrales tiene clave primaria y dos son MyISAM. La clave lógica es:

- `sv_conpref0`: (`CONCOF`, `CONCOD`)
- `sv_forpref0`: (`FORCOF`, `FORCOD`, `FORLIN`). ⚠️ `FORCOD` y `FORLIN` son `varchar`, pero se comparan como número.
- `sv_opepref0`: (`OPEOPE`), es decir, el nombre del operador. Ver §4.4 sobre duplicados.

Como son MyISAM, no hay transacciones. Para grabar una fórmula completa de forma atómica hay que migrar estas tablas a InnoDB o usar `LOCK TABLES`. Ver §7.

---

## 2. `sv_conpref0`: definición del concepto

| Campo | Significado | Valores |
|---|---|---|
| `CONCOF` | Concepto o auxiliar | `C` / `X` ✅ |
| `CONCOD` | Código, de 1 a 999 | ✅ |
| `CONDES` | Descripción, 20 caracteres | ✅ |
| `CONTIP` | Tipo de concepto | ver tabla 2.1 |
| `CONASI` | Tipo de asignación | `F` Fija · `V` Variable · `A` Automática ✅ |
| `CONPER` | Permanencia | `Q` Quincenal · `M` Mensual · `A` Anual · `F` Fija · vacío (ver 2.2) |
| `CONPTR` | Modo de impresión | `I` Solo importe (`*IMP`) · `A` Unidades e importe (`*AMB`) · `N` No imprime (`*NO`) ✅ |
| `CONHIS` | Períodos retroactivos (historia) | 0 a 24 ✅ |
| `CONAGU` | Participa en el tope de aportes ✅ | `S`/`N` (la pantalla dice «Tope de aportes»; el nombre de la columna es histórico) |
| `CONGAN` | Participa en Imp. Ganancias | `S`/`N` ✅ |
| `CONSIN` | Se usa en informes especiales ✅ | `A` sí / `N` no |
| `CONOBR` | Concepto de obra social | `N` en todos los registros |
| `CONTIE` + `CONTIC` | Transferencia del **importe** a estructura + campo | ✅ |
| `CONOPI` | Operación de la transferencia de importe | `+` `-` `=` ✅ |
| `CONTUE` + `CONTUC` | Transferencia de **unidades** a estructura + campo | ✅ |
| `CONOPU` | Operación de la transferencia de unidades | `+` `-` `=` ✅ |
| `CONEVE` + `CONEVC` | Evaluación automática: estructura + campo | ✅ |
| `CONEVO` | Evaluación automática: código de comparación | `00` a `05` (ver 2.3) |
| `CONEVV` | Evaluación automática: valor contra el que se compara | `'3'` numérico · `"S"` alfanumérico ✅ |
| `CONWUN` | Obtener unidades según auxiliar ✅ | Número de auxiliar que calcula las unidades (por ejemplo, 351 → 123); 0 = no |

Los auxiliares (`X`) solo usan `CONCOD` y `CONDES`. El resto queda en blanco o en 0, con `CONPTR='N'` y `CONHIS=0`.

### 2.1 `CONTIP`: tipo de concepto ✅

Confirmado por el usuario. **No sigue el orden del combo de la pantalla:**

| Código | Tipo | Ejemplos en la base |
|---|---|---|
| 1 | Haberes con aporte (`*HCA`) | 100 Sueldo básico, 160 Riesgo |
| 2 | Haberes sin aporte (`*HSA`) | 185 Desarraigo, 200 Lic. no usufructuada |
| 3 | Asignaciones familiares (`*ASG`) | Cónyuge, Hijo, Prenatal |
| 4 | Retenciones (`*RET`) | 405 Aporte jubilatorio, 980 Imp. Ganancias |
| 5 | Aportes patronales (`*APP`) | Contr. O. Social, Contr. Pat. Jub. |
| 6 | Otros (`*OTS`) | 999 Neto a cobrar, Ayuda escolar, Capital seguro |
| 7 | Deducciones (`*DED`) | Seguro obligatorio, afiliaciones sindicales |

### 2.2 `CONPER`: permanencia ✅

Confirmado por el usuario:

| Código | Permanencia | Uso |
|---|---|---|
| `Q` | Quincenal | sin registros |
| `M` | Mensual | la más usada |
| `A` | Anual | sin registros |
| `F` | Fija | muy usada |
| vacío | Sin permanencia | |

No hay semestral.

### 2.3 Evaluación automática: `CONEVO` ✅

Usa un código de dos dígitos distinto del de las operaciones de fórmula (§3.2). Confirmado por el usuario:

| Código | Condición | Casos en la base | Ejemplo |
|---|---|---|---|
| `00` | `=` | 70 | `O10O23 00 "S"` (tiene seguro = S) |
| `01` | `<>` | 3 | `R94I81 01 "S"` en 175 |
| `02` | `>=` | 2 | |
| `04` | `<` | 0 | |
| `03` | `<=` | 11 | `O10O08 03 '9'` en 405 Aporte jubilatorio |
| `05` | `>` | 16 | `Q42D74 05 '0'` en 335 Inasist. movilidad |

---|---|---|
| `00` | `O10O23 00 "S"` (tiene seguro = S) | `=` (70 casos) |
| `03` | `O10O08 03 '9'` en 405 Aporte jubilatorio | `<>` (aporta si la situación de cargo no es 9) |
| `05` | `Q42D74 05 '0'` en 335 Inasist. movilidad | `>` |
| `01`, `02` | `R94I81 01 "S"` en 175 | ❓ |

---

## 3. `sv_forpref0`: fórmula

Cada fila es una línea: `FOROP1` (operador 1) · `FOROPE` (operación) · `FOROP2` (operador 2). Hay como máximo 12 líneas.

### 3.1 Contenido de `FOROP1` y `FOROP2`

| Forma | Significado | Ejemplo |
|---|---|---|
| `'texto'` | Constante. Usa coma decimal | `'1'`, `'0,14'`, `'30000'` |
| número sin comillas | Constante (formato heredado, aparece en pocas líneas) | `5;1` en el concepto 455 |
| `*PALABRA` | Valor del sistema (§5) | `*SUMA HCA`, `*IMPORTE` |
| otro texto | Nombre de un operador de `sv_opepref0` (§4) | `ESCALAFON 110` |
| vacío | Sin operando | |
| texto sin comillas, en el operador 2 de una comparación, que no es un operador | Valor de tabla (`TABITE`) con el que se compara el operador 1. **Se graba con 15 posiciones** (el largo de `TABITE`), no con 17 | `ESCALAFON = N` (113 líneas) |

Relleno: los operadores y las constantes entre comillas se graban rellenados con espacios hasta 17; los valores de tabla, hasta 15; los números sueltos, sin relleno. Guardar respetando estas tres reglas deja la tabla idéntica (verificado regrabando las 753 fórmulas válidas de la base de prueba).

### 3.2 `FOROPE`: código de operación

| Código | Operación | Seguridad | Evidencia |
|---|---|---|---|
| 1 | `+` | ✅ | El concepto 100 coincide con la pantalla |
| 2 | `-` | ✅ | |
| 3 | `/` | ✅ | Auxiliar 1: `/ '2'` |
| 4 | `x` | ✅ | Auxiliar 3: `x UNIDAD 1` |
| 5 | `=` (`*=`) | ✅ | Concepto 100: `IND-CALC-DISP *= '1'` |
| 6 | `>` | ✅ | Confirmado por el usuario |
| 7 | `<` | ✅ | Concepto 150: `*IMPORTE < '0'` → `x '0'` (anula negativos) |
| 8 | `*NO` (else) | ✅ | |
| 9 | `*FIN` (cierra un bloque) | ✅ | |
| 10 | `<>` (`*N=`) | ✅ | Confirmado por el usuario. Coincide con el auxiliar 499 del PDF: `*MMAA RETRO *N= '0'` |
| 11 | `>=` | ✅ | Auxiliar 56: `DIF FECHAS >= '2680'` → x 0,14; si no, `>= '2190'` → x 0,09 |
| 12 | `<=` | ✅ | Auxiliar 35: `PARTIDA <= AMPOS` → partida; si no, AMPOS (mínimo) |

### 3.3 Semántica de evaluación ✅

- Hay un acumulador por concepto o auxiliar que **arranca en 0**. Las operaciones aritméticas aplican `acumulador = acumulador <op> operador2`.
- En las líneas de comparación, `FOROP1` se compara con `FOROP2`. Si se cumple, se ejecutan las líneas hasta el `*NO` o el `*FIN` que corresponde. Si no se cumple, se salta al `*NO` (si existe) o al `*FIN`.
- Los bloques se pueden anidar (el concepto 140 tiene tres niveles) y cada comparación necesita su `*FIN`.
- Las líneas `*NO` y `*FIN` no llevan operandos. Esto se verificó en las 996 líneas de este tipo.
- Las comparaciones siempre llevan `FOROP1`. Esto también se verificó en todos los casos.
- En los valores de tabla con opción 4 (por importe del concepto, ver §4.2), el acumulador se usa como clave y **se reinicia** antes de devolver el valor.

---

## 4. `sv_opepref0`: operadores con nombre

`OPETIP` es el tipo de operador. `OPEOPE` es el nombre de hasta 17 caracteres que se usa en las fórmulas. `OPEDEF` es la definición, codificada según el tipo.

| `OPETIP` | Tipo (pantalla) | Cantidad |
|---|---|---|
| 1 | Datos del legajo | 192 |
| 2 | Valores de tabla | 109 |
| 3 | Período retroactivo | 109 |
| 4 | Valores del sistema | 0 (son palabras reservadas `*`, ver §5) |
| 5 | Concepto | 405 |
| 6 | Auxiliar | 333 |

### 4.1 Tipo 1: dato del legajo ✅/🟡

Formato: `EEE CCC F [S]`, sin espacios.

- `EEE`: estructura (`estpref0.ESTCES`).
- `CCC`: campo (`ddupref0.DDUCOD`). La columna física es `sv_usrp<eee>.<EEE><CCC>`.
- `F`: «Toma tabla o primario» ✅, para campos que son un código:
  - `N` = `*NO`: el código del legajo que se está valorizando (casi todos).
  - `P` = `*PR`: el código del legajo primario (único caso: `Q01Z49P`, CODIGO O.SOCIAL.).
  - `*SI`: el valor numérico de la tabla vinculada al campo en el diccionario. No aparece en los datos; el módulo lo graba como `S` (❓ confirmar la letra).
- `S`: formato para la fecha recuperada ✅ (opcional, solo para campos fecha `DDUFOR=3`).

| Sufijo | Devuelve | Ejemplo |
|---|---|---|
| (ninguno) | El valor completo (fecha AAMMDD) | `O10O06N` → ESCALAFON |
| `1` | AAMM | `Q09E99N1` → AAMM ACCIDENTE |
| `2` | MMDD | (no aparece en los datos) |
| `3` | Solo el año (AA) | `A01A41N3` → AÑO BAJA |
| `4` | Solo el mes (MM) | `A01A41N4` → MES BAJA |
| `5` | Solo el día (DD) | `Q09F01N5` → DIA ALTA |

### 4.2 Tipo 2: valor de tabla ✅

Formato: `TTT O RESTO`.

- `TTT`: código de tabla (`nr_infinite_tabpdat2.TABCOD`).
- `O`: opción para obtener el ítem que se busca (`TABITE`). El valor que se devuelve es `TABNUM`.

| `O` | Opción (pantalla) | `RESTO` | Ejemplo |
|---|---|---|---|
| 1 | Por código de auxiliar | Auxiliar, 3 dígitos | `SI11034` → tabla SI1, ítem = resultado del auxiliar 034 |
| 2 | Por constante | `"002"` o `'1'` | `LIQ2"002"`, `AMP2'1'` |
| 3 | Por campo/estructura | `EEECCC` | `CAR3O10O08` → tabla CAR, ítem = campo O10O08 del legajo |
| 4 | Por importe del concepto | `WWIMP` | `UMA4WWIMP` → ítem = acumulador actual (por ejemplo, `*MMAA RETRO / 10000`) |

`TABITE` se guarda con ceros a la izquierda hasta 15 posiciones en los ítems numéricos (por ejemplo, `000000000001224`).

### 4.3 Tipo 3: período retroactivo ✅

Formato: `CCC T PP Q A`, 8 caracteres.

| Parte | Significado | Ejemplo `1302010N` |
|---|---|---|
| `CCC` | Concepto | 130 |
| `T` | Tipo de valor: `1` `*UNI` · `2` `*IMP` | 2 → importe |
| `PP` | Período hacia atrás, de 01 a 24 | 01 |
| `Q` | Quincena: 0, 1 o 2 | 0 |
| `A` | Obtiene valores acumulados: `S`/`N` | N |

Ejemplo del PDF: `CTO100 RETRO` = `1002010N`.

### 4.4 Tipo 5: concepto ✅

Formato: `CCC T`, es decir, el código del concepto (sin ceros a la izquierda) más un dígito de tipo de valor. Por ejemplo, `1002` es el concepto 100 con `*IMP`, `92` es el concepto 9 con `*IMP` y `138` es el concepto 13 con `*UNMAT`.

| `T` | Valor | Significado |
|---|---|---|
| 1 | `*UNI` | Todas las unidades |
| 2 | `*IMP` | Todos los importes |
| 3 | `*UNIMES` | Unidades del MMAA de la carátula |
| 4 | `*IMPMES` | Importes del MMAA de la carátula |
| 5 | `*MMAARE` | MMAA retroactivo del concepto |
| 6 | `*UNMAS` | Unidades con el mismo MMAA retro y la misma secuencia |
| 7 | `*IMMAS` | Importe con el mismo MMAA retro y la misma secuencia |
| 8 | `*UNMAT` | Unidades totales con el mismo MMAA retro |
| 9 | `*IMMAT` | Importes totales con el mismo MMAA retro |

### 4.5 Tipo 6: auxiliar ✅

`OPEDEF` es el número de auxiliar, sin ceros a la izquierda.

### 4.6 Observaciones sobre los datos

- Varios nombres distintos apuntan a la misma definición: `ESCALAFON` y `SIT.CAR.`/`SIT.CARG`/`SIT.CARGO`/`SIT. CARGO` → `O10O08N`. Es válido; son alias.
- ⚠️ Hay **nombres que solo difieren en espacios finales**. Hay que comparar con `RTRIM` y el nombre tiene que ser único después de recortarlo.
- Hay operadores sin uso, por ejemplo `JJJJJ`, `KKKK` y `LLLLL` → 1002. Conviene que la nueva versión los muestre ("operadores no referenciados").
- Encoding: hay nombres con `Ñ` en `latin1` (`AÑOS ANTIGUEDAD`) y otros que usan `#` como sustituto (`A#O BAJA`).

---

## 5. Valores del sistema (palabras `*`) ✅

Son los que se usan en las fórmulas de prueba (cantidad de líneas):

| Valor | Usos | Significado |
|---|---|---|
| `*SUMA HCA` | 90 | Suma de haberes con aporte del legajo |
| `*UNIDADES` | 63 | Unidades informadas para el concepto |
| `*IMPORTE` | 39 | Importe calculado hasta el momento en el concepto |
| `*VALOR` | 38 | Valor calculado hasta el momento en el auxiliar |
| `*SUMA HSA` | 19 | Suma de haberes sin aporte |
| `*MES LIQ` / `*A#O LIQ` / `*FECHA LIQ` | 13 / 8 / 1 | Datos de la carátula de la liquidación |
| `*LIQUIDACION` | 11 | ❓ |
| `*MMAA RETRO` | 8 | MMAA retroactivo del concepto llamador |
| `*SUMA ASG` / `*SUMA RET` / `*SUMA DED` | 6 / 3 / 2 | Sumas por tipo de concepto |
| `*SUMA HCA RET` | 2 | Suma de HCA con aguinaldo `S` y el mismo MMAA retro |
| `*SUMA HCA MES` / `*SUMA HSA MES` / `*SUMA BSF MES` | 2 / 1 / 2 | Sumas del mes de la carátula |
| `*GANANCIAS`, `*AJUSTE GCIAS`, `*D COR/A#` | 1 c/u | Rutinas especiales ❓ |

El listado completo no está en ninguna base de datos: es la TAB1/TAB1A del sistema actual, que pasó haberes. Tiene 120 valores en 18 grupos (los dos primeros dígitos del código: 01 acumuladores por tipo de concepto, 02 cálculos del legajo, 03 valores del concepto/auxiliar, 04 tipo de proceso, 05 fechas de la habilitación, 06 fechas del legajo, 07 a 18 acumuladores de tiempo). Haberes marcó 64 como los que se usan y devuelven un valor correcto (grupos 01 a 06, salvo `*MEJOR SALARIO`, `*MEJOR SAL. A#O`, `*QUINCENA` y los cuatro `* ING CPTDA`). Está completo en `ConceptosCatalogo::valoresSistemaCompleto()`: el editor solo ofrece los que se usan y avisa (sin impedir grabar) si una fórmula usa uno en desuso. Hoy el único caso es `*D COR/A#`, en una línea.

---

## 6. Estructuras y campos (`estpref0` / `ddupref0`)

- `estpref0.ESTCES` es el código de estructura (`A01`, `O10`…) y `ESTNOM` es la descripción. La tabla física es `sv_usrp` + código en minúsculas: `O10` → `sv_usrpo10`.
- `ESTCLR`: `S` indica estructura múltiple (varias filas por legajo) y `N` simple. 🟡
- `ddupref0.DDUFOR`: `1` numérico · `2` alfanumérico · `3` fecha (CAAMMDD, longitud 7) ✅.
- `DDULON` / `DDUDEC`: longitud y decimales. `DDUTAB` es la tabla del sistema asociada (por ejemplo, `O06` ESCALAFON → tabla `CON`). Con esto se arma el combo de valores en la evaluación automática y en el selector de constantes.
- `DDUOBL`: obligatorio. `DDUINF` / `DDUSUP`: rango.

---

## 7. Consideraciones para la nueva versión

1. **Integridad sin transacciones (MyISAM).** La forma más simple de grabar una fórmula es borrar sus líneas e insertarlas de nuevo, todo de una vez. Recomendación: `ALTER TABLE ... ENGINE=InnoDB` sobre `sv_forpref0` y `sv_opepref0`, y agregar `PRIMARY KEY`. Antes hay que verificar que el liquidador AS/400 o Java no dependa de MyISAM.
2. **Validaciones al grabar una fórmula:**
   - máximo 12 líneas;
   - bloques balanceados (cada comparación con su `*FIN`; `*NO` solo dentro de un bloque y como máximo uno por bloque);
   - las comparaciones llevan operador 1;
   - `*NO` y `*FIN` van sin operandos;
   - cada operando con nombre existe en `sv_opepref0`;
   - los auxiliares no se referencian a sí mismos en forma circular.
3. **Al borrar un concepto, un auxiliar o un operador**, primero hay que verificar que no se use en otras fórmulas ni en otros operadores (tipos 5 y 6).
4. **Codificación de `OPEDEF`.** Hay que encapsularla en una única clase (codec) con *round-trip*: decodificar y volver a codificar tiene que dar el mismo string.
5. **Liquidación de prueba.** El PDF la menciona como la forma de validar fórmulas. Queda fuera de este punto, pero el *parser* de fórmulas que se arme acá tiene que servir para el evaluador.

---

## 8. Preguntas pendientes

1. ~~Códigos de operación~~ (todos confirmados por el usuario). ~~Códigos de `CONEVO`~~ (confirmados, §2.3).
2. ~~Confirmar el mapeo de `CONTIP`~~ (confirmado). Permanencia resuelta (§2.2).
3. ~~`CONSIN='A'`, `CONWUN`, marca `P`, formatos de fecha~~ (respondidos por haberes). Falta confirmar la letra que se graba para `*SI` en el tipo 1 (el módulo usa `S`).
4. ~~Listado completo de valores del sistema~~ (§5). En el documento, los `*D COR/TR…` figuran con los códigos 1601 a 1604, repetidos con `*MS TRA…`; el módulo los toma como 1701 a 1704.
5. Si el liquidador lee estas tablas en línea (si migrar a InnoDB lo afecta).
