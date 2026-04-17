const fs = require("fs");
const {
  Document, Packer, Paragraph, TextRun, Table, TableRow, TableCell,
  Header, Footer, AlignmentType, LevelFormat,
  TableOfContents, HeadingLevel, BorderStyle, WidthType, ShadingType,
  PageNumber, PageBreak
} = require("docx");

const border = { style: BorderStyle.SINGLE, size: 1, color: "CCCCCC" };
const borders = { top: border, bottom: border, left: border, right: border };
const cellMargins = { top: 80, bottom: 80, left: 120, right: 120 };

const headerFill = { fill: "2B579A", type: ShadingType.CLEAR };
const altRowFill = { fill: "F2F7FB", type: ShadingType.CLEAR };
const noFill = { fill: "FFFFFF", type: ShadingType.CLEAR };

const TABLE_WIDTH = 9026;

function headerCell(text, width) {
  return new TableCell({
    borders, width: { size: width, type: WidthType.DXA }, shading: headerFill, margins: cellMargins,
    verticalAlign: "center",
    children: [new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text, bold: true, font: "Arial", size: 20, color: "FFFFFF" })] })]
  });
}

function cell(text, width, shading, opts = {}) {
  const runs = [];
  if (opts.bold) {
    runs.push(new TextRun({ text, bold: true, font: "Arial", size: 20 }));
  } else if (opts.code) {
    runs.push(new TextRun({ text, font: "Consolas", size: 18, color: "C7254E" }));
  } else {
    runs.push(new TextRun({ text, font: "Arial", size: 20 }));
  }
  return new TableCell({
    borders, width: { size: width, type: WidthType.DXA }, shading, margins: cellMargins,
    children: [new Paragraph({ children: runs })]
  });
}

function makeTable(headers, rows, colWidths) {
  const totalWidth = colWidths.reduce((a, b) => a + b, 0);
  return new Table({
    width: { size: totalWidth, type: WidthType.DXA },
    columnWidths: colWidths,
    rows: [
      new TableRow({ children: headers.map((h, i) => headerCell(h, colWidths[i])) }),
      ...rows.map((row, ri) =>
        new TableRow({
          children: row.map((c, ci) => {
            const shading = ri % 2 === 1 ? altRowFill : noFill;
            if (typeof c === "object") {
              return cell(c.text, colWidths[ci], shading, c);
            }
            return cell(c, colWidths[ci], shading);
          })
        })
      )
    ]
  });
}

function heading1(text) {
  return new Paragraph({ heading: HeadingLevel.HEADING_1, spacing: { before: 360, after: 200 }, children: [new TextRun({ text, font: "Arial" })] });
}
function heading2(text) {
  return new Paragraph({ heading: HeadingLevel.HEADING_2, spacing: { before: 280, after: 160 }, children: [new TextRun({ text, font: "Arial" })] });
}
function heading3(text) {
  return new Paragraph({ heading: HeadingLevel.HEADING_3, spacing: { before: 200, after: 120 }, children: [new TextRun({ text, font: "Arial" })] });
}
function body(text, opts = {}) {
  return new Paragraph({
    spacing: { after: 160, line: 360 },
    children: [new TextRun({ text, font: "Arial", size: 22, ...opts })]
  });
}
function bodyRuns(...runs) {
  return new Paragraph({
    spacing: { after: 160, line: 360 },
    children: runs.map(r => {
      if (typeof r === "string") return new TextRun({ text: r, font: "Arial", size: 22 });
      return new TextRun({ font: "Arial", size: 22, ...r });
    })
  });
}
function codeBlock(lines) {
  return lines.map(line =>
    new Paragraph({
      spacing: { after: 0, line: 260 },
      shading: { fill: "F5F5F5", type: ShadingType.CLEAR },
      indent: { left: 360 },
      children: [new TextRun({ text: line, font: "Consolas", size: 18, color: "333333" })]
    })
  );
}
function spacer() {
  return new Paragraph({ spacing: { after: 80 }, children: [] });
}

const doc = new Document({
  styles: {
    default: { document: { run: { font: "Arial", size: 22 } } },
    paragraphStyles: [
      { id: "Heading1", name: "Heading 1", basedOn: "Normal", next: "Normal", quickFormat: true,
        run: { size: 36, bold: true, font: "Arial", color: "2B579A" },
        paragraph: { spacing: { before: 360, after: 200 }, outlineLevel: 0 } },
      { id: "Heading2", name: "Heading 2", basedOn: "Normal", next: "Normal", quickFormat: true,
        run: { size: 28, bold: true, font: "Arial", color: "2B579A" },
        paragraph: { spacing: { before: 280, after: 160 }, outlineLevel: 1 } },
      { id: "Heading3", name: "Heading 3", basedOn: "Normal", next: "Normal", quickFormat: true,
        run: { size: 24, bold: true, font: "Arial", color: "404040" },
        paragraph: { spacing: { before: 200, after: 120 }, outlineLevel: 2 } },
    ]
  },
  numbering: {
    config: [
      {
        reference: "bullets",
        levels: [{ level: 0, format: LevelFormat.BULLET, text: "\u2022", alignment: AlignmentType.LEFT,
          style: { paragraph: { indent: { left: 720, hanging: 360 } } } }]
      },
      {
        reference: "numbers",
        levels: [{ level: 0, format: LevelFormat.DECIMAL, text: "%1.", alignment: AlignmentType.LEFT,
          style: { paragraph: { indent: { left: 720, hanging: 360 } } } }]
      },
      {
        reference: "steps",
        levels: [{ level: 0, format: LevelFormat.DECIMAL, text: "%1.", alignment: AlignmentType.LEFT,
          style: { paragraph: { indent: { left: 720, hanging: 360 } } } }]
      },
    ]
  },
  sections: [{
    properties: {
      page: {
        size: { width: 11906, height: 16838 },
        margin: { top: 1440, right: 1440, bottom: 1440, left: 1440 }
      }
    },
    headers: {
      default: new Header({
        children: [new Paragraph({
          alignment: AlignmentType.RIGHT,
          children: [new TextRun({ text: "Lenovo DRJ Kotlin Analyzer \u2014 Architecture Blog", font: "Arial", size: 16, color: "999999", italics: true })]
        })]
      })
    },
    footers: {
      default: new Footer({
        children: [new Paragraph({
          alignment: AlignmentType.CENTER,
          children: [
            new TextRun({ text: "Page ", font: "Arial", size: 16, color: "999999" }),
            new TextRun({ children: [PageNumber.CURRENT], font: "Arial", size: 16, color: "999999" })
          ]
        })]
      })
    },
    children: [
      // ===== COVER =====
      new Paragraph({ spacing: { before: 3000 }, children: [] }),
      new Paragraph({
        alignment: AlignmentType.CENTER, spacing: { after: 200 },
        children: [new TextRun({ text: "Lenovo DRJ Kotlin Analyzer", font: "Arial", size: 52, bold: true, color: "2B579A" })]
      }),
      new Paragraph({
        alignment: AlignmentType.CENTER, spacing: { after: 120 },
        children: [new TextRun({ text: "\u2014 \u67B6\u6784\u8BBE\u8BA1\u89E3\u6790 \u2014", font: "Arial", size: 28, color: "666666" })]
      }),
      new Paragraph({
        alignment: AlignmentType.CENTER, spacing: { after: 600 },
        border: { bottom: { style: BorderStyle.SINGLE, size: 6, color: "2B579A", space: 1 } },
        children: []
      }),
      new Paragraph({
        alignment: AlignmentType.CENTER, spacing: { after: 100 },
        children: [new TextRun({ text: "IntelliJ IDEA / Android Studio Kotlin \u9759\u6001\u4EE3\u7801\u5206\u6790\u63D2\u4EF6", font: "Arial", size: 24, color: "666666" })]
      }),
      new Paragraph({
        alignment: AlignmentType.CENTER, spacing: { after: 100 },
        children: [new TextRun({ text: "\u4F5C\u8005\uFF1ALenovo DRJ Team", font: "Arial", size: 22, color: "888888" })]
      }),
      new Paragraph({
        alignment: AlignmentType.CENTER,
        children: [new TextRun({ text: "\u65E5\u671F\uFF1A2026\u5E744\u6708", font: "Arial", size: 22, color: "888888" })]
      }),

      // ===== TOC =====
      new Paragraph({ children: [new PageBreak()] }),
      new Paragraph({
        spacing: { after: 300 },
        children: [new TextRun({ text: "\u76EE\u5F55", font: "Arial", size: 36, bold: true, color: "2B579A" })]
      }),
      new TableOfContents("Table of Contents", { hyperlink: true, headingStyleRange: "1-3" }),

      // ===== 1. PROJECT OVERVIEW =====
      new Paragraph({ children: [new PageBreak()] }),
      heading1("\u4E00\u3001\u9879\u76EE\u6982\u8FF0"),
      body("Lenovo DRJ Kotlin Analyzer \u662F\u4E00\u6B3E\u9762\u5411 IntelliJ IDEA \u548C Android Studio \u7684 Kotlin \u9759\u6001\u4EE3\u7801\u5206\u6790\u63D2\u4EF6\uFF0C\u8BBE\u8BA1\u7406\u5FF5\u7C7B\u4F3C C# \u751F\u6001\u4E2D\u7684 Roslyn Analyzer\u3002\u5B83\u901A\u8FC7\u6CE8\u89E3\u9A71\u52A8\u7684\u89C4\u5219\u6CE8\u518C\u673A\u5236\u548C\u4E09\u7EA7\u914D\u7F6E\u5408\u5E76\u7B56\u7565\uFF0C\u63D0\u4F9B\u4E86\u4E00\u5957\u53EF\u6269\u5C55\u7684\u4EE3\u7801\u68C0\u67E5\u6846\u67B6\uFF0C\u5F53\u524D\u5185\u7F6E 11 \u6761\u8986\u76D6\u5B89\u5168\u3001\u53EF\u9760\u6027\u3001\u53EF\u7EF4\u62A4\u6027\u3001\u547D\u540D\u89C4\u8303\u548C\u56FD\u9645\u5316\u7684\u68C0\u67E5\u89C4\u5219\u3002"),
      spacer(),
      bodyRuns({ text: "\u9879\u76EE\u4EAE\u70B9\uFF1A", bold: true }),
      new Paragraph({ numbering: { reference: "bullets", level: 0 }, spacing: { after: 80, line: 360 },
        children: [new TextRun({ text: "\u6CE8\u89E3\u9A71\u52A8\u6CE8\u518C\uFF1A\u901A\u8FC7 @DrjRule \u6CE8\u89E3\u5B9A\u4E49\u89C4\u5219\u5143\u6570\u636E", font: "Arial", size: 22 })] }),
      new Paragraph({ numbering: { reference: "bullets", level: 0 }, spacing: { after: 80, line: 360 },
        children: [new TextRun({ text: "YAML \u914D\u7F6E\uFF1A\u652F\u6301\u9879\u76EE\u7EA7 .drj.yml \u914D\u7F6E\u6587\u4EF6", font: "Arial", size: 22 })] }),
      new Paragraph({ numbering: { reference: "bullets", level: 0 }, spacing: { after: 80, line: 360 },
        children: [new TextRun({ text: "\u81EA\u52A8\u6587\u6863\u751F\u6210\uFF1A\u4ECE\u6CE8\u89E3\u81EA\u52A8\u751F\u6210 Markdown/HTML \u89C4\u5219\u6587\u6863", font: "Arial", size: 22 })] }),
      new Paragraph({ numbering: { reference: "bullets", level: 0 }, spacing: { after: 80, line: 360 },
        children: [new TextRun({ text: "\u5FEB\u901F\u4FEE\u590D\uFF1A\u63D0\u4F9B Alt+Enter \u81EA\u52A8\u4EE3\u7801\u4FEE\u6B63", font: "Arial", size: 22 })] }),
      new Paragraph({ numbering: { reference: "bullets", level: 0 }, spacing: { after: 160, line: 360 },
        children: [new TextRun({ text: "K1/K2 \u53CC\u517C\u5BB9\uFF1A\u540C\u65F6\u652F\u6301 Kotlin K1 \u548C K2 \u7F16\u8BD1\u5668", font: "Arial", size: 22 })] }),

      // ===== 2. TECH STACK =====
      heading1("\u4E8C\u3001\u6280\u672F\u6808"),
      spacer(),
      makeTable(
        ["\u6280\u672F", "\u7248\u672C / \u8BF4\u660E"],
        [
          ["\u5F00\u53D1\u8BED\u8A00", "Kotlin"],
          ["JVM", "21"],
          ["\u6784\u5EFA\u5DE5\u5177", "Gradle 8.13"],
          ["\u63D2\u4EF6\u6846\u67B6", "IntelliJ Platform Plugin 2.11.0"],
          ["IDE \u517C\u5BB9\u8303\u56F4", "IntelliJ IDEA 2024.2 ~ 2026.1"],
          ["Kotlin \u7F16\u8BD1\u5668", "\u540C\u65F6\u652F\u6301 K1 \u548C K2"],
          ["\u6CE8\u89E3\u626B\u63CF", "Reflections 0.10.2"],
          ["\u914D\u7F6E\u89E3\u6790", "SnakeYAML 2.2"],
          ["\u6D4B\u8BD5\u6846\u67B6", "JUnit 4 + IntelliJ Test Framework"],
        ],
        [3500, 5526]
      ),

      // ===== 3. PROJECT STRUCTURE =====
      heading1("\u4E09\u3001\u9879\u76EE\u7ED3\u6784"),
      body("\u9879\u76EE\u6E90\u7801\u4F4D\u4E8E src/main/kotlin/com/lenovo/drj/kotlin/ \u76EE\u5F55\u4E0B\uFF0C\u6309\u529F\u80FD\u5206\u4E3A\u4EE5\u4E0B\u6A21\u5757\uFF1A"),
      spacer(),
      ...codeBlock([
        "src/main/kotlin/com/lenovo/drj/kotlin/",
        "\u251C\u2500\u2500 framework/                  # \u6846\u67B6\u5C42",
        "\u2502   \u251C\u2500\u2500 annotation/             # \u6CE8\u89E3\u5B9A\u4E49",
        "\u2502   \u2502   \u2514\u2500\u2500 DrjRule.kt          # @DrjRule + Severity",
        "\u2502   \u251C\u2500\u2500 model/                  # \u5143\u6570\u636E\u6A21\u578B",
        "\u2502   \u2502   \u251C\u2500\u2500 RuleDescriptor.kt   # \u89C4\u5219\u63CF\u8FF0\u7B26",
        "\u2502   \u2502   \u251C\u2500\u2500 RuleMetadata.kt     # \u5B8C\u6574\u5143\u6570\u636E",
        "\u2502   \u2502   \u2514\u2500\u2500 RuleNaming.kt       # \u547D\u540D\u89C4\u5219(\u5355\u4E00\u4E8B\u5B9E\u6E90)",
        "\u2502   \u251C\u2500\u2500 registry/               # \u89C4\u5219\u6CE8\u518C\u4E2D\u5FC3",
        "\u2502   \u2502   \u251C\u2500\u2500 RuleRegistry.kt     # \u6CE8\u518C\u63A5\u53E3",
        "\u2502   \u2502   \u251C\u2500\u2500 RuleRegistryImpl.kt # \u5185\u5B58\u5B58\u50A8\u5B9E\u73B0",
        "\u2502   \u2502   \u2514\u2500\u2500 RuleCatalog.kt      # \u5185\u7F6E\u89C4\u5219\u76EE\u5F55",
        "\u2502   \u251C\u2500\u2500 config/                 # \u914D\u7F6E\u7BA1\u7406",
        "\u2502   \u2502   \u251C\u2500\u2500 ConfigurationManager.kt    # \u4E09\u7EA7\u914D\u7F6E\u5408\u5E76",
        "\u2502   \u2502   \u251C\u2500\u2500 DrjConfiguration.kt        # \u914D\u7F6E\u6570\u636E\u6A21\u578B",
        "\u2502   \u2502   \u251C\u2500\u2500 YamlConfigurationLoader.kt # YAML\u52A0\u8F7D\u5668",
        "\u2502   \u2502   \u251C\u2500\u2500 InspectionRuntimeContext.kt# \u8FD0\u884C\u65F6\u4E0A\u4E0B\u6587",
        "\u2502   \u2502   \u2514\u2500\u2500 DrjConfigFileListener.kt   # \u6587\u4EF6\u53D8\u66F4\u76D1\u542C",
        "\u2502   \u2514\u2500\u2500 docs/                   # \u6587\u6863\u751F\u6210",
        "\u2502       \u2514\u2500\u2500 DocumentationGenerator.kt  # Markdown/HTML\u751F\u6210",
        "\u251C\u2500\u2500 inspections/                # \u68C0\u67E5\u89C4\u5219\u5B9E\u73B0\u5C42",
        "\u2502   \u251C\u2500\u2500 AbstractDrjInspection.kt       # \u89C4\u5219\u57FA\u7C7B",
        "\u2502   \u251C\u2500\u2500 security/       # \u5B89\u5168\u89C4\u5219 (7\u6761)",
        "\u2502   \u251C\u2500\u2500 localization/   # \u56FD\u9645\u5316\u89C4\u5219 (1\u6761)",
        "\u2502   \u251C\u2500\u2500 reliability/    # \u53EF\u9760\u6027\u89C4\u5219 (1\u6761)",
        "\u2502   \u251C\u2500\u2500 maintainability/# \u53EF\u7EF4\u62A4\u6027\u89C4\u5219 (1\u6761)",
        "\u2502   \u2514\u2500\u2500 naming/         # \u547D\u540D\u89C4\u5219 (1\u6761)",
        "\u251C\u2500\u2500 quickfixes/                 # \u5FEB\u901F\u4FEE\u590D",
        "\u251C\u2500\u2500 settings/                   # IDE\u8BBE\u7F6E\u9762\u677F",
        "\u2514\u2500\u2500 utils/                      # \u5DE5\u5177\u7C7B",
      ]),
      spacer(),

      // ===== 4. CORE ARCHITECTURE =====
      heading1("\u56DB\u3001\u6838\u5FC3\u67B6\u6784\u8BBE\u8BA1"),

      heading2("4.1 \u5206\u5C42\u67B6\u6784"),
      body("\u6574\u4E2A\u63D2\u4EF6\u91C7\u7528\u56DB\u5C42\u67B6\u6784\uFF0C\u5404\u5C42\u804C\u8D23\u6E05\u6670\uFF1A"),
      spacer(),
      makeTable(
        ["\u5C42\u7EA7", "\u804C\u8D23", "\u6838\u5FC3\u7C7B"],
        [
          [{ text: "Framework \u5C42", bold: true }, "\u6CE8\u89E3\u5B9A\u4E49\u3001\u5143\u6570\u636E\u5EFA\u6A21\u3001\u89C4\u5219\u6CE8\u518C\u4E0E\u53D1\u73B0", "@DrjRule\u3001RuleDescriptor\u3001RuleRegistry"],
          [{ text: "Configuration \u5C42", bold: true }, "\u4E09\u7EA7\u914D\u7F6E\u52A0\u8F7D\u3001\u5408\u5E76\u4E0E\u70ED\u91CD\u8F7D", "ConfigurationManager\u3001YamlConfigurationLoader"],
          [{ text: "Inspection \u5C42", bold: true }, "\u5177\u4F53\u68C0\u67E5\u89C4\u5219\u7684 PSI \u904D\u5386\u903B\u8F91", "AbstractDrjInspection \u53CA 11 \u4E2A\u5B50\u7C7B"],
          [{ text: "Utility \u5C42", bold: true }, "PSI \u5DE5\u5177\u3001\u6A21\u5F0F\u5339\u914D\u3001\u5FEB\u901F\u4FEE\u590D\u3001\u56FD\u9645\u5316", "PsiUtils\u3001PatternUtils\u3001InspectionBundle"],
        ],
        [2000, 3800, 3226]
      ),

      // 4.2 Annotation-Driven Registration
      heading2("4.2 \u6CE8\u89E3\u9A71\u52A8\u6CE8\u518C"),
      body("\u8FD9\u662F\u672C\u9879\u76EE\u6700\u6838\u5FC3\u7684\u8BBE\u8BA1\u6A21\u5F0F\u3002\u6BCF\u6761\u89C4\u5219\u901A\u8FC7 @DrjRule \u6CE8\u89E3\u58F0\u660E\u5143\u6570\u636E\uFF0C\u5305\u62EC\u89C4\u5219 ID\u3001\u7C7B\u522B\u3001\u4E25\u91CD\u5EA6\u3001\u4EE3\u7801\u793A\u4F8B\u7B49\u3002\u793A\u4F8B\uFF1A"),
      spacer(),
      ...codeBlock([
        '@DrjRule(',
        '    id = "KT-SEC001",',
        '    category = RuleCategory.SECURITY,',
        '    severity = Severity.WARNING,',
        '    tags = ["security", "secret", "hardcoded"],',
        '    badExample = """val password = "MySecret123" """,',
        '    goodExample = """val password = System.getenv("DB_PASSWORD")"""',
        ')',
        'class HardcodedSecretsInspection : AbstractDrjInspection() {',
        '    override fun createVisitor(...): KtVisitorVoid { ... }',
        '}',
      ]),
      spacer(),
      bodyRuns({ text: "\u6CE8\u518C\u6D41\u7A0B\uFF1A", bold: true }),
      spacer(),
      ...codeBlock([
        "@DrjRule \u6CE8\u89E3",
        "    \u2193",
        "RuleDescriptor.fromAnnotation()  \u2190  \u63D0\u53D6\u6CE8\u89E3\u4E2D\u7684\u5143\u6570\u636E",
        "    \u2193",
        "RuleMetadata                     \u2190  \u6784\u5EFA\u5B8C\u6574\u5143\u6570\u636E\u5BF9\u8C61",
        "    \u2193",
        "RuleRegistry.register()          \u2190  \u6CE8\u518C\u5230\u5185\u5B58 Map",
        "    \u2193",
        "RuleCatalog.descriptors()        \u2190  \u901A\u8FC7\u76EE\u5F55\u6279\u91CF\u6CE8\u518C\u5185\u7F6E\u89C4\u5219",
      ]),
      spacer(),
      body("\u540C\u65F6\u652F\u6301\u4E24\u79CD\u6CE8\u518C\u65B9\u5F0F\uFF1A\u901A\u8FC7 Reflections \u5E93\u626B\u63CF\u6307\u5B9A\u5305\u4E0B\u6240\u6709 @DrjRule \u7C7B\uFF08\u63A8\u8350\uFF09\uFF0C\u6216\u901A\u8FC7 RuleCatalog \u663E\u5F0F\u5217\u51FA\u6240\u6709\u5185\u7F6E\u89C4\u5219\u7C7B\uFF08\u540E\u5907\uFF09\u3002"),

      // 4.3 Config Merge
      heading2("4.3 \u4E09\u7EA7\u914D\u7F6E\u5408\u5E76"),
      body("\u914D\u7F6E\u6309\u4F18\u5148\u7EA7\u4ECE\u9AD8\u5230\u4F4E\u5408\u5E76\uFF1A"),
      spacer(),
      ...codeBlock([
        ".drj.yml\uFF08\u9879\u76EE\u6839\u76EE\u5F55\uFF09  \u2500\u2500  \u6700\u9AD8\u4F18\u5148\u7EA7",
        "        \u2193 \u5408\u5E76",
        "IDE Settings\uFF08\u6301\u4E45\u5316 XML\uFF09  \u2500\u2500  \u4E2D\u4F18\u5148\u7EA7",
        "        \u2193 \u5408\u5E76",
        "Default Values              \u2500\u2500  \u6700\u4F4E\u4F18\u5148\u7EA7",
        "        \u2193",
        "InspectionRuntimeContext    \u2500\u2500  \u6700\u7EC8\u8FD0\u884C\u65F6\u4E0A\u4E0B\u6587",
      ]),
      spacer(),
      bodyRuns({ text: "\u5408\u5E76\u5165\u53E3", bold: true }, "\u5728 ConfigurationManager.loadConfiguration()\uFF1A"),
      spacer(),
      ...codeBlock([
        "val fileConfig    = yamlLoader.load(project)      // 1. .drj.yml",
        "val ideConfig     = loadIdeConfiguration()         // 2. IDE \u8BBE\u7F6E",
        "val defaultConfig = DrjConfiguration.default()     // 3. \u9ED8\u8BA4\u503C",
        "return DrjConfiguration.merge(defaultConfig, ideConfig, fileConfig)",
      ]),
      spacer(),
      body("\u914D\u7F6E\u6A21\u578B\u652F\u6301\u4E24\u4E2A\u7EF4\u5EA6\uFF1AGlobalSettings\uFF08\u5168\u5C40\u53C2\u6570\uFF09\u548C RuleConfiguration\uFF08\u5355\u6761\u89C4\u5219\u7684 enabled/severity/customPatterns/options\uFF09\u3002DrjConfigFileListener \u5B9E\u73B0\u4E86 BulkFileListener\uFF0C\u76D1\u542C .drj.yml \u6587\u4EF6\u53D8\u66F4\u81EA\u52A8\u89E6\u53D1\u914D\u7F6E\u70ED\u91CD\u8F7D\u3002"),

      // 4.4 Template Method
      heading2("4.4 \u6A21\u677F\u65B9\u6CD5\u6A21\u5F0F\uFF08Inspection \u57FA\u7C7B\uFF09"),
      body("AbstractDrjInspection \u7EE7\u627F IntelliJ \u7684 LocalInspectionTool\uFF0C\u5C01\u88C5\u4E86\u6240\u6709\u901A\u7528\u903B\u8F91\uFF1A"),
      spacer(),
      ...codeBlock([
        "AbstractDrjInspection",
        "    \u251C\u2500\u2500 buildVisitor()       \u2192 \u5224\u65AD enabled \u540E\u59D4\u6258\u7ED9\u5B50\u7C7B",
        "    \u251C\u2500\u2500 getShortName()       \u2192 \u4ECE RuleDescriptor \u81EA\u52A8\u751F\u6210",
        "    \u251C\u2500\u2500 getDisplayName()     \u2192 \u4ECE InspectionBundle \u52A0\u8F7D\u56FD\u9645\u5316\u540D\u79F0",
        "    \u251C\u2500\u2500 getDefaultLevel()    \u2192 Severity \u2192 HighlightDisplayLevel \u6620\u5C04",
        "    \u251C\u2500\u2500 runtimeContext()     \u2192 \u83B7\u53D6\u4E09\u7EA7\u5408\u5E76\u540E\u7684\u8FD0\u884C\u65F6\u4E0A\u4E0B\u6587",
        "    \u2514\u2500\u2500 createVisitor()      \u2192 \u3010\u62BD\u8C61\u65B9\u6CD5\u3011\u5B50\u7C7B\u5B9E\u73B0 PSI \u904D\u5386\u903B\u8F91",
      ]),
      spacer(),
      body("\u5B50\u7C7B\u53EA\u9700\u5173\u6CE8\u4E1A\u52A1\u903B\u8F91\u2014\u2014\u5B9E\u73B0 createVisitor() \u8FD4\u56DE\u4E00\u4E2A KtVisitorVoid \u5373\u53EF\u3002"),

      // 4.5 Naming
      heading2("4.5 \u547D\u540D\u89C4\u5219\u7684\u5355\u4E00\u4E8B\u5B9E\u6E90"),
      body("RuleNaming \u5BF9\u8C61\u662F ID \u5230 shortName / \u8D44\u6E90\u952E\u7684\u552F\u4E00\u6620\u5C04\u6E90\uFF1A"),
      spacer(),
      makeTable(
        ["\u89C4\u5219 ID", "shortName", "displayNameKey", "descriptionKey"],
        [
          [{ text: "KT-SEC001", code: true }, { text: "KtSec001", code: true }, { text: "inspection.sec001.name", code: true }, { text: "inspection.sec001.description", code: true }],
          [{ text: "KT-NAME001", code: true }, { text: "KtName001", code: true }, { text: "inspection.name001.name", code: true }, { text: "inspection.name001.description", code: true }],
          [{ text: "KT-CHN001", code: true }, { text: "KtChn001", code: true }, { text: "inspection.chn001.name", code: true }, { text: "inspection.chn001.description", code: true }],
        ],
        [1800, 1800, 2713, 2713]
      ),
      spacer(),
      body("Gradle \u7684 validateInspectionDescriptors \u4EFB\u52A1\u4F1A\u5728\u6784\u5EFA\u65F6\u6821\u9A8C plugin.xml \u4E2D\u7684\u58F0\u660E\u4E0E\u6E90\u7801\u6CE8\u89E3\u662F\u5426\u4E00\u81F4\uFF0C\u9632\u6B62\u51FA\u73B0\u6CE8\u518C\u9057\u6F0F\u6216\u540D\u79F0\u4E0D\u5339\u914D\u3002"),

      // ===== 5. BUILT-IN RULES =====
      new Paragraph({ children: [new PageBreak()] }),
      heading1("\u4E94\u3001\u5185\u7F6E\u89C4\u5219\u4E00\u89C8"),

      heading2("5.1 \u5B89\u5168\u7C7B\uFF08Security\uFF09\u2014 7 \u6761"),
      spacer(),
      makeTable(
        ["ID", "\u540D\u79F0", "\u4E25\u91CD\u5EA6", "\u68C0\u6D4B\u76EE\u6807"],
        [
          ["KT-SEC001", "\u786C\u7F16\u7801\u654F\u611F\u4FE1\u606F", "WARNING", "\u53D8\u91CF\u540D\u5339\u914D\u654F\u611F\u6A21\u5F0F\u4E14\u8D4B\u503C\u4E3A\u5B57\u7B26\u4E32\u5B57\u9762\u91CF"],
          ["KT-SEC002", "\u8DEF\u5F84\u904D\u5386\u98CE\u9669", "WARNING", "\u7528\u6237\u8F93\u5165\u7528\u4E8E\u6587\u4EF6\u8DEF\u5F84\u6784\u9020"],
          ["KT-SEC003", "SQL \u6CE8\u5165\u98CE\u9669", "ERROR", "SQL \u8BED\u53E5\u4E2D\u4F7F\u7528\u5B57\u7B26\u4E32\u62FC\u63A5"],
          ["KT-SEC004", "\u4E0D\u5B89\u5168\u53CD\u5E8F\u5217\u5316", "ERROR", "\u4F7F\u7528 ObjectInputStream"],
          ["KT-SEC005", "\u5F31\u968F\u673A\u6570\u751F\u6210\u5668", "WARNING", "\u5B89\u5168\u573A\u666F\u4F7F\u7528 Random \u800C\u975E SecureRandom"],
          ["KT-SEC006", "\u6B63\u5219 DoS (ReDoS)", "WARNING", "\u68C0\u6D4B\u5D4C\u5957\u91CF\u8BCD\u7B49\u5371\u9669\u6B63\u5219\u6A21\u5F0F"],
          ["KT-SEC007", "\u8D44\u6E90\u6CC4\u6F0F", "WARNING", "Closeable \u8D44\u6E90\u672A\u5305\u88F9\u5728 use \u5757\u4E2D"],
        ],
        [1500, 2200, 1400, 3926]
      ),

      heading2("5.2 \u5176\u4ED6\u7C7B\u522B \u2014 4 \u6761"),
      spacer(),
      makeTable(
        ["ID", "\u7C7B\u522B", "\u540D\u79F0", "\u4E25\u91CD\u5EA6"],
        [
          ["KT-CHN001", "Localization", "\u6CE8\u91CA\u4E2D\u7684\u4E2D\u6587\u5B57\u7B26", "WARNING"],
          ["KT-EXC001", "Reliability", "printStackTrace \u4F7F\u7528", "WARNING"],
          ["KT-CODE001", "Maintainability", "\u6CE8\u91CA\u6389\u7684\u4EE3\u7801", "WARNING"],
          ["KT-NAME001", "Naming", "\u547D\u540D\u89C4\u8303\u8FDD\u89C4", "WARNING"],
        ],
        [1800, 2200, 3226, 1800]
      ),

      // ===== 6. PLUGIN REGISTRATION =====
      heading1("\u516D\u3001\u63D2\u4EF6\u6CE8\u518C\u4E0E IDE \u96C6\u6210"),

      heading2("6.1 plugin.xml \u6269\u5C55\u70B9"),
      spacer(),
      makeTable(
        ["\u6269\u5C55\u70B9", "\u7528\u9014"],
        [
          [{ text: "projectConfigurable", code: true }, "\u5728 Settings > Tools \u4E0B\u6CE8\u518C\u8BBE\u7F6E\u9762\u677F"],
          [{ text: "projectService", code: true }, "\u6CE8\u518C\u9879\u76EE\u7EA7\u6301\u4E45\u5316 Settings"],
          [{ text: "localInspection \u00D7 11", code: true }, "\u6CE8\u518C\u6240\u6709\u68C0\u67E5\u89C4\u5219\u5230 IDE \u68C0\u67E5\u6846\u67B6"],
          [{ text: "supportsKotlinPluginMode", code: true }, "\u58F0\u660E\u540C\u65F6\u652F\u6301 K1 \u548C K2 \u7F16\u8BD1\u5668"],
        ],
        [3500, 5526]
      ),

      heading2("6.2 \u8BBE\u7F6E\u9762\u677F"),
      body("\u7528\u6237\u53EF\u5728 Settings > Tools > DRJ Kotlin Analyzer \u4E2D\u914D\u7F6E\uFF1A"),
      new Paragraph({ numbering: { reference: "bullets", level: 0 }, spacing: { after: 80, line: 360 },
        children: [new TextRun({ text: "\u654F\u611F\u53D8\u91CF\u540D\u6A21\u5F0F\uFF08\u6BCF\u884C\u4E00\u4E2A\uFF09", font: "Arial", size: 22 })] }),
      new Paragraph({ numbering: { reference: "bullets", level: 0 }, spacing: { after: 80, line: 360 },
        children: [new TextRun({ text: "\u9700\u8981\u68C0\u67E5\u7684 Closeable \u7C7B\u578B", font: "Arial", size: 22 })] }),
      new Paragraph({ numbering: { reference: "bullets", level: 0 }, spacing: { after: 80, line: 360 },
        children: [new TextRun({ text: "\u662F\u5426\u5141\u8BB8\u6D4B\u8BD5\u6587\u4EF6\u4E2D\u7684\u4E2D\u6587\u6CE8\u91CA", font: "Arial", size: 22 })] }),
      new Paragraph({ numbering: { reference: "bullets", level: 0 }, spacing: { after: 160, line: 360 },
        children: [new TextRun({ text: "\u662F\u5426\u542F\u7528\u4E25\u683C\u547D\u540D\u89C4\u8303\u6A21\u5F0F", font: "Arial", size: 22 })] }),

      // ===== 7. BUILD & QA =====
      heading1("\u4E03\u3001\u6784\u5EFA\u4E0E\u8D28\u91CF\u4FDD\u969C"),
      spacer(),
      makeTable(
        ["\u547D\u4EE4", "\u529F\u80FD"],
        [
          [{ text: "./gradlew buildPlugin", code: true }, "\u6784\u5EFA\u63D2\u4EF6 ZIP"],
          [{ text: "./gradlew test", code: true }, "\u8FD0\u884C\u5355\u5143\u6D4B\u8BD5"],
          [{ text: "./gradlew runIde", code: true }, "\u5728\u6C99\u7BB1 IDE \u4E2D\u6D4B\u8BD5"],
          [{ text: "./gradlew verifyPlugin", code: true }, "\u591A\u7248\u672C\u517C\u5BB9\u6027\u9A8C\u8BC1"],
          [{ text: "./gradlew check", code: true }, "\u81EA\u52A8\u6267\u884C validateInspectionDescriptors"],
        ],
        [4000, 5026]
      ),

      // ===== 8. EXTENSIBILITY =====
      heading1("\u516B\u3001\u6269\u5C55\u6027\u8BBE\u8BA1"),
      body("\u6DFB\u52A0\u4E00\u6761\u65B0\u89C4\u5219\u53EA\u9700 3 \u6B65\uFF1A"),
      spacer(),
      new Paragraph({ numbering: { reference: "steps", level: 0 }, spacing: { after: 100, line: 360 },
        children: [
          new TextRun({ text: "\u521B\u5EFA Inspection \u7C7B\uFF1A", bold: true, font: "Arial", size: 22 }),
          new TextRun({ text: "\u7EE7\u627F AbstractDrjInspection\uFF0C\u6DFB\u52A0 @DrjRule \u6CE8\u89E3\uFF0C\u5B9E\u73B0 createVisitor()", font: "Arial", size: 22 }),
        ] }),
      new Paragraph({ numbering: { reference: "steps", level: 0 }, spacing: { after: 100, line: 360 },
        children: [
          new TextRun({ text: "\u6DFB\u52A0\u8D44\u6E90\u952E\uFF1A", bold: true, font: "Arial", size: 22 }),
          new TextRun({ text: "\u5728 InspectionBundle.properties \u4E2D\u6DFB\u52A0 name/description/message", font: "Arial", size: 22 }),
        ] }),
      new Paragraph({ numbering: { reference: "steps", level: 0 }, spacing: { after: 160, line: 360 },
        children: [
          new TextRun({ text: "\u6CE8\u518C\u5230 plugin.xml\uFF1A", bold: true, font: "Arial", size: 22 }),
          new TextRun({ text: "\u6DFB\u52A0\u5BF9\u5E94\u7684 <localInspection> \u58F0\u660E", font: "Arial", size: 22 }),
        ] }),
      spacer(),
      body("\u8FD0\u884C ./gradlew check \u5373\u53EF\u81EA\u52A8\u9A8C\u8BC1\u6CE8\u518C\u7684\u5B8C\u6574\u6027\u548C\u4E00\u81F4\u6027\u3002"),

      // ===== 9. SUMMARY =====
      heading1("\u4E5D\u3001\u603B\u7ED3"),
      body("\u8BE5\u9879\u76EE\u7684\u67B6\u6784\u4EAE\u70B9\u5728\u4E8E\uFF1A"),
      spacer(),
      new Paragraph({ numbering: { reference: "bullets", level: 0 }, spacing: { after: 100, line: 360 },
        children: [
          new TextRun({ text: "\u6CE8\u89E3\u5373\u5951\u7EA6\uFF1A", bold: true, font: "Arial", size: 22 }),
          new TextRun({ text: "@DrjRule \u4E00\u4E2A\u6CE8\u89E3\u540C\u65F6\u9A71\u52A8\u6CE8\u518C\u3001\u6587\u6863\u751F\u6210\u3001\u9A8C\u8BC1\u4E09\u4E2A\u6D41\u7A0B", font: "Arial", size: 22 }),
        ] }),
      new Paragraph({ numbering: { reference: "bullets", level: 0 }, spacing: { after: 100, line: 360 },
        children: [
          new TextRun({ text: "\u914D\u7F6E\u5373\u4EE3\u7801\uFF1A", bold: true, font: "Arial", size: 22 }),
          new TextRun({ text: "\u4E09\u7EA7\u914D\u7F6E\u5408\u5E76 + \u70ED\u91CD\u8F7D\uFF0C.drj.yml \u5141\u8BB8\u56E2\u961F\u7EDF\u4E00\u89C4\u5219\u7B56\u7565", font: "Arial", size: 22 }),
        ] }),
      new Paragraph({ numbering: { reference: "bullets", level: 0 }, spacing: { after: 100, line: 360 },
        children: [
          new TextRun({ text: "\u6846\u67B6\u4E0E\u89C4\u5219\u89E3\u8026\uFF1A", bold: true, font: "Arial", size: 22 }),
          new TextRun({ text: "\u57FA\u7C7B\u5C01\u88C5 IntelliJ Platform \u590D\u6742\u6027\uFF0C\u89C4\u5219\u5F00\u53D1\u8005\u53EA\u9700\u5173\u6CE8 PSI \u904D\u5386\u903B\u8F91", font: "Arial", size: 22 }),
        ] }),
      new Paragraph({ numbering: { reference: "bullets", level: 0 }, spacing: { after: 100, line: 360 },
        children: [
          new TextRun({ text: "\u6784\u5EFA\u65F6\u9A8C\u8BC1\uFF1A", bold: true, font: "Arial", size: 22 }),
          new TextRun({ text: "Gradle \u4EFB\u52A1\u786E\u4FDD plugin.xml\u3001\u6CE8\u89E3\u3001\u8D44\u6E90\u6587\u4EF6\u4E09\u8005\u59CB\u7EC8\u4E00\u81F4", font: "Arial", size: 22 }),
        ] }),
      new Paragraph({ numbering: { reference: "bullets", level: 0 }, spacing: { after: 160, line: 360 },
        children: [
          new TextRun({ text: "K1/K2 \u53CC\u517C\u5BB9\uFF1A", bold: true, font: "Arial", size: 22 }),
          new TextRun({ text: "\u4F7F\u7528 LocalInspectionTool \u800C\u975E AbstractKotlinInspection\uFF0C\u907F\u514D\u7F16\u8BD1\u5668\u7248\u672C\u9501\u5B9A", font: "Arial", size: 22 }),
        ] }),
    ]
  }]
});

Packer.toBuffer(doc).then(buffer => {
  const outPath = "/mnt/d/LenovoDRJ_Kotlin/docs/Lenovo_DRJ_Kotlin_Architecture_Blog.docx";
  fs.writeFileSync(outPath, buffer);
  console.log("Document generated: " + outPath);
});
