# GABAISKETAK - Grupo Fuertes Contact Search (Euskera)

## Mainean
Script hori "Grupo Fuertes" kontaktak eta referentzaileak datoteileen biddingoan aldatu nahi dizkitzen du. Windows (.NET), Linux (Java) eta hitz-gabean (Python)an didan.

## Instalazio

### Windowsan
1. Iragaztu .NET 8.0 SDK-a
2. Repositori o fileak altuatu edo sartu
3. `.net/ContactSearchWindows` katalogoan joan
4. Builda egin: `dotnet build`

### Linuxan
1. Java 21 JDK-a Iragaztu
2. Repositori o fileak altuatu edo sartu
3. `.java/ContactSearchLinux` katalogoan joan
4. Kompilatu: `javac src/ContactSearch.java`

### Hitz-gabean
Python version betetzen da hitz-gabean baztertu:
```bash
python3 src/contact_search.py
```

## Gametzea Osokoa

### Kontaktak Bilatzeko
```bash
# Bilbearako galdera
python3 src/contact_search.py "izena_empresa"

# Iragentzia begun den direktorioa
python3 src/contact_search.py "izena_empresa" -d /path/directorio

# Desberbideak aukeratzea
python3 src/contact_search.py "izena_empresa" -t izena telefonia emaitza
```

### Referentzaileak Bilatzeko
```bash
# Diretoreak bilatzeko
python3 src/contact_search.py "empresa" -t direktoreak

# Gestionari konexoa - entreprise filtroa
python3 src/contact_search.py "empresa" -c "Izena_empresa" -t gerentak

# Prenta kontaktua bilatzeko
python3 src/contact_search.py "empresa" -t prenta_kontaktua
```

## Xehetar Hasieran Mugak

| Mugatua | Deskripsioa | Adibidea |
|---------|-------------|----------|
| `termino` | Bilbearen egilea aldakarira | "Grupo Fuertes" |
| `-d, --directorio` | Bilguerat quicktxertatzeko | `-d /home/user/docs` |
| `-t, --tipos` | Kontakt txertaketarik ezarpenak | `-t izena emaitza` |
| `-c, --company` | Empresa izenarekin beteoz gain | `-c "Grupo Fuertes"` |
| `-o, --output` | JSON fitxategian emaitza gordetzeko | `-o emaitza.json` |

## Bilbearen Txertaketak Didazkiekin

1. **izena**: Bilbearen termenik eskaniz dudanten izena bilatzen du
2. **telefonia**: Telefon zenbaki duten datoteak bilatzen du
3. **email**: Email direccióneak (@ karakterea duenak) bilatzen du
4. **cargo**: Cargos ejecutiveak (direktoreak, gerentak, prezidentak, manager)
5. **directoreak**: Direztoreen rol haukan bilatzen du
6. **gerentak**: Gestionarien araberakoak bilatzen du
7. **prenta_kontaktua**: Prenta eta menzogileen kontaktuak bilatzen du
8. **tecnikoak**: Teknikotxak, ingenieriak edo IT personnelak bilatzen du
9. **departamento**: Departamentok edo sezioak organisatuen txertatzea
10. **ubicacion**: Helbidea, helbidea geograﬁgoki edo helbidea txertatea
11. **area**: Area, zonia edo zOnal espesifikoak txertatea

## Adibideak Practikak

### Adibide 1: Empresa guztiren kontaktak bilatzeko
```bash
python3 src/contact_search.py "Grupo Fuertes" -d . -t izena telefonia email departamento
```

### Adibide 2: Barkatu diretoreak eta gerentak bilatzeko
```bash
python3 src/contact_search.py "Grupo Fuertes" -t direktoreak gerentak departamento
```

### Adibide 3: Emaitzak JSON fitxategian gordetzeko
```bash
python3 src/contact_search.py "Grupo Fuertes" -o resultados.json
```

### Adibide 4: Konplexa filtroen inguruan bilatzeko
```bash
python3 src/contact_search.py "Juan" -d . -c "Grupo Fuertes" -t izena emaitza
```

## Emaitzien Interpretazioa

Emaitzak structuraturako gezeigtzazu:

```
=== KONTAKT DATA ===
[izena] (3 results):
  - file1.txt: konplexa bilaketa anitz
  - file2.json: konplexa bilaketa anitz

=== REFERENTZA PERSONAK ===
[direktoreak] (2 results):
  - empresa1: konplexa
  - empresa2: konplexa
```

Emaitzen includes:
- Datotea adibete coincidencia aurkitu batean
- Datotea kompletua routea
- Konplexa (datotearen ondoren termino aurkituenean)
```

## Trobleak Ezeinkatu

### Emaitzaak aurkitu ez dute
- Iragazten dizkiteke directorioak existence eta erabilizugabea
- Datoteak supported extensions (.json, .csv, .txt, .xml, .yaml, .yml) dutenik ez du
- Bilbearen termena koregatik sartu elkarrizketa

### Mugimenduren erroreak
- Datoteak systemaren permisioak behera izan daitezke
- Script hori essaysaltuko badu beste datoteak searching

### Ondorioak handiagoan direktorioetan
- Handiagoan datoteen batean bilbetzar eta geroak
- `-t` mugatuta bat aukera bilatzen performance handiagoa da

## Sustitua
Sakiltasun edo askoketarako, oso dokumentazioa ikusi edo eginik eta erabaki.