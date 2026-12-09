# Guía de Usuario - Búsqueda de Contactos Grupo Fuertes (Español)

## Introducción
Este script busca datos de contacto y personas de referencia de "Grupo Fuertes" en directorios de archivos. Está disponible para Windows (.NET), Linux (Java) y multiplataforma (Python).

## Instalación

### En Windows
1. Asegúrate de tener .NET 8.0 SDK instalado
2. Clona el repositorio o descarga los archivos
3. Navega al directorio `.net/ContactSearchWindows`
4. Ejecuta: `dotnet build`

### En Linux
1. Asegúrate de tener Java 21 JDK instalado
2. Clona el repositorio o descarga los archivos
3. Navega al directorio `.java/ContactSearchLinux`
4. Compila: `javac src/ContactSearch.java`

### En cualquier sistema
También está disponible la versión Python que funciona en cualquier sistema:
```bash
python3 src/contact_search.py
```

## Uso Básico

### Búsqueda de contactos
```bash
# Búsqueda básica
python3 src/contact_search.py "nombre_empresa"

# Con directorio especificado
python3 src/contact_search.py "nombre_empresa" -d /ruta/directorio

# Específico de tipos
python3 src/contact_search.py "nombre_empresa" -t nombre telefono email
```

### Búsqueda de personas de referencia
```bash
# Buscar directores
python3 src/contact_search.py "empresa" -t directores

# Buscar gerentes con filtro de empresa
python3 src/contact_search.py "empresa" -c "NombreEmpresa" -t gerentes

# Buscar contacto de prensa
python3 src/contact_search.py "empresa" -t contacto_prensa
```

## Parámetros Disponibles

| Parámetro | Descripción | Ejemplo |
|-----------|-------------|---------|
| `termino` | Término de búsqueda obligatorio | "Grupo Fuertes" |
| `-d, --directorio` | Directorio donde buscar | `-d /home/user/docs` |
| `-t, --tipos` | Tipos de contacto a buscar | `-t nombre email departamento` |
| `-c, --company` | Filtrar por nombre de empresa | `-c "Grupo Fuertes"` |
| `-o, --output` | Guardar resultados en archivo JSON | `-o resultados.json` |

## Tipos de Búsqueda Disponibles

1. **nombre**: Busca nombres que coincidan con el término de búsqueda
2. **telefono**: Busca archivos que contengan números de teléfono
3. **email**: Busca archivos con direcciones de email (caracter @)
4. **cargo**: Busca cargos ejecutivos (director, gerente, presidente, manager)
5. **directores**: Busca personas con rol de director
6. **gerentes**: Busca personas con rol de gerente
7. **contacto_prensa**: Busca contactos de prensa y medios de comunicación
8. **tecnicos**: Busca técnicos, ingenieros o personal de TI
9. **departamento**: Busca departamentos o secciones dentro de organizaciones
10. **ubicacion**: Busca direcciones, ubicaciones geográficas o direccións
11. **area**: Busca áreas, zonas o regiones específicas

## Ejemplos Prácticos

### Ejemplo 1: Buscar todos los contactos de una empresa
```bash
python3 src/contact_search.py "Grupo Fuertes" -d . -t nombre telefono email cargo
```

### Ejemplo 2: Buscar solo directores y gerentes
```bash
python3 src/contact_search.py "Grupo Fuertes" -t directores gerentes
```

### Ejemplo 3: Guardar resultados en JSON
```bash
python3 src/contact_search.py "Grupo Fuertes" -o resultados.json
```

### Ejemplo 4: Buscar con filtros combinados
```bash
python3 src/contact_search.py "Juan" -d . -c "Grupo Fuertes" -t nombre email
```

## Interpretación de Resultados

Los resultados se muestran en formato estructurado:

```
=== DATOS DE CONTACTO ===
[nombre] (3 resultados):
  - archivo1.txt: contexto de la coincidencia
  - archivo2.json: contexto de la coincidencia

=== PERSONAS DE REFERENCIA ===
[directores] (2 resultados):
  - empresa1: contexto
  - empresa2: contexto
```

Los resultados incluyen:
- Nombre del archivo donde se encontró la coincidencia
- Ruta completa del archivo
- Contexto (fragmento del archivo alrededor del término encontrado)

## Solución de Problemas

### No se encuentran resultados
- Verifica que el directorio existe y es accesible
- Comprueba que los archivos tengan extensiones soportadas (.json, .csv, .txt, .xml, .yaml, .yml)
- Asegúrate de que el término de búsqueda esté escrito correctamente

### Errores de permisos
- Algunos archivos pueden no ser legibles debido a permisos del sistema
- El script continuará buscando en otros archivos

### Rendimiento en directorios grandes
- En directorios con muchos archivos, la búsqueda puede tardar algunos segundos
- Puedes limitar los tipos de búsqueda con el parámetro `-t` para mejorar rendimiento

## Soporte
Para problemas o preguntas, consulta la documentación completa o contacta al equipo de desarrollo.