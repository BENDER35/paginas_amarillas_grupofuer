# Orientador de Usuario - Búsqueda de Contactos Grupo Fuertes (Bable / Asturianu)

## Introición
Este script busca datos de contactu y personaxes de referencia de "Grupo Fuertes" en directorios de archivos. Estáu pa Windows (.NET), Linux (Java) y multiplataforma (Python).

## Instalación

### En Windows
1. Asegúrate de tener .NET 8.0 SDK instaláu
2. Clona'l repositoriu o descarga los arquivos
3. Navega'l directoriu `.net/ContactSearchWindows`
4. Construye: `dotnet build`

### En Linux
1. Asegúrate de tener Java 21 JDK instaláu
2. Clona'l repositoriu o descarga los arquivos
3. Navega'l directoriu `.java/ContactSearchLinux`
4. Compila: `javac src/ContactSearch.java`

### En calquera sistemu
También está disponible la versión Python que trabaya n'osismuquier sistemu:
```bash
python3 src/contact_search.py
```

## Úsu Básicu

### Búsqueda de contactu
```bash
# Búsqueda básica
python3 src/contact_search.py "nom_empresa"

# Con directoriu escontraicináu
python3 src/contact_search.py "nom_empresa" -d /ruta/directorio

# Específico de tipu
python3 src/contact_search.py "nom_empresa" -t nom teléfonu email
```

### Búsqueda de personaxes de referencia
```bash
# Buscar direutores
python3 src/contact_search.py "empresa" -t dirautores

# Buscar güelgaes con filtru d'empresa
python3 src/contact_search.py "empresa" -c "Nome_empresa" -t güelgaes

# Buscar contaktu de prensa
python3 src/contact_search.py "empresa" -t prensa
```

## Parámetros Available

| Parámetru | Descripción | Exemple |
|-----------|-------------|---------|
| `termino` | Términu d'búsqueda obligatoriu | "Grupo Fuertes" |
| `-d, --directorio` | Direutoru onde buscar | `-d /home/user/docs` |
| `-t, --tipos` | Tipus de contactu pa buscar | `-t nom email` |
| `-c, --company` | Filtrar pol nom d'empresa | `-c "Grupo Fuertes"` |
| `-o, --output` | Guardar resultancia en fitxer JSON | `-o resultancia.json` |

## Tipus de Búsqueda Available

1. **nom**: Busca nombres que coincidan col términu d'búsqueda
2. **teléfono**: Busca archivos que contengan númberos de teléfonu
3. **email**: Busca archivos con direiciones d'email (caracteru @)
4. **cargo**: Busca cargos ejecutivu (direutor, güelga, prezidentu, manager)
5. **direutores**: Busca personas col rol de direutor
6. **güelgaes**: Busca persones güelgaes
7. **prensa**: Busca contactos de prensa y medios de comunicación
8. **tecnicos**: Busca técnicos, ingenieros o personal de TI

## Adibistes Practiques

### Adibide 1: Buscar tolos contactos d'una empresa
```bash
python3 src/contact_search.py "Grupo Fuertes" -d . -t nom teléfonu email cargo
```

### Adibide 2: Buscar sol direutores y güelgaes
```bash
python3 src/contact_search.py "Grupo Fuertes" -t direutores güelgaes
```

### Adibide 3: Guardar resultancia en JSON
```bash
python3 src/contact_search.py "Grupo Fuertes" -o resultancia.json
```

### Adibide 4: Buscar cola filtros combináu
```bash
python3 src/contact_search.py "Juan" -d . -c "Grupo Fuertes" -t nom email
```

## Interpretación de Resultancia

Los resultancia mostráense en formatu estructuráu:

```
=== KONTACU DATA ===
[nom] (3 resultancia):
  - archivu1.txt: contextu de la coincidencia
  - archivu2.json: contextu de la coincidencia

=== PERSONES DE REFERENCIA ===
[direutores] (2 resultancia):
  - empresa1: contextu
  - empresa2: contextu
```

Los resultancia includen:
- Nom del fitxer onde se conoció la coincidencia
- Ruta completa del fitxer
- Contextu (fragmentu del fitxer alredor del términu conocíu)
```

## Trobleos Ezeición

### Emaitzes non seyen atopar
- Verificar que'l directoriu existe y ye acessible
- Comprobar que los arquivos tengan extensiones soportades (.json, .csv, .txt, .xml, .yaml, .yml)
- Asigurarse de que'l términu d'búsqueda escribir correctu

### Errores de permisos
- Algunos arquivos pueden nun ser llegibles pol sistemi de permisos
- El script continuará buscando en otros arquivos

### Rendimientu en directorios grandes
- En directorios con moltes arquivos, la búsqueda pode tardar pocu segundos
- Pued limitar los tipus de búsqueda cola parámetru `-t` pa millorar el rendimientu

## Sustitución
Pa problemes o preguntes, consulte'l documentu completu o contacte cola equipe d'equipáu.