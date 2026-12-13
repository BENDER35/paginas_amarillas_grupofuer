# Verificación email + LinkedIn — paginas_amarillas_grupofuer (v1.1.0, 2026-12-13)

Actualización masiva de la serie `paginas_amarillas_*`: búsqueda por correo y LinkedIn, verificación de correos e importación desde `sc_env_can (open)/enviados.json`.

- LinkedIn corporativo asignado: `(ninguno verificado)`
- Filas con LinkedIn tras la actualización: 0
- Correos con MX correcto en esta pasada: 2
- Correos importados desde enviados.json: 1

## Importados desde enviados.json

- `protecciondedatos@grupofuertes.com`

## Ficheros de datos

- CSV `datos/contactos.csv`: 2 filas, 0 con LinkedIn

## Avisos

- Grupo Fuertes: correo general info@grupofuertes.com publicado en la web oficial (consultada 2026-12-13); protecciondedatos@grupofuertes.com importado desde enviados.json. LinkedIn no asignado: la pagina 'Grupo Fuerte' localizada no es concluyente para este grupo.

## Idiomas de documentación

- es: `README.md`
- en: `README.en.md`
- eu: `README.eu.md`
- ast: `README.ast.md`

## Búsqueda por correo / LinkedIn

```bash
python3 buscar_contactos.py --email texto
python3 buscar_contactos.py --linkedin empresa
python3 buscar_contactos.py --con-email
python3 buscar_contactos.py --con-linkedin
```


Nota: `email_verificacion` = `ok_mx` (sintaxis + MX), `sintaxis_ok_sin_mx`, `sintaxis_invalida` o `sin_correo_publicado`. La titularidad de los correos importados desde enviados.json se infiere del localpart/dominio y debe confirmarse en la fuente oficial. No se han añadido perfiles personales de LinkedIn sin verificación concluyente.
