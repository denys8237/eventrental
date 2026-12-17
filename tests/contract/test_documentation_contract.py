"""Порт DocumentationContractTest: UML, CRC-картки й README відповідають Python-коду."""
from __future__ import annotations

import ast
import re
import zipfile
from pathlib import Path
from xml.etree import ElementTree

import pytest

ROOT = Path(__file__).resolve().parents[2]
DOCS = ROOT / "docs"
SOURCE = ROOT / "src" / "eventrental"
CLASS_BLOCK = re.compile(r"^ {4}class (\w+) \{\n(.*?)^ {4}\}", re.M | re.S)
CARD = re.compile(r"^## (\S+)\n\n\| Відповідальності \| Співпрацює з \|\n\|---\|---\|\n\| (.*) \| (.*) \|$", re.M)
# Картки, змінені під час перенесення (Python-засоби замість Java-засобів); у crc.xlsx вони лишаються Java-версії.
MIGRATED_CARDS = {"main", "EventRentalModule", "ModuleRentalRequestFactory", "SQLitePositionStorageService",
                  "EventRentalWebServer", "FastAPIEventRentalWebServer", "FastAPI", "Server", "Connection",
                  "EventRentalWebResponse", "RentalRequestFactory", "RentalRequest", "RequestPosition",
                  "PositionStorageService", "RequestPositionRow", "PositionStorageException", "OperationResult"}


def read(path: Path) -> str:
    return path.read_text(encoding="utf-8")


def fenced(markdown: str, language: str) -> str:
    return markdown.split(f"```{language}\n", 1)[1].split("\n```", 1)[0]


def class_blocks(diagram: str) -> dict[str, str]:
    return {m.group(1): m.group(2) for m in CLASS_BLOCK.finditer(diagram)}


def namespace(diagram: str, name: str) -> str:
    start = diagram.index(f"namespace {name} {{")
    return diagram[start:diagram.index("\n}", start)]


def cards() -> dict[str, tuple[str, str]]:
    return {m.group(1): (m.group(2).replace("`", ""), m.group(3).replace("`", ""))
            for m in CARD.finditer(read(DOCS / "crc-cards.md"))}


def code_classes() -> dict[str, ast.ClassDef]:
    found = {}
    for path in SOURCE.rglob("*.py"):
        for node in ast.walk(ast.parse(read(path))):
            if isinstance(node, ast.ClassDef):
                found[node.name] = node
    return found


@pytest.mark.parametrize("source,mirror,language", [
    ("class.mmd", "class-diagram.md", "mermaid"),
    ("sequence.mmd", "sequence-diagram.md", "mermaid"),
    ("state.mmd", "state-diagram.md", "mermaid"),
])
def test_markdown_mirrors(source, mirror, language):
    assert read(DOCS / source).rstrip() == fenced(read(DOCS / mirror), language).rstrip()


def test_class_diagram_namespaces_and_relations():
    diagram = read(DOCS / "class.mmd")
    assert diagram.startswith("classDiagram") and ";" not in diagram
    required = {
        "model": ["RentalRequest", "RequestPosition", "PositionStorageService", "AvailabilityService",
                  "RentalRequestState", "RentalRequestRepository"],
        "view": ["EventRentalWebView", "EventRentalWebResponse", "WebPage"],
        "controller": ["EventRentalController"],
        "infrastructure": ["main", "EventRentalModule", "ModuleRentalRequestFactory", "EventRentalWebServer",
                           "FastAPIEventRentalWebServer", "SQLitePositionStorageService"],
    }
    for name, types in required.items():
        block = namespace(diagram, name)
        for type_name in types:
            assert f"class {type_name} {{" in block, (name, type_name)
    assert "--" in diagram[diagram.rindex("\n}") + 2:]
    assert 'RentalRequest "1" *-- "*" RequestPosition' in diagram
    for name, body in class_blocks(diagram).items():
        assert body.strip(), f"Клас {name} не має атрибутів або методів."


def test_every_code_class_and_public_method_is_documented():
    diagram = read(DOCS / "class.mmd")
    blocks = class_blocks(diagram)
    for name, node in code_classes().items():
        assert name in blocks, f"Клас {name} відсутній у docs/class.mmd"
        for item in node.body:
            if isinstance(item, ast.FunctionDef) and not item.name.startswith("_"):
                assert f" {item.name}(" in blocks[name], f"Метод {name}.{item.name} відсутній у class.mmd"
    assert "class main {" in diagram


def test_crc_cards_match_class_diagram():
    names = set(class_blocks(read(DOCS / "class.mmd")))
    assert set(cards()) == names
    table = read(DOCS / "crc.md")
    assert "| Клас | Обов'язки | Співвиконавці |" in table
    for name in names:
        assert f"| `{name}` |" in table, name


def test_crc_workbook_unchanged_cards_match():
    namespaces = {"m": "http://schemas.openxmlformats.org/spreadsheetml/2006/main",
                  "r": "http://schemas.openxmlformats.org/officeDocument/2006/relationships"}
    markdown = cards()
    checked = 0
    with zipfile.ZipFile(DOCS / "crc.xlsx") as workbook:
        shared = []
        if "xl/sharedStrings.xml" in workbook.namelist():
            root = ElementTree.fromstring(workbook.read("xl/sharedStrings.xml"))
            shared = ["".join(t.text or "" for t in si.iter(f"{{{namespaces['m']}}}t"))
                      for si in root.findall("m:si", namespaces)]
        sheets = ElementTree.fromstring(workbook.read("xl/workbook.xml")).find("m:sheets", namespaces)
        for index, sheet in enumerate(sheets, start=1):
            name = sheet.get("name")
            if name not in markdown or name in MIGRATED_CARDS:
                continue
            cells = {}
            data = ElementTree.fromstring(workbook.read(f"xl/worksheets/sheet{index}.xml"))
            for cell in data.iter(f"{{{namespaces['m']}}}c"):
                value = cell.find("m:v", namespaces)
                inline = cell.find("m:is", namespaces)
                if cell.get("t") == "s" and value is not None:
                    cells[cell.get("r")] = shared[int(value.text)]
                elif inline is not None:
                    cells[cell.get("r")] = "".join(t.text or "" for t in inline.iter(f"{{{namespaces['m']}}}t"))
                elif value is not None:
                    cells[cell.get("r")] = value.text
            assert [cells.get(r) for r in ("A1", "A2", "B2", "A3", "B3")] == [
                name, "Обов'язки класу", "З ким співпрацює", *markdown[name]], name
            checked += 1
    assert checked >= 30


def test_sequence_grouping():
    sequence = read(DOCS / "sequence.mmd")
    assert sequence.startswith("sequenceDiagram")
    for group in ("model", "view", "controller", "infrastructure"):
        box = re.search(rf"(?ms)^[ \t]*box {group}\n(.*?)^[ \t]*end[ \t]*$", sequence)
        assert box and "participant " in box.group(1), group
    for operation in ("GET", "POST", "PUT", "DELETE"):
        assert operation in sequence


def test_component_diagram():
    component = read(DOCS / "component.puml")
    assert component.startswith("@startuml") and component.rstrip().endswith("@enduml")
    for required in ('package "view"', 'package "controller"', 'package "model"', 'package "infrastructure"',
                     "actor", "node", "database", "PositionStorageService", "EventRentalWebServer",
                     "SQLitePositionStorageService", "FastAPIEventRentalWebServer"):
        assert required in component, required


def test_readme():
    readme = read(ROOT / "README.md").lower()
    for required in ("модель", "вигляд", "контролер", "інфраструктур", "uv sync", "uv run eventrental",
                     "uv run pytest", "ctrl+c", "http 200", "http 201", "http 400", "http 404",
                     "http 409", "http 500"):
        assert required in readme, required
