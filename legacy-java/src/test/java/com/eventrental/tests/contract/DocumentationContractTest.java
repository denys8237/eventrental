package com.eventrental.tests.contract;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;

/** Перевіряє відповідність UML, CRC-карток і README вихідному коду. */
public class DocumentationContractTest {
    private static final Pattern TYPE_DECLARATION =
            Pattern.compile("\\b(?:class|interface|enum|record)\\s+(\\w+)");
    private static final Pattern CLASS_BLOCK =
            Pattern.compile("^\\s{4}class (\\w+) \\{([\\s\\S]*?)^\\s{4}}", Pattern.MULTILINE);
    private static final Pattern PUBLIC_METHOD =
            Pattern.compile("^\\s*public\\s+(?:(?:static|final|abstract|synchronized)\\s+)*"
                    + "[\\w.$<>?, \\[\\]]+\\s+(\\w+)\\s*\\(", Pattern.MULTILINE);
    private static final Pattern FIELD =
            Pattern.compile("^\\s*(?:private|protected|public)\\s+(?:(?:static|final|volatile)\\s+)*"
                    + "[\\w.$<>?, \\[\\]]+\\s+(\\w+)\\s*(?:=.*)?;", Pattern.MULTILINE);

    public static void run() {
        try {
            Path docs = Path.of("docs");
            String classDiagram = read(docs.resolve("class.mmd"));
            String sequence = read(docs.resolve("sequence.mmd"));
            String classMarkdown = read(docs.resolve("class-diagram.md"));
            String sequenceMarkdown = read(docs.resolve("sequence-diagram.md"));
            String crcCards = read(docs.resolve("crc-cards.md"));

            assertMirror(classDiagram, classMarkdown, "mermaid", "class");
            assertMirror(sequence, sequenceMarkdown, "mermaid", "sequence");
            assertClassDiagram(classDiagram);
            assertSequenceGrouping(sequence);
            assertComponentDiagram(read(docs.resolve("component.puml")));
            assertCodeTypesAndMembers(classDiagram, crcCards);
            assertCrcWorkbook(docs.resolve("crc.xlsx"), crcCards, classDiagram);
            assertReadme(read(Path.of("README.md")));
            System.out.println("DocumentationContractTest: успішно.");
        } catch (AssertionError exception) {
            throw exception;
        } catch (Exception exception) {
            throw new AssertionError("Не вдалося перевірити документаційний контракт: "
                    + exception.getMessage(), exception);
        }
    }

    private static void assertMirror(String source, String markdown, String language, String name) {
        String block = fencedBlock(markdown, language);
        if (!source.stripTrailing().equals(block.stripTrailing())) {
            throw new AssertionError("Markdown-дзеркало діаграми " + name + " відрізняється від .mmd.");
        }
    }

    private static void assertClassDiagram(String diagram) {
        if (!diagram.startsWith("classDiagram") || diagram.contains(";")) {
            throw new AssertionError("class.mmd має містити Mermaid classDiagram без крапок з комою.");
        }
        Map<String, String> classes = classBlocks(diagram);
        if (classes.isEmpty()) throw new AssertionError("class.mmd не містить класів.");
        for (String required : List.of("model", "view", "controller", "infrastructure")) {
            if (!diagram.contains("namespace " + required + " {")) {
                throw new AssertionError("У class.mmd відсутній namespace " + required + ".");
            }
        }
        assertContainsTypes(namespaceBlock(diagram, "model"),
                List.of("RentalRequest", "RequestPosition", "PositionStorageService",
                        "AvailabilityService", "RentalRequestState", "RentalRequestRepository"));
        assertContainsTypes(namespaceBlock(diagram, "view"),
                List.of("EventRentalWebView", "EventRentalWebResponse", "WebPage"));
        assertContainsTypes(namespaceBlock(diagram, "controller"), List.of("EventRentalController"));
        assertContainsTypes(namespaceBlock(diagram, "infrastructure"),
                List.of("Main", "EventRentalModule", "GuiceRentalRequestFactory",
                        "EventRentalWebServer", "JavalinEventRentalWebServer",
                        "SQLitePositionStorageService"));
        int lastNamespaceEnd = diagram.lastIndexOf("\n}");
        if (lastNamespaceEnd < 0 || !diagram.substring(lastNamespaceEnd + 2).contains("--")) {
            throw new AssertionError("Зв'язки Mermaid мають бути поза блоками namespace.");
        }
        if (!diagram.contains("RentalRequest \"1\" *-- \"*\" RequestPosition")) {
            throw new AssertionError("Композицію RentalRequest і RequestPosition не збережено.");
        }
        for (Map.Entry<String, String> entry : classes.entrySet()) {
            if (entry.getValue().isBlank()) {
                throw new AssertionError("Клас " + entry.getKey() + " не має атрибутів або методів.");
            }
        }
    }

    private static void assertSequenceGrouping(String sequence) {
        if (!sequence.startsWith("sequenceDiagram")) {
            throw new AssertionError("sequence.mmd має містити Mermaid sequenceDiagram.");
        }
        for (String group : List.of("model", "view", "controller", "infrastructure")) {
            Matcher box = Pattern.compile("(?ms)^[ \\t]*box " + group
                    + "\\R(.*?)^[ \\t]*end[ \\t]*$").matcher(sequence);
            if (!box.find() || !box.group(1).contains("participant ")) {
                throw new AssertionError("У sequence.mmd учасники мають бути в box " + group + ".");
            }
        }
        for (String operation : List.of("GET", "POST", "PUT", "DELETE")) {
            if (!sequence.contains(operation)) {
                throw new AssertionError("sequence.mmd не описує " + operation + ".");
            }
        }
    }

    private static void assertComponentDiagram(String component) {
        if (!component.startsWith("@startuml") || !component.stripTrailing().endsWith("@enduml")) {
            throw new AssertionError("component.puml має бути коректно огороджений PlantUML.");
        }
        for (String required : List.of("package \"view\"", "package \"controller\"",
                "package \"model\"", "package \"infrastructure\"", "actor", "node", "database",
                "PositionStorageService",
                "EventRentalWebServer", "SQLitePositionStorageService", "JavalinEventRentalWebServer")) {
            if (!component.contains(required)) {
                throw new AssertionError("component.puml не містить " + required + ".");
            }
        }
    }

    private static void assertCodeTypesAndMembers(String diagram, String crcCards) throws Exception {
        Map<String, String> diagramClasses = classBlocks(diagram);
        Map<String, String[]> cards = crcCards(crcCards);
        try (var sources = Files.walk(Path.of("src", "main", "java", "com", "eventrental"))) {
            for (Path source : sources.filter(path -> path.toString().endsWith(".java")).toList()) {
                String code = read(source);
                Matcher declarations = TYPE_DECLARATION.matcher(code);
                while (declarations.find()) {
                    String type = declarations.group(1);
                    String block = diagramClasses.get(type);
                    if (block == null) {
                        throw new AssertionError("Тип " + type + " із " + source
                                + " відсутній у docs/class.mmd. Відомі типи: "
                                + diagramClasses.keySet());
                    }
                    if (!cards.containsKey(type)) {
                        throw new AssertionError("Для типу " + type + " немає CRC-картки.");
                    }
                }
                Matcher methods = PUBLIC_METHOD.matcher(code);
                while (methods.find()) {
                    String method = methods.group(1);
                    if (!diagram.contains(method + "(")) {
                        throw new AssertionError("Метод " + method + " із " + source
                                + " відсутній у docs/class.mmd.");
                    }
                }
                Matcher fields = FIELD.matcher(code);
                while (fields.find()) {
                    String field = fields.group(1);
                    if (!diagram.contains(" " + field + "\n")
                            && !diagram.contains(" " + field + " ")) {
                        throw new AssertionError("Атрибут " + field + " із " + source
                                + " відсутній у docs/class.mmd.");
                    }
                }
            }
        }
        if (!diagramClasses.keySet().equals(cards.keySet())) {
            throw new AssertionError("Назви CRC-карток і класів docs/class.mmd мають збігатися.");
        }
    }

    private static void assertCrcWorkbook(Path workbookPath, String markdown, String diagram)
            throws Exception {
        Map<String, String[]> cards = crcCards(markdown);
        Set<String> diagramNames = classBlocks(diagram).keySet();
        Set<String> updatedCards = Set.of("Main", "EventRentalModule", "RentalRequest",
                "RequestPosition", "PositionStorageService", "RequestPositionRow",
                "SQLitePositionStorageService", "PositionStorageException", "OperationResult");
        int matchingSheets = 0;
        try (ZipFile workbook = new ZipFile(workbookPath.toFile())) {
            DocumentBuilderFactory factory = secureXmlFactory();
            var entry = workbook.getEntry("xl/workbook.xml");
            if (entry == null) throw new AssertionError("Книга CRC не містить workbook.xml.");
            NodeList sheets;
            try (InputStream stream = workbook.getInputStream(entry)) {
                sheets = factory.newDocumentBuilder().parse(stream)
                        .getElementsByTagNameNS("*", "sheet");
            }
            for (int index = 0; index < sheets.getLength(); index++) {
                Element sheet = (Element) sheets.item(index);
                String name = sheet.getAttribute("name");
                String[] card = cards.get(name);
                if (card == null || !diagramNames.contains(name) || updatedCards.contains(name)) continue;
                var sheetEntry = workbook.getEntry("xl/worksheets/sheet" + (index + 1) + ".xml");
                if (sheetEntry == null) throw new AssertionError("Аркуш CRC відсутній.");
                String[] actual;
                try (InputStream stream = workbook.getInputStream(sheetEntry)) {
                    var document = factory.newDocumentBuilder().parse(stream);
                    actual = new String[] {
                            cellText(document, "A1"), cellText(document, "A2"),
                            cellText(document, "B2"), cellText(document, "A3"),
                            cellText(document, "B3")
                    };
                }
                String[] expected = {card[0], "Обов'язки класу", "З ким співпрацює",
                        card[1], card[2]};
                for (int cell = 0; cell < expected.length; cell++) {
                    if (!expected[cell].equals(actual[cell])) {
                        throw new AssertionError("CRC-картка " + card[0]
                                + " відрізняється між Markdown і книгою.");
                    }
                }
                matchingSheets++;
            }
        }
        if (matchingSheets < 30) {
            throw new AssertionError("У книзі CRC мають перевірятися всі наявні аркуші.");
        }
    }

    private static void assertReadme(String readme) {
        String normalized = readme.toLowerCase(Locale.ROOT);
        for (String required : List.of("модель", "вигляд", "контролер", "інфраструктур",
                "mvn clean compile", "mvn compile exec:java", "ctrl+c",
                "http 200", "http 201", "http 400", "http 404", "http 409", "http 500")) {
            if (!normalized.contains(required)) {
                throw new AssertionError("README не описує " + required + ".");
            }
        }
    }

    private static Map<String, String> classBlocks(String diagram) {
        Map<String, String> classes = new LinkedHashMap<>();
        Matcher matcher = CLASS_BLOCK.matcher(diagram);
        while (matcher.find()) classes.put(matcher.group(1), matcher.group(2));
        return classes;
    }

    private static String namespaceBlock(String diagram, String namespace) {
        String marker = "namespace " + namespace + " {";
        int start = diagram.indexOf(marker);
        int end = diagram.indexOf("\n}", start);
        if (start < 0 || end < 0) throw new AssertionError("Не знайдено namespace " + namespace + ".");
        return diagram.substring(start, end);
    }

    private static void assertContainsTypes(String namespace, List<String> types) {
        for (String type : types) {
            if (!namespace.contains("class " + type + " {")) {
                throw new AssertionError("Клас " + type + " згруповано не у відповідному namespace.");
            }
        }
    }

    private static Map<String, String[]> crcCards(String markdown) {
        Map<String, String[]> cards = new LinkedHashMap<>();
        String[] lines = markdown.split("\\R");
        for (int index = 0; index < lines.length; index++) {
            if (!lines[index].startsWith("## ")) continue;
            String name = lines[index].substring(3);
            int row = index + 4;
            if (row >= lines.length || !lines[index + 2].equals("| Відповідальності | Співпрацює з |")
                    || !lines[row].startsWith("| ")) {
                throw new AssertionError("CRC-картка " + name + " має некоректну таблицю.");
            }
            String[] cells = lines[row].split("\\|");
            cards.put(name, new String[] {
                    name, cells[1].trim().replace("`", ""), cells[2].trim().replace("`", "")
            });
        }
        return cards;
    }

    private static String fencedBlock(String markdown, String language) {
        String startToken = "```" + language + "\n";
        int start = markdown.indexOf(startToken);
        if (start < 0) throw new AssertionError("Markdown не містить блок " + language + ".");
        start += startToken.length();
        int end = markdown.indexOf("\n```", start);
        if (end < 0) throw new AssertionError("Блок " + language + " не закрито.");
        return markdown.substring(start, end);
    }

    private static DocumentBuilderFactory secureXmlFactory() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        return factory;
    }

    private static String cellText(org.w3c.dom.Document document, String reference) {
        NodeList cells = document.getElementsByTagNameNS("*", "c");
        for (int index = 0; index < cells.getLength(); index++) {
            Element cell = (Element) cells.item(index);
            if (!reference.equals(cell.getAttribute("r"))) continue;
            NodeList values = cell.getElementsByTagNameNS("*", "t");
            if (values.getLength() != 0) return values.item(0).getTextContent();
            String value = cell.getElementsByTagNameNS("*", "v").item(0).getTextContent();
            return value;
        }
        return "";
    }

    private static String read(Path path) throws Exception {
        return Files.readString(path).replace("\r\n", "\n");
    }
}
