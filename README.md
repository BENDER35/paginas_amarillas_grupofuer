# Contact Search Script - Grupo Fuertes

## Overview
Script para buscar datos de contacto y personas de referencia de "Grupo Fuertes" en directorios y archivos del sistema. Disponible en tres plataformas:

- **.NET** para Windows
- **Java** para Linux  
- **Python** (multiplataforma)

## Características
- Búsqueda de contactos por nombre, teléfono, email y cargo
- Búsqueda de personas de referencia (directores, gerentes, contacto de prensa, técnicos)
- Filtro por nombre de empresa
- salida de resultados en formato JSON
- Soporte multiplataforma

## Quick Start

### Python (Multiplataforma)
```bash
# Clonar o descargar el repositorio
git clone <repository-url>
cd paginas_amarillas_grupofuer

# Ejecutar búsqueda Python
python3 src/contact_search.py "termino_busqueda" -d /ruta/directorio

# Ejemplo
python3 src/contact_search.py "Grupo Fuertes" -d . -t nombre telefono email
```

### .NET (Windows)
```powershell
# Navegar al proyecto
cd .net/ContactSearchWindows

# Compilar
dotnet build

# Ejecutar
.\bin\Debug\netX.0\ContactSearchWindows.exe "termino_busqueda" -d C:\ruta\directorio
```

### Java (Linux)
```bash
# Navegar al proyecto
cd .java/ContactSearchLinux

# Compilar
javac src/ContactSearch.java

# Ejecutar
java -cp src com.grupofuer.contactsearch "termino_busqueda" -d /ruta/directorio
```

## Parámetros

| Parámetro | Descripción | Predeterminado |
|-----------|-------------|----------------|
| `termino` | Término de búsqueda obligatorio | - |
| `-d, --directorio` | Directorio donde buscar | . (actual) |
| `-t, --tipos` | Tipos de contacto a buscar | nombre, telefono, email, cargo |
| `-c, --company` | Filtrar por nombre de empresa | Ninguno |
| `-o, --output` | Archivo de salida JSON | Ninguno |

## Tipos de Búsqueda

- **nombre**: Busca nombres que coincidan con el término
- **telefono**: Busca archivos con números de teléfono
- **email**: Busca archivos con direcciones de email (@)
- **cargo**: Busca cargos ejecutivos (director, gerente, presidente, manager)
- **directores**: Busca personas directoras en archivos
- **gerentes**: Busca personas gerenciales
- **prensa**: Busca contactos de prensa y medios
- **tecnicos**: Busca técnicos e ingenieros

## Salida JSON
Los resultados se guardan en formato JSON con la estructura:
```json
{
  "termino_busqueda": "ejemplo",
  "directorio_busqueda": ".",
  "resultados_contacto": {
    "nombre": [...],
    "telefono": [...],
    "email": [...],
    "cargo": [...]
  },
  "resultados_referencia": {
    "directores": [...],
    "gerentes": [...],
    "contacto_prensa": [...],
    "tecnicos": [...]
  }
}
```

## Licence
Propiedad de Grupo Fuertes. Para uso interno y de socios.

<!-- PLATAFORMAS:INICIO -->
## Plataformas: Windows · Android (APK) · Termux y espejo GitHub <-> GitLab

| Plataforma | Versión en este repo | Uso |
|---|---|---|
| Linux | Programa principal del repo (`.java`) | Ejecuta el programa como indica el README principal |
| Windows | `windows/paginas-amarillas-grupofuer.cmd` / `windows/paginas-amarillas-grupofuer.ps1`, o el proyecto .NET: `.net/ContactSearchWindows/ContactSearchWindows.csproj` | `powershell -ExecutionPolicy Bypass -File windows\paginas-amarillas-grupofuer.ps1 --list` · `windows\paginas-amarillas-grupofuer.cmd` |
| Android (APK) | `android/paginas-amarillas-grupofuer.apk` (WebView + puente a Termux) | Instala el APK y pulsa «Ejecutar en Termux» (requiere Termux de F-Droid) |
| Termux | `termux/paginas-amarillas-grupofuer.sh` | `bash termux/paginas-amarillas-grupofuer.sh --install` · `bash termux/paginas-amarillas-grupofuer.sh --list` · `bash termux/paginas-amarillas-grupofuer.sh --run 1` |

- **Espejo bidireccional automático:** GitHub: https://github.com/BENDER35/paginas_amarillas_grupofuer · GitLab: https://gitlab.com/BENDER_5000/paginas_amarillas_grupofuer
- GitLab → GitHub: *push mirror* nativo de GitLab (Settings → Repository → Mirroring) + respaldo `mirror-pull-gitlab.yml`.
- GitHub → GitLab: workflow `mirror-to-gitlab.yml` + `scripts/mirror.sh --to gitlab` (sin `--force`; si diverge, avisa).
- Verificar sin escribir: `bash scripts/mirror.sh --to gitlab --verify` y `bash scripts/mirror.sh --to github --verify`.
- Detalle completo y comandos de compilación: [`PLATAFORMAS.md`](PLATAFORMAS.md).
<!-- PLATAFORMAS:FIN -->
