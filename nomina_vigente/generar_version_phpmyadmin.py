# Genera la instalación para phpMyAdmin a partir de 01_nomina_vigente_carga.sql:
#   phpmyadmin/1_tablas.sql          tablas auxiliares       (delimitador ;)
#   phpmyadmin/2_funciones.sql       funciones de conversión (delimitador //)
#   phpmyadmin/3_procedimiento.sql   sp_carga_nomina_vigente (delimitador //)
# Sin comentarios y en partes chicas: phpMyAdmin 2.x se traba procesando el
# script completo de una sola vez.
#
# Uso: python3 generar_version_phpmyadmin.py
import os

AQUI = os.path.dirname(os.path.abspath(__file__))
ORIGEN = os.path.join(AQUI, '01_nomina_vigente_carga.sql')
DESTINO = os.path.join(AQUI, 'phpmyadmin')


def sin_comentarios(texto):
    out = []
    for line in texto.split('\n'):
        if line.strip().startswith('--'):
            continue
        res, q, i = [], False, 0
        while i < len(line):
            c = line[i]
            if c == "'":
                q = not q
            if not q and line.startswith('-- ', i):
                break
            res.append(c)
            i += 1
        out.append(''.join(res).rstrip())
    return '\n'.join(out)


def sentencias(texto):
    """Separa por el terminador $$ del script completo."""
    partes = [p.strip() for p in texto.split('$$')]
    return [p for p in partes if p]


def main():
    sql = sentencias(sin_comentarios(open(ORIGEN, encoding='utf-8').read()))
    modo = "SET SQL_MODE = 'NO_ENGINE_SUBSTITUTION'"
    tablas, funciones, proc = [], [], []
    for s in sql:
        cab = ' '.join(s.split()[:3]).upper()
        if cab.startswith(('USE ', 'SET ')):
            continue
        if 'FUNCTION' in cab:
            funciones.append(s)
        elif 'PROCEDURE' in cab:
            proc.append(s)
        else:
            tablas.append(s)

    os.makedirs(DESTINO, exist_ok=True)
    aviso = '-- Generado desde 01_nomina_vigente_carga.sql: no editar a mano.\n'

    def escribir(nombre, titulo, delim, cuerpo):
        with open(os.path.join(DESTINO, nombre), 'w', encoding='utf-8') as f:
            f.write(f'-- {titulo}\n{aviso}')
            if delim != ';':
                f.write(f'-- phpMyAdmin: escribir  {delim}  en el campo "Delimitador" antes de ejecutar.\n')
            else:
                f.write('-- phpMyAdmin: dejar el campo "Delimitador" en  ;\n')
            f.write('\n')
            for s in cuerpo:
                f.write(s + delim + '\n\n')

    escribir('1_tablas.sql', 'nomina_vigente - paso 1 de 3: tablas auxiliares', ';',
             ['USE milegajo'] + tablas)
    escribir('2_funciones.sql', 'nomina_vigente - paso 2 de 3: funciones', '//',
             ['USE milegajo', modo] + funciones)
    escribir('3_procedimiento.sql', 'nomina_vigente - paso 3 de 3: procedimiento de carga', '//',
             ['USE milegajo', modo] + proc)


if __name__ == '__main__':
    main()
