using System;
using System.Collections.Generic;
using System.Globalization;
using System.IO;
using System.Linq;

namespace ContactSearchWindows;

class Program
{
    static void Main(string[] args)
    {
        if (args.Length == 0)
        {
            Console.WriteLine("Uso: ContactSearchWindows <termino> [opciones]");
            Console.WriteLine();
            Console.WriteLine("Opciones:");
            Console.WriteLine("  -d|--directorio <path>   Directorio donde buscar (por defecto: actual)");
            Console.WriteLine("  -t|--tipos <tipos>       Tipos de contacto a buscar (nombre, telefono, email, cargo, directores, gerentes, prensa, tecnicos, departamento, ubicacion, area)");
            Console.WriteLine("  -c|--company <nombre>    Filtrar por nombre de empresa");
            Console.WriteLine("  -o|--output <archivo>    Archivo de salida JSON con los resultados");
            return;
        }

        string termino = args[0];
        string? directorio = ".";
        List<string>? tipos = new() { "nombre", "telefono", "email", "cargo", "departamento", "ubicacion", "area" };
        string? company = null;
        string? output = null;

        for (int i = 1; i < args.Length; i++)
        {
            if (args[i] == "-d" || args[i] == "--directorio")
            {
                directorio = args[++i];
            }
            else if (args[i] == "-t" || args[i] == "--tipos")
            {
                tipos = args[++i].Split(',').Select(t => t.Trim()).ToList();
            }
            else if (args[i] == "-c" || args[i] == "--company")
            {
                company = args[++i];
            }
            else if (args[i] == "-o" || args[i] == "--output")
            {
                output = args[++i];
            }
        }

        Console.WriteLine($"🔍 Buscando Contactos para: '{termino}'");
        Console.WriteLine($"   Directorio: {directorio}");
        Console.WriteLine($"   Tipos: {string.Join(", ", tipos)}");
        Console.WriteLine();

        var contactResults = SearchContacts(termino, directorio, tipos);
        var refResults = SearchReferencePersons(directorio, company);

        bool allHadResults = false;

        Console.WriteLine("=== DATOS DE CONTACTO ===");
        foreach (var ct in tipos)
        {
            if (contactResults.TryGetValue(ct, out var results) && results.Count > 0)
            {
                allHadResults = true;
                Console.WriteLine($"\n[{ct.ToUpper()}] ({results.Count} resultados):");
                for (int i = 0; i < Math.Min(results.Count, 10); i++)
                {
                    Console.WriteLine($"  - {results[i]["archivo"]}: {results[i]["contexto"]}");
                }
            }
        }

        Console.WriteLine("\n=== PERSONAS DE REFERENCIA ===");
        foreach (var category in new[] { "directores", "gerentes", "contacto_prensa", "tecnicos" })
        {
            if (refResults.TryGetValue(category, out var results) && results.Count > 0)
            {
                allHadResults = true;
                Console.WriteLine($"\n[{category.ToUpper()}] ({results.Count} resultados):");
                for (int i = 0; i < Math.Min(results.Count, 10); i++)
                {
                    string empresa = results[i].GetValueOrDefault("empresa")?.ToString() ?? "N/A";
                    Console.WriteLine($"  - {empresa}: {results[i]["contexto"]}");
                }
            }
        }

        if (!allHadResults)
        {
            Console.WriteLine("❌ No se encontraron resultados coincidentes.");
            Environment.Exit(1);
        }

        // Guardar en archivo si se especifica
        if (output != null)
        {
            var outputData = new
            {
                termino_busqueda = termino,
                directorio_busqueda = directorio,
                resultados_contacto = contactResults,
                resultados_referencia = refResults
            };

            string outputPath = output;
            File.WriteAllText(outputPath, JsonSerialize(outputData));
            Console.WriteLine($"\n💾 Resultados guardados en: {outputPath}");
        }
    }

    static Dictionary<string, List<Dictionary<string, object>>> SearchContacts(
        string searchTerm,
        string directory,
        List<string> contactTypes)
    {
        var results = new Dictionary<string, List<Dictionary<string, object>>>();
        foreach (var ct in contactTypes)
        {
            results[ct] = new List<Dictionary<string, object>>();
        }

        var extensions = new[] { ".json", ".csv", ".txt", ".xml", ".yaml", ".yml" };

        if (Directory.Exists(directory))
        {
            foreach (var file in Directory.GetFiles(directory, "*.*", SearchOption.AllDirectories)
                .Where(f => extensions.Any(ext => f.EndsWith(ext, StringComparison.OrdinalIgnoreCase))))
            {
                try
                {
                    string filename = Path.GetFileName(file);
                    if (filename.StartsWith(".")) continue;

                    string content = File.ReadAllText(file);
                    string contentLower = content.ToLower();
                    string searchLower = searchTerm.ToLower();

                    if (contentLower.Contains(searchLower))
                    {
                        foreach (var ct in contactTypes)
                        {
                            switch (ct)
                            {
                                case "nombre":
                                    if (HasNames(content, searchTerm))
                                        results[ct].Add(new Dictionary<string, object>
                                        {
                                            ["archivo"] = filename,
                                            ["ruta"] = file,
                                            ["contexto"] = ExtractContext(content, searchTerm)
                                        });
                                    break;
                                case "telefono":
                                    if (HasPhoneNumber(content))
                                        results[ct].Add(new Dictionary<string, object>
                                        {
                                            ["archivo"] = filename,
                                            ["ruta"] = file,
                                            ["contexto"] = ExtractContext(content, searchTerm)
                                        });
                                    break;
                                case "email":
                                    if (HasEmail(content))
                                        results[ct].Add(new Dictionary<string, object>
                                        {
                                            ["archivo"] = filename,
                                            ["ruta"] = file,
                                            ["contexto"] = ExtractContext(content, searchTerm)
                                        });
                                    break;
                                case "cargo":
                                    if (HasExecutiveTitle(content))
                                        results[ct].Add(new Dictionary<string, object>
                                        {
                                            ["archivo"] = filename,
                                            ["ruta"] = file,
                                            ["contexto"] = ExtractContext(content, searchTerm)
                                        });
                                    break;
                                case "departamento":
                                    if (contentLower.Contains("departamento") || contentLower.Contains("department"))
                                        results[ct].Add(new Dictionary<string, object>
                                        {
                                            ["archivo"] = filename,
                                            ["ruta"] = file,
                                            ["contexto"] = ExtractContext(content, searchTerm)
                                        });
                                    break;
                                case "ubicacion":
                                    if (contentLower.Contains("direccion") || contentLower.Contains("address") || contentLower.Contains("ubicacion") || contentLower.Contains("location"))
                                        results[ct].Add(new Dictionary<string, object>
                                        {
                                            ["archivo"] = filename,
                                            ["ruta"] = file,
                                            ["contexto"] = ExtractContext(content, searchTerm)
                                        });
                                    break;
                                case "area":
                                    if (contentLower.Contains("area") || contentLower.Contains("zone") || contentLower.Contains("region") || contentLower.Contains("zona"))
                                        results[ct].Add(new Dictionary<string, object>
                                        {
                                            ["archivo"] = filename,
                                            ["ruta"] = file,
                                            ["contexto"] = ExtractContext(content, searchTerm)
                                        });
                                    break;
                            }
                        }
                    }
                }
                catch (Exception) { }
            }
        }

        // Filtrar tipos vacíos
        var filtered = new Dictionary<string, List<Dictionary<string, object>>>();
        foreach (var kvp in results)
        {
            if (kvp.Value.Count > 0)
                filtered[kvp.Key] = kvp.Value;
        }
        return filtered;
    }

    static Dictionary<string, List<Dictionary<string, object>>> SearchReferencePersons(
        string directory,
        string? company)
    {
        var results = new Dictionary<string, List<Dictionary<string, object>>>
        {
            ["directores"] = new(),
            ["gerentes"] = new(),
            ["contacto_prensa"] = new(),
            ["tecnicos"] = new()
        };

        var extensions = new[] { ".json", ".csv", ".txt", ".xml" };

        if (Directory.Exists(directory))
        {
            foreach (var file in Directory.GetFiles(directory, "*.*", SearchOption.AllDirectories)
                .Where(f => extensions.Any(ext => f.EndsWith(ext, StringComparison.OrdinalIgnoreCase))))
            {
                try
                {
                    string filename = Path.GetFileName(file);
                    if (filename.StartsWith(".")) continue;

                    string content = File.ReadAllText(file);
                    string contentLower = content.ToLower();

                    // Buscar directores/gerentes
                    if (contentLower.Contains("director") || contentLower.Contains("consejo"))
                    {
                        if (contentLower.Contains("gerente") || contentLower.Contains("manager"))
                        {
                            results["gerentes"].Add(new Dictionary<string, object>
                            {
                                ["archivo"] = filename,
                                ["ruta"] = file,
                                ["empresa"] = ExtractCompany(content, company),
                                ["contexto"] = ExtractContext(content, "gerente")
                            });
                        }
                        else
                        {
                            results["directores"].Add(new Dictionary<string, object>
                            {
                                ["archivo"] = filename,
                                ["ruta"] = file,
                                ["empresa"] = ExtractCompany(content, company),
                                ["contexto"] = ExtractContext(content, "director")
                            });
                        }
                    }

                    // Buscar contacto de prensa
                    if (contentLower.Contains("prensa") || contentLower.Contains("comunicado"))
                    {
                        results["contacto_prensa"].Add(new Dictionary<string, object>
                        {
                            ["archivo"] = filename,
                            ["ruta"] = file,
                            ["empresa"] = ExtractCompany(content, company),
                            ["contexto"] = ExtractContext(content, "prensa")
                        });
                    }

                    // Buscar técnicos
                    if (contentLower.Contains("técnico") || contentLower.Contains("technical") ||
                        contentLower.Contains("ingeniero") || contentLower.Contains("IT"))
                    {
                        results["tecnicos"].Add(new Dictionary<string, object>
                        {
                            ["archivo"] = filename,
                            ["ruta"] = file,
                            ["empresa"] = ExtractCompany(content, company),
                            ["contexto"] = ExtractContext(content, "técnico")
                        });
                    }
                }
                catch (Exception) { }
            }
        }

        // Filtrar listas vacías
        var filtered = new Dictionary<string, List<Dictionary<string, object>>>();
        foreach (var kvp in results)
        {
            if (kvp.Value.Count > 0)
                filtered[kvp.Key] = kvp.Value;
        }
        return filtered;
    }

    static string ExtractCompany(string content, string? specifiedCompany)
    {
        if (!string.IsNullOrEmpty(specifiedCompany))
            return specifiedCompany;

        var lines = content.Split('\n');
        foreach (var line in lines)
        {
            string trimmed = line.Trim().ToLower();
            if (trimmed.StartsWith("empresa:") || trimmed.StartsWith("compañía:") ||
                trimmed.StartsWith("company:") || trimmed.StartsWith("s.l.") || trimmed.StartsWith("s.a."))
            {
                foreach (var prefix in new[] { "empresa:", "compañía:", "company:", "s.l.", "s.a." })
                {
                    trimmed = trimmed.Replace(prefix, "").Trim();
                }
                return CultureInfo.CurrentCulture.TextInfo.ToTitleCase(trimmed);
            }
        }
        return "Empresa no identificada";
    }

    static bool HasNames(string content, string searchTerm)
    {
        var words = content.Split(new[] { ' ', '\n', '\r', '.', ',', ';', ':', '-' },
            StringSplitOptions.RemoveEmptyEntries);
        return words.Any(w => w.Equals(searchTerm, StringComparison.OrdinalIgnoreCase));
    }

    static bool HasPhoneNumber(string content)
    {
        var digits = content.Where(char.IsDigit).ToList();
        return digits.Count > 5;
    }

    static bool HasEmail(string content)
    {
        return content.Contains("@");
    }

    static bool HasExecutiveTitle(string content)
    {
        var lower = content.ToLower();
        return new[] { "director", "gerente", "presidente", "manager" }.Any(lower.Contains);
    }

    static string ExtractContext(string content, string term, int size = 100)
    {
        string termLower = term.ToLower();
        string contentLower = content.ToLower();
        int idx = contentLower.IndexOf(termLower);

        if (idx == -1) return "";

        int start = Math.Max(0, idx - size / 2);
        int end = Math.Min(content.Length, idx + size / 2);

        // Ajustar para no cortar en medio de palabra
        if (start > 0)
        {
            while (start > 0 && !" .,;:-".Contains(content[start - 1]))
                start--;
        }
        if (end < content.Length)
        {
            while (end < content.Length && !" .,;:-".Contains(content[end]))
                end++;
        }

        return content[start..end];
    }

    static string JsonSerialize(object obj)
    {
        return System.Text.Json.JsonSerializer.Serialize(obj, new System.Text.Json.JsonSerializerOptions { WriteIndented = true });
    }
}