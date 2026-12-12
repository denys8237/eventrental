package com.eventrental.tests;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;

/** Перевіряє узгодженість вихідних UML, Markdown, CRC-карток і Java API. */
public class DocumentationContractTest {
    private static final Pattern TYPE_DECLARATION =
            Pattern.compile("\\b(?:class|interface|enum|record)\\s+(\\w+)");
    private static final Pattern DIAGRAM_CLASS =
            Pattern.compile("^    class (\\w+) \\{", Pattern.MULTILINE);
    private static final Pattern PUBLIC_METHOD =
            Pattern.compile("^\\s*public\\s+(?:(?:static|final|abstract|synchronized)\\s+)*"
                    + "[\\w.$<>?, \\[\\]]+\\s+(\\w+)\\s*\\(", Pattern.MULTILINE);

    public static void run() {
        try {
            Path docs = Path.of("docs");
            String classDiagram = read(docs.resolve("class.mmd"));
            String sequence = read(docs.resolve("sequence.mmd"));
            String state = read(docs.resolve("state.mmd"));
            String useCase = read(docs.resolve("usecase.puml"));
            String crcCards = read(docs.resolve("crc-cards.md"));
            String readme = read(Path.of("README.md"));
            String specification = read(Path.of("specs", "002-event-rental-prototype", "spec.md"));

            assertMermaidMirror(classDiagram, read(docs.resolve("class-diagram.md")), "class diagram");
            assertClassesHaveMembers(classDiagram);
            assertMermaidMirror(sequence, read(docs.resolve("sequence-diagram.md")), "sequence diagram");
            assertMermaidMirror(state, read(docs.resolve("state-diagram.md")), "state diagram");
            assertPlantUmlMirror(useCase, read(docs.resolve("use-case-diagram.md")));
            assertTypesAndMethods(classDiagram, crcCards);
            assertGuiceAndMavenDocumentation(classDiagram, sequence, readme);
            assertUseCaseApiNames(useCase);
            assertSpecificationTraceability(specification);
            assertWorkbookMatchesMarkdown(docs.resolve("crc.xlsx"), crcCards, classDiagram);
            if (!state.contains("INSTALLATION_IN_PROGRESS --> AWAITING_INSPECTION: Installer.startDismantling")) {
                throw new AssertionError("До AWAITING_INSPECTION має вести демонтаж.");
            }
            if (state.contains("INSTALLATION_IN_PROGRESS --> AWAITING_INSPECTION: завершено монтаж")) {
                throw new AssertionError("Завершення монтажу не переводить заявку в AWAITING_INSPECTION.");
            }
            System.out.println("DocumentationContractTest: успішно.");
        } catch (AssertionError e) {
            throw e;
        } catch (Exception e) {
            throw new AssertionError("Не вдалося перевірити документаційний контракт: " + e.getMessage(), e);
        }
    }

    private static void assertMermaidMirror(String source, String markdown, String label) {
        String block = fencedBlock(markdown, "mermaid");
        if (!source.stripTrailing().equals(block.stripTrailing())) {
            throw new AssertionError("Mermaid-блок docs/" + label + ".md відрізняється від вихідної діаграми.");
        }
    }

    private static void assertPlantUmlMirror(String source, String markdown) {
        String block = fencedBlock(markdown, "plantuml");
        if (!source.stripTrailing().equals(block.stripTrailing())) {
            throw new AssertionError("PlantUML-блок Markdown відрізняється від docs/usecase.puml.");
        }
    }

    private static void assertClassesHaveMembers(String diagram) {
        if (diagram.contains(";")) {
            throw new AssertionError("Текст class.mmd не повинен містити крапок з комою.");
        }
        String[] lines = diagram.split("\\R");
        Matcher classes = DIAGRAM_CLASS.matcher(diagram);
        while (classes.find()) {
            String name = classes.group(1);
            int end = diagram.indexOf("\n    }", classes.end());
            if (end < 0 || diagram.substring(classes.end(), end).isBlank()) {
                throw new AssertionError("Клас " + name + " у docs/class.mmd не має атрибута або методу.");
            }
        }
        for (String line : lines) {
            if (line.matches("^    class \\w+$")) {
                throw new AssertionError("Клас без тіла у docs/class.mmd: " + line.trim());
            }
        }
    }

    private static String fencedBlock(String markdown, String language) {
        String opening = "```" + language + "\n";
        int start = markdown.indexOf(opening);
        if (start < 0) throw new AssertionError("Markdown не містить блок " + language + ".");
        start += opening.length();
        int end = markdown.indexOf("\n```", start);
        if (end < 0) throw new AssertionError("Markdown-блок " + language + " не закрито.");
        return markdown.substring(start, end);
    }

    private static void assertTypesAndMethods(String diagram, String crcCards) throws Exception {
        try (var paths = Files.walk(Path.of("src", "main", "java", "com", "eventrental"))) {
            for (Path source : paths.filter(path -> path.toString().endsWith(".java")).toList()) {
                String code = read(source);
                Matcher declarations = TYPE_DECLARATION.matcher(code);
                while (declarations.find()) {
                    String type = declarations.group(1);
                    if (!diagram.contains("class " + type)) {
                        throw new AssertionError("Тип " + type + " із " + source + " відсутній у docs/class.mmd.");
                    }
                    if (!crcCards.contains("## " + type + "\n")) {
                        throw new AssertionError("Для класу/типу " + type + " немає CRC-картки.");
                    }
                }
                Matcher methods = PUBLIC_METHOD.matcher(code);
                while (methods.find()) {
                    String method = methods.group(1);
                    if (!diagram.contains(method + "(")) {
                        throw new AssertionError("Метод " + method + " із " + source + " відсутній у docs/class.mmd.");
                    }
                }

            }
        }
        for (String expected : List.of(
                "formEquipmentSet(RentalRequest)", "formSet(RentalRequest)",
                "completeReturnWithInspection(RentalRequest, String)",
                "startDismantling(RentalRequest)", "printOperation(OperationResult)")) {
            if (!diagram.contains(expected)) {
                throw new AssertionError("Фактичний підпис " + expected + " відсутній у class diagram.");
            }
        }

        if (!classBlock(diagram, "RentalManager").contains("formEquipmentSet(RentalRequest) OperationResult")
                || !classBlock(diagram, "EquipmentSetService").contains("formSet(RentalRequest) OperationResult")) {
            throw new AssertionError("Методи ролі й сервісу комплектування мають різні фактичні назви.");
        }
    }

    private static void assertGuiceAndMavenDocumentation(String classDiagram, String sequence, String readme)
            throws Exception {
        Path mainSources = Path.of("src", "main", "java");
        try (var paths = Files.walk(mainSources)) {
            for (Path source : paths.filter(path -> path.toString().endsWith(".java")).toList()) {
                if (read(source).contains("new RentalRequest(")) {
                    throw new AssertionError("Production-код не має створювати RentalRequest напряму: " + source);
                }
            }
        }
        String rentalRequest = read(Path.of("src", "main", "java", "com", "eventrental", "model", "RentalRequest.java"));
        if (count(rentalRequest, "public RentalRequest(") != 1
                || !rentalRequest.contains("@Inject\n    public RentalRequest(Event event, PositionStorageService positionStorageService)")) {
            throw new AssertionError("RentalRequest має один обов'язковий @Inject-конструктор.");
        }
        String generator = read(Path.of("src", "main", "java", "com", "eventrental", "web", "StaticHtmlGenerator.java"));
        if (generator.contains("com.google.inject") || generator.contains("@Inject")) {
            throw new AssertionError("StaticHtmlGenerator має створюватися без Guice-анотацій.");
        }
        try (var paths = Files.walk(Path.of("src", "main", "java", "com", "eventrental", "model"))) {
            for (Path source : paths.filter(path -> path.toString().endsWith(".java")).toList()) {
                String code = read(source);
                if (code.contains("com.google.inject.Injector")
                        || code.contains("com.google.inject.assistedinject")
                        || code.contains("FactoryModuleBuilder")) {
                    throw new AssertionError("Домен не має залежати від Injector або AssistedInject: " + source);
                }
            }
        }
        String requestBlock = classBlock(classDiagram, "RentalRequest");
        String serviceBlock = classBlock(classDiagram, "RentalRequestService");
        String demoBlock = classBlock(classDiagram, "DemoApplication");
        String consoleBlock = classBlock(classDiagram, "ConsoleApplication");
        if (!requestBlock.contains("PositionStorageService positionStorageService")
                || !requestBlock.contains("RentalRequest(Event, PositionStorageService) @Inject")
                || !serviceBlock.contains("RentalRequestFactory")
                || !demoBlock.contains("RentalRequestFactory")
                || !consoleBlock.contains("RentalRequestFactory")) {
            throw new AssertionError("UML class diagram має відображати впроваджену фабрику та сховище.");
        }
        for (String required : List.of(
                "createInjector(new EventRentalModule())", "configure()", "bind(PositionStorageService)",
                "@Provides singleton Connection", "new GuiceRentalRequestFactory(injector)",
                "createChildInjector", "getInstance(RentalRequest.class)",
                "@Inject RentalRequest(Event, PositionStorageService)", "INSERT INTO request_positions",
                "readPositions()", "StaticHtmlGenerator", "close() у finally")) {
            if (!sequence.contains(required)) {
                throw new AssertionError("Діаграма послідовності не містить ланцюжок: " + required);
            }
        }
        for (String required : List.of("позиції заявки", "target/eventrental.db", "target/eventrental.html",
                "mvn clean compile exec:java", "Guice збирає", "UUID заявки")) {
            if (!readme.contains(required)) throw new AssertionError("README не описує " + required + ".");
        }
        for (String type : List.of("AbstractModule", "Injector", "Connection")) {
            if (!classDiagram.contains("class " + type + " {")) {
                throw new AssertionError("У UML відсутній тип " + type + ".");
            }
        }
    }

    private static int count(String text, String value) {
        int occurrences = 0;
        int position = 0;
        while ((position = text.indexOf(value, position)) >= 0) {
            occurrences++;
            position += value.length();
        }
        return occurrences;
    }

    private static String classBlock(String diagram, String className) {
        String prefix = "class " + className + " {";
        int start = diagram.indexOf(prefix);
        if (start < 0) throw new AssertionError("У class diagram немає класу " + className + ".");
        int end = diagram.indexOf("\n    }", start);
        if (end < 0) throw new AssertionError("Не вдалося прочитати клас " + className + ".");
        return diagram.substring(start, end);
    }

    private static void assertUseCaseApiNames(String useCase) {
        for (String api : List.of(
                "Organizer.createRequest(Event)",
                "RentalManager.formEquipmentSet(RentalRequest)",
                "EquipmentSetService.formSet(RentalRequest)",
                "Installer.startDismantling(RentalRequest)",
                "RentalManager.reportDamage(RentalRequest, String, String)",
                "RentalManager.completeReturn(RentalRequest)")) {
            if (!useCase.contains(api)) throw new AssertionError("Use-case діаграма не містить фактичний виклик " + api + ".");
        }
    }

    private static void assertSpecificationTraceability(String specification) {
        String[] sourceValues = {
                "один тип `LIGHT`", "кількість заявки `2`",
                "одиниці `LIGHT-001`, `LIGHT-002`, `LIGHT-003`",
                "комплект складається з `LIGHT-001` і `LIGHT-002`",
                "пошкоджена одиниця `LIGHT-002`, опис «Подряпина корпусу»"
        };
        for (String value : sourceValues) {
            if (!specification.contains(value)) throw new AssertionError("У spec відсутнє канонічне значення " + value + ".");
        }
        for (String requirement : List.of("FR-009", "FR-010", "FR-011", "SC-005", "SC-006")) {
            int start = specification.indexOf("**" + requirement + "**");
            int end = specification.indexOf("\n", start);
            if (start < 0 || !specification.substring(start, end).contains("єдин")) {
                throw new AssertionError(requirement + " не посилається на єдине джерело значень.");
            }
        }
    }

    private static void assertWorkbookMatchesMarkdown(Path workbookPath, String markdown, String diagram) throws Exception {
        List<String[]> expected = parseCards(markdown, diagram);
        try (ZipFile workbook = new ZipFile(workbookPath.toFile())) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            var workbookEntry = workbook.getEntry("xl/workbook.xml");
            if (workbookEntry == null) throw new AssertionError("Книга CRC не містить перелік аркушів.");
            NodeList sheets;
            try (InputStream stream = workbook.getInputStream(workbookEntry)) {
                var workbookDocument = factory.newDocumentBuilder().parse(stream);
                sheets = workbookDocument.getElementsByTagNameNS("*", "sheet");
                if (sheets.getLength() != expected.size()) {
                    throw new AssertionError("Кількість CRC-карток у книзі не збігається з кількістю класів.");
                }
            }
            for (int index = 0; index < expected.size(); index++) {
                String[] card = expected.get(index);
                Element sheet = (Element) sheets.item(index);
                if (!card[0].equals(sheet.getAttribute("name"))) {
                    throw new AssertionError("Назва аркуша CRC не збігається з назвою класу " + card[0] + ".");
                }
                var sheetEntry = workbook.getEntry("xl/worksheets/sheet" + (index + 1) + ".xml");
                if (sheetEntry == null) throw new AssertionError("Аркуш CRC-картки " + card[0] + " відсутній.");
                try (InputStream stream = workbook.getInputStream(sheetEntry)) {
                    var document = factory.newDocumentBuilder().parse(stream);
                    String[] actual = {
                            cellText(document, "A1"),
                            cellText(document, "A2"),
                            cellText(document, "B2"),
                            cellText(document, "A3"),
                            cellText(document, "B3")
                    };
                    String[] expectedCard = {
                            card[0], "Обов'язки класу", "З ким співпрацює", card[1], card[2]
                    };
                    for (int cell = 0; cell < expectedCard.length; cell++) {
                        if (!expectedCard[cell].equals(actual[cell])) {
                            throw new AssertionError("CRC-картка " + card[0] + " відрізняється між Markdown і XLSX.");
                        }
                    }
                }
            }
        }
    }

    private static String cellText(org.w3c.dom.Document document, String reference) {
        NodeList cells = document.getElementsByTagNameNS("*", "c");
        for (int index = 0; index < cells.getLength(); index++) {
            Element cell = (Element) cells.item(index);
            if (reference.equals(cell.getAttribute("r"))) {
                NodeList values = cell.getElementsByTagNameNS("*", "t");
                return values.getLength() == 0 ? "" : values.item(0).getTextContent();
            }
        }
        return "";
    }

    private static List<String[]> parseCards(String markdown, String diagram) {
        List<String[]> cards = new ArrayList<>();
        String[] lines = markdown.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            if (!lines[i].startsWith("## ")) continue;
            String name = lines[i].substring(3);
            int row = i + 4;
            if (i + 2 >= lines.length || !lines[i + 2].equals("| Відповідальності | Співпрацює з |")
                    || row >= lines.length || !lines[row].startsWith("| ")) {
                throw new AssertionError("CRC-картка " + name + " має некоректну таблицю.");
            }
            String[] cells = lines[row].split("\\|");
            cards.add(new String[] {
                    name, cells[1].trim().replace("`", ""), cells[2].trim().replace("`", "")
            });
        }
        List<String> diagramClasses = new ArrayList<>();
        Matcher declarations = DIAGRAM_CLASS.matcher(diagram);
        while (declarations.find()) diagramClasses.add(declarations.group(1));
        List<String> cardNames = cards.stream().map(card -> card[0]).toList();
        if (cards.size() != diagramClasses.size() || !cardNames.containsAll(diagramClasses)
                || !diagramClasses.containsAll(cardNames)) {
            throw new AssertionError("Кількість або назви CRC-карток не збігаються з docs/class.mmd.");
        }
        return cards;
    }

    private static String read(Path path) throws Exception {
        return Files.readString(path).replace("\r\n", "\n");
    }
}
