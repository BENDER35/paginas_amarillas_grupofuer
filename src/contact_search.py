#!/usr/bin/env python3
"""
Script de búsqueda de datos de contacto y personas de referencia de Grupo Fuertes.
Busca información de contacto y personas de referencia en directorios públicos.
"""

import argparse
import json
import os
import sys
from typing import Dict, List, Optional


def search_contacts(
    search_term: str,
    directory: str = ".",
    contact_types: Optional[List[str]] = None,
) -> Dict[str, List[Dict]]:
    """
    Busca datos de contacto que coincidan con el término en el directorio especificado.

    Args:
        search_term: Término a buscar (nombre, cargo, empresa, etc.)
        directorio: Directorio donde buscar (por defecto: actual)
        contact_types: Tipos de contacto a buscar (nombre, telefono, email, cargo)

    Returns:
        Diccionario con los resultados categorizados por tipo de contacto
    """
    if contact_types is None:
        contact_types = ["nombre", "telefono", "email", "cargo", "departamento", "ubicacion", "area"]

    results = {ct: [] for ct in contact_types}

    # Extensiones de archivo comunes que podrían contener datos de contacto
    extensions = [".json", ".csv", ".txt", ".xml", ".yaml", ".yml"]

    for root, dirs, files in os.walk(directory):
        for filename in files:
            filepath = os.path.join(root, filename)

            # Saltar archivos ocultos o del sistema
            if filename.startswith("."):
                continue

            # Verificar extensión
            if any(filename.endswith(ext) for ext in extensions):
                try:
                    with open(filepath, "r", encoding="utf-8", errors="replace") as f:
                        content = f.read()

                    # Buscar el término en el contenido
                    term_lower = search_term.lower()
                    content_lower = content.lower()

                    if term_lower in content_lower:
                        # Determinar tipo de contacto basándose en patrones
                        for ct in contact_types:
                            if ct == "nombre" and any(
                                word.startswith(search_term[:2]) or search_term in word
                                for word in content.split()
                            ):
                                results["nombre"].append(
                                    {
                                        "archivo": filename,
                                        "ruta": filepath,
                                        "contexto": extract_context(content, search_term),
                                    }
                                )
                            elif ct == "telefono" and (
                                any(
                                    c.isdigit() for c in content
                                ) and len([c for c in content if c.isdigit()]) > 5
                            ):
                                results["telefono"].append(
                                    {
                                        "archivo": filename,
                                        "ruta": filepath,
                                        "contexto": extract_context(content, search_term),
                                    }
                                )
                            elif ct == "email" and "@" in content:
                                results["email"].append(
                                    {
                                        "archivo": filename,
                                        "ruta": filepath,
                                        "contexto": extract_context(content, search_term),
                                    }
                                )
                            elif ct == "cargo" and any(
                                word in content_lower for word in ["director", "gerente", "presidente", "manager", "director"]
                            ):
                                results["cargo"].append(
                                    {
                                        "archivo": filename,
                                        "ruta": filepath,
                                        "ruta": filepath,
                                        "contexto": extract_context(content, search_term),
                                    }
                                )
                            elif ct == "departamento" and any(
                                word in content_lower for word in ["departamento", "department", "sec", "area"]
                            ):
                                results["departamento"].append(
                                    {
                                        "archivo": filename,
                                        "ruta": filepath,
                                        "contexto": extract_context(content, search_term),
                                    }
                                )
                            elif ct == "ubicacion" and any(
                                word in content_lower for word in ["dirección", "address", "ubicacion", "location"]
                            ):
                                results["ubicacion"].append(
                                    {
                                        "archivo": filename,
                                        "ruta": filepath,
                                        "contexto": extract_context(content, search_term),
                                    }
                                )
                            elif ct == "area" and any(
                                word in content_lower for word in ["area", "zone", "region", "zona"]
                            ):
                                results["area"].append(
                                    {
                                        "archivo": filename,
                                        "ruta": filepath,
                                        "contexto": extract_context(content, search_term),
                                    }
                                )
                except (UnicodeDecodeError, PermissionError, OSError):
                    continue

    # Filtrar listas vacías
    results = {k: v for k, v in results.items() if v}

    return results


def extract_context(content: str, term: str, size: int = 100) -> str:
    """Extrae contexto alrededor de la primera aparición del término."""
    term_lower = term.lower()
    content_lower = content.lower()
    idx = content_lower.find(term_lower)

    if idx == -1:
        return ""

    start = max(0, idx - size // 2)
    end = min(len(content), idx + size // 2)

    # Ajustar para no cortar en medio de palabra
    if start > 0:
        while start > 0 and content[start - 1] not in " .,;:-":
            start -= 1

    if end < len(content):
        while end < len(content) and content[end] not in " .,;:-":
            end += 1

    return content[start:end]


def search_reference_persons(
    directory: str = "",
    company: Optional[str] = None,
) -> Dict[str, List[Dict]]:
    """
    Busca personas de referencia (directores, gerentes, personas clave) de empresas.

    Args:
        directorio: Directorio donde buscar
        company: Nombre de la empresa filtrar (opcional)

    Returns:
        Diccionario con personas de referencia encontradas
    """
    results = {
        "directores": [],
        "gerentes": [],
        "contacto_prensa": [],
        "tecnicos": [],
    }

    extensions = [".json", ".csv", ".txt", ".xml"]

    for root, dirs, files in os.walk(directory):
        for filename in files:
            filepath = os.path.join(root, filename)

            if filename.startswith("."):
                continue

            if any(filename.endswith(ext) for ext in extensions):
                try:
                    with open(filepath, "r", encoding="utf-8", errors="replace") as f:
                        content = f.read()
                    content_lower = content.lower()

                    # Buscar indicadores de personas de referencia
                    if any(
                        word in content_lower
                        for word in ["director", "directiva", "consejo"]
                    ):
                        # Determinar tipo
                        if "gerente" in content_lower or "manager" in content_lower:
                            results["gerentes"].append(
                                {
                                    "archivo": filename,
                                    "ruta": filepath,
                                    "empresa": extract_company(
                                        content, company
                                    ),
                                    "contexto": extract_context(content, "gerente"),
                                }
                            )
                        else:
                            results["directores"].append(
                                {
                                    "archivo": filename,
                                    "ruta": filepath,
                                    "empresa": extract_company(
                                        content, company
                                    ),
                                    "contexto": extract_context(content, "director"),
                                }
                            )

                    # Buscar contactos de prensa
                    if any(
                        word in content_lower
                        for word in ["prensa", "comunicado", "medios"]
                    ):
                        results["contacto_prensa"].append(
                            {
                                "archivo": filename,
                                "ruta": filepath,
                                "empresa": extract_company(
                                    content, company
                                ),
                                "contexto": extract_context(content, "prensa"),
                            }
                        )

                    # Buscar técnicos
                    if any(
                        word in content_lower
                        for word in ["técnico", "technical", "ingeniero", "IT"]
                    ):
                        results["tecnicos"].append(
                            {
                                "archivo": filename,
                                "ruta": filepath,
                                "empresa": extract_company(
                                    content, company
                                ),
                                "contexto": extract_context(content, "técnico"),
                            }
                        )
                except (UnicodeDecodeError, PermissionError, OSError):
                    continue

    # Filtrar listas vacías
    results = {k: v for k, v in results.items() if v}

    return results


def extract_company(content: str, specified_company: Optional[str] = None) -> str:
    """Extrae el nombre de la empresa del contenido o usa el especificado."""
    if specified_company:
        return specified_company

    # Buscar patrones comunes de nombres de empresa
    lines = content.split("\n")
    for line in lines:
        line = line.strip()
        # Patrones como "Empresa:", "Compañía:", etc.
        if any(
            prefix in line.lower() for prefix in ["empresa:", "compañía:", "company:", "s.l.", "s.a."]
        ):
            # Limpiar el nombre
            for prefix in ["empresa:", "compañía:", "company:", "s.l.", "s.a."]:
                line = line.lower().replace(prefix, "").strip()
            return line.title() if line else "Empresa no identificada"

    return "Empresa no identificada"



# --- Opción SOS (añadida; implementación común en sos_email.py de la raíz del paquete) ---
def _sos_import():
    import os as _os, sys as _sys
    _here = _os.path.dirname(_os.path.abspath(__file__))
    _cands = [_here,
              _os.path.dirname(_here),
              _os.path.dirname(_os.path.dirname(_here)),
              _os.path.dirname(_os.path.dirname(_os.path.dirname(_here)))]
    for _up in _cands:
        if _os.path.isfile(_os.path.join(_up, "sos_email.py")):
            if _up not in _sys.path:
                _sys.path.insert(0, _up)
            import sos_email as _m
            return _m
    raise SystemExit("No se encontro sos_email.py en la raiz del paquete paginas_amarillas_*; "
                     "ejecuta: python3 sos_email.py --sos")

def _sos_register(parser):
    _sos_import().add_sos_args(parser)

def _sos_run(args):
    return _sos_import().run_sos_cli(args)
# --- fin opción SOS ---


def main():
    parser = argparse.ArgumentParser(
        description="Buscar datos de contacto y personas de referencia de Grupo Fuertes"
    )
    parser.add_argument(
        "termino", nargs="?", default="", help="Término de búsqueda (nombre, empresa, cargo)"
    )
    parser.add_argument(
        "-d",
        "--directorio",
        default=".",
        help="Directorio donde buscar (por defecto: actual)",
    )
    parser.add_argument(
        "-t",
        "--tipos",
        nargs="+",
        choices=["nombre", "telefono", "email", "cargo", "directores", "gerentes", "prensa", "tecnicos", "departamento", "ubicacion", "area"],
        default=["nombre", "telefono", "email", "cargo"],
        help="Tipos de contacto a buscar",
    )
    parser.add_argument(
        "-c",
        "--company",
        help="Filtrar por nombre de empresa",
    )
    parser.add_argument(
        "-o",
        "--output",
        help="Archivo de salida JSON con los resultados",
    )

    _sos_register(parser)
    args = parser.parse_args()
    if getattr(args, "sos", False) or getattr(args, "list_accounts", False):
        raise SystemExit(_sos_run(args))

    if not args.termino:
        parser.print_help()
        return

    print(f"🔍 Buscando Contactos para: '{args.termino}'")
    print(f"   Directorio: {args.directorio}")
    print(f"   Tipos: {', '.join(args.tipos)}")
    print()

    # Buscar contactos regulares
    contact_results = search_contacts(
        search_term=args.termino,
        directory=args.directorio,
        contact_types=args.tipos,
    )

    # Buscar personas de referencia
    ref_results = search_reference_persons(
        directory=args.directorio,
        company=args.company,
    )

    # Mostrar resultados
    all_had_results = False

    print("=== DATOS DE CONTACTO ===")
    for ct in args.tipos:
        if ct in contact_results and contact_results[ct]:
            all_had_results = True
            print(f"\n[{ct.upper()}] ({len(contact_results[ct])} resultados):")
            for r in contact_results[ct][:10]:  # Mostrar máximo 10 por tipo
                print(f"  - {r['archivo']}: {r['contexto']}")

    print("\n=== PERSONAS DE REFERENCIA ===")
    for category in ["directores", "gerentes", "contacto_prensa", "tecnicos"]:
        if category in ref_results and ref_results[category]:
            all_had_results = True
            print(f"\n[{category.upper()}] ({len(ref_results[category])} resultados):")
            for r in ref_results[category][:10]:
                empresa = r.get("empresa", "N/A")
                print(f"  - {empresa}: {r['contexto']}")

    if not all_had_results:
        print("❌ No se encontraron resultados coincidentes.")
        sys.exit(1)

    # Guardar en archivo si se especifica
    if args.output:
        output_data = {
            "termino_busqueda": args.termino,
            "directorio_busqueda": args.directorio,
            "resultados_contacto": contact_results,
            "resultados_referencia": ref_results,
        }
        with open(args.output, "w", encoding="utf-8") as f:
            json.dump(output_data, f, indent=2, ensure_ascii=False)
        print(f"\n💾 Resultados guardados en: {args.output}")


if __name__ == "__main__":
    main()