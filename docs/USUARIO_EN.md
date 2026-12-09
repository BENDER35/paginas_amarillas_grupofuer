# User Guide - Grupo Fuertes Contact Search (English)

## Introduction
This script searches for contact data and reference persons of "Grupo Fuertes" in file directories. Available for Windows (.NET), Linux (Java), and cross-platform (Python).

## Installation

### On Windows
1. Ensure .NET 8.0 SDK is installed
2. Clone the repository or download the files
3. Navigate to `.net/ContactSearchWindows`
4. Build: `dotnet build`

### On Linux
1. Ensure Java 21 JDK is installed
2. Clone the repository or download the files
3. Navigate to `.java/ContactSearchLinux`
4. Compile: `javac src/ContactSearch.java`

### Cross-platform
The Python version works on any system:
```bash
python3 src/contact_search.py
```

## Basic Usage

### Contact Search
```bash
# Basic search
python3 src/contact_search.py "company_name"

# With specified directory
python3 src/contact_search.py "company_name" -d /path/directory

# Specific types
python3 src/contact_search.py "company_name" -t name phone email
```

### Reference Person Search
```bash
# Search directors
python3 src/contact_search.py "company" -t directors

# Search managers with company filter
python3 src/contact_search.py "company" -c "CompanyName" -t managers

# Search press contact
python3 src/contact_search.py "company" -t press_contact
```

## Available Parameters

| Parameter | Description | Example |
|-----------|-------------|---------|
| `termino` | Required search term | "Grupo Fuertes" |
| `-d, --directory` | Directory to search | `-d /home/user/docs` |
| `-t, --types` | Contact types to search | `-t name email department` |
| `-c, --company` | Filter by company name | `-c "Grupo Fuertes"` |
| `-o, --output` | Save results to JSON file | `-o results.json` |

## Search Types Available

1. **name**: Searches for names matching the search term
2. **phone**: Searches files containing phone numbers
3. **email**: Searches files with email addresses (containing @)
4. **cargo**: Searches executive positions (director, manager, president, manager)
5. **directors**: Searches for people with director role
6. **managers**: Searches for managerial personnel
7. **press_contact**: Searches for press and media contacts
8. **technics**: Searches for technicians, engineers, or IT staff
9. **department**: Searches for departments or sections within organizations
10. **location**: Searches for geographical locations, addresses
11. **area**: Searches for areas, zones, or specific regions

## Practical Examples

### Example 1: Search all contacts of a company
```bash
python3 src/contact_search.py "Grupo Fuertes" -d . -t name phone email cargo
```

### Example 2: Search only directors and managers
```bash
python3 src/contact_search.py "Grupo Fuertes" -t directors managers
```

### Example 3: Save results to JSON
```bash
python3 src/contact_search.py "Grupo Fuertes" -o results.json
```

### Example 4: Search with combined filters
```bash
python3 src/contact_search.py "Juan" -d . -c "Grupo Fuertes" -t name email
```

## Interpreting Results

Results are displayed in structured format:

```
=== CONTACT DATA ===
[name] (3 results):
  - file1.txt: context of the match
  - file2.json: context of the match

=== REFERENCE PERSONS ===
[directors] (2 results):
  - company1: context
  - company2: context
```

Results include:
- Filename where the match was found
- Full file path
- Context (snippet of file around the found term)
```

## Troubleshooting

### No results found
- Verify the directory exists and is accessible
- Check that files have supported extensions (.json, .csv, .txt, .xml, .yaml, .yml)
- Ensure the search term is spelled correctly

### Permission errors
- Some files may not be readable due to system permissions
- The script will continue searching other files

### Performance on large directories
- Searching large directories may take a few seconds
- You can limit search types with the `-t` parameter to improve performance

## Support
For issues or questions, consult the full documentation or contact the development team.