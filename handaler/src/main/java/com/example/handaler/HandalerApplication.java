package com.example.handaler;

import com.github.jknack.handlebars.Handlebars;
import com.github.jknack.handlebars.Template;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HandalerApplication {

    public static void main(String[] args) {
        System.out.println("🚀 Starting Code Generator...");

        try {
            Handlebars handlebars = new Handlebars();

            // 1. Define the Entity Template (The Java Class)
            String entityTemplateStr = "import lombok.Data;\n" +
                    "import lombok.NoArgsConstructor;\n\n" +
                    "@Data\n" +
                    "@NoArgsConstructor\n" +
                    "public class {{classname}} {\n" +
                    "{{#each fields}}\n" +
                    "    private {{this.type}} {{this.name}};\n" +
                    "{{/each}}\n" +
                    "}";

            // 2. Define the POM Template (The Project Config)
            String pomTemplateStr = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                    "<project>\n" +
                    "    <modelVersion>4.0.0</modelVersion>\n" +
                    "    <groupId>com.example</groupId>\n" +
                    "    <artifactId>{{projectName}}</artifactId>\n" +
                    "    <version>1.0.0</version>\n" +
                    "    <dependencies>\n" +
                    "        <dependency>\n" +
                    "            <groupId>org.projectlombok</groupId>\n" +
                    "            <artifactId>lombok</artifactId>\n" +
                    "            <version>1.18.30</version>\n" +
                    "        </dependency>\n" +
                    "    </dependencies>\n" +
                    "</project>";

            // Compile both
            Template entityTemplate = handlebars.compileInline(entityTemplateStr);
            Template pomTemplate = handlebars.compileInline(pomTemplateStr);

            // 3. Prepare the Data
            Map<String, Object> data = new HashMap<>();
            data.put("classname", "Student");
            data.put("projectName", "StudentManagementApp"); // Match this with your folder name

            List<Map<String, String>> fields = new ArrayList<>();
            fields.add(Map.of("type", "String", "name", "fullName"));
            fields.add(Map.of("type", "boolean", "name", "isPass"));
            fields.add(Map.of("type", "int", "name", "age"));
            data.put("fields", fields);

            // 4. Run the Transformation
            String generatedClassCode = entityTemplate.apply(data);
            String generatedPomCode = pomTemplate.apply(data);

            // 5. Build the Project Folder!
            generateFullProject("StudentManagementApp", generatedClassCode, generatedPomCode);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void generateFullProject(String projectName, String classCode, String pomCode) {
        try {
            // 1. Create the Root Folder
            String rootPath = "./generated/" + projectName;
            String packagePath = rootPath + "/src/main/java/com/example/demo";

            Files.createDirectories(Paths.get(packagePath));
            // 2. Write the Entity Class
            Files.writeString(Paths.get(packagePath + "/Student.java"), classCode);

            // 3. Write the pom.xml in the root
            Files.writeString(Paths.get(rootPath + "/pom.xml"), pomCode);

            System.out.println("✅ Full Project Structure created at: " + rootPath);

        } catch (Exception e) {
            System.out.println("❌ Error creating project: " + e.getMessage());
        }
    }}