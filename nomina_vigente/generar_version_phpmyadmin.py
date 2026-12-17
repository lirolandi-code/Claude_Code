# Genera 01_nomina_vigente_carga_phpmyadmin.sql (sin comentarios) a partir del script completo.
# Uso: python3 generar_version_phpmyadmin.py 01_nomina_vigente_carga.sql 01_nomina_vigente_carga_phpmyadmin.sql
import sys
src, dst = sys.argv[1], sys.argv[2]
out = []
for line in open(src, encoding='utf-8').read().split('\n'):
    if line.strip().startswith('--'):
        continue
    # quitar comentario al final de la línea, respetando strings entre comillas
    res, q, i = [], False, 0
    while i < len(line):
        c = line[i]
        if c == "'":
            q = not q
        if not q and line.startswith('-- ', i):
            break
        res.append(c); i += 1
    l = ''.join(res).rstrip()
    if l == '' and (not out or out[-1] == ''):
        continue
    out.append(l)
hdr = ("-- nomina_vigente: instalación (versión compacta para phpMyAdmin, sin comentarios).\n"
       "-- Generada desde 01_nomina_vigente_carga.sql. Ejecutar con $$ en el campo Delimitador.\n")
open(dst, 'w', encoding='utf-8').write(hdr + '\n'.join(out).strip() + '\n')
